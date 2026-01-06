import Foundation
import CoreNFC

@MainActor
class NFCManager: NSObject, ObservableObject {
    static let shared = NFCManager()
    
    @Published var isScanning = false
    @Published var lastScannedTag: String?
    @Published var errorMessage: String?
    
    private var session: NFCNDEFReaderSession?
    private var completionHandler: ((String) -> Void)?
    
    private override init() {
        super.init()
    }
    
    // MARK: - NFC Reading
    
    func scanTag(completion: @escaping (String) -> Void) {
        guard NFCNDEFReaderSession.readingAvailable else {
            errorMessage = "NFC is not available on this device"
            return
        }
        
        completionHandler = completion
        
        session = NFCNDEFReaderSession(
            delegate: self,
            queue: nil,
            invalidateAfterFirstRead: true
        )
        
        session?.alertMessage = "Hold your phone near the Blokit tag"
        session?.begin()
        isScanning = true
    }
    
    func stopScanning() {
        session?.invalidate()
        session = nil
        isScanning = false
    }
}

// MARK: - NFCNDEFReaderSessionDelegate

extension NFCManager: NFCNDEFReaderSessionDelegate {
    nonisolated func readerSession(_ session: NFCNDEFReaderSession, didInvalidateWithError error: Error) {
        Task { @MainActor in
            isScanning = false
            
            if let readerError = error as? NFCReaderError {
                switch readerError.code {
                case .readerSessionInvalidationErrorUserCanceled:
                    // User canceled - not an error
                    break
                case .readerSessionInvalidationErrorFirstNDEFTagRead:
                    // Successfully read - not an error
                    break
                default:
                    errorMessage = "NFC Error: \(error.localizedDescription)"
                }
            }
        }
    }
    
    nonisolated func readerSession(_ session: NFCNDEFReaderSession, didDetectNDEFs messages: [NFCNDEFMessage]) {
        Task { @MainActor in
            guard let message = messages.first,
                  let record = message.records.first,
                  let payload = String(data: record.payload, encoding: .utf8) else {
                errorMessage = "Could not read tag data"
                return
            }
            
            lastScannedTag = payload
            completionHandler?(payload)
            
            session.alertMessage = "Tag detected! ✓"
            isScanning = false
        }
    }
    
    nonisolated func readerSession(_ session: NFCNDEFReaderSession, didDetect tags: [NFCNDEFTag]) {
        guard let tag = tags.first else { return }
        
        session.connect(to: tag) { error in
            if let error = error {
                Task { @MainActor in
                    self.errorMessage = "Connection error: \(error.localizedDescription)"
                }
                session.invalidate()
                return
            }
            
            tag.readNDEF { message, error in
                if let error = error {
                    Task { @MainActor in
                        self.errorMessage = "Read error: \(error.localizedDescription)"
                    }
                    session.invalidate()
                    return
                }
                
                Task { @MainActor in
                    if let message = message {
                        self.processNDEFMessage(message, session: session)
                    } else {
                        // Blank tag - generate unique ID using timestamp
                        let tagId = "blank_tag_\(UUID().uuidString)"
                        self.lastScannedTag = tagId
                        self.completionHandler?(tagId)
                        session.alertMessage = "Tag detected! ✓"
                    }
                }
            }
        }
    }
    
    private func processNDEFMessage(_ message: NFCNDEFMessage, session: NFCNDEFReaderSession) {
        guard let record = message.records.first else {
            errorMessage = "No records found on tag"
            session.invalidate()
            return
        }
        
        // Try to extract text payload
        var payload = ""
        if record.typeNameFormat == .nfcWellKnown {
            if let text = String(data: record.payload.advanced(by: 3), encoding: .utf8) {
                payload = text
            }
        } else {
            payload = record.payload.map { String(format: "%02x", $0) }.joined()
        }
        
        lastScannedTag = payload.isEmpty ? "blank_tag_\(Date().timeIntervalSince1970)" : payload
        completionHandler?(lastScannedTag!)
        
        session.alertMessage = "Tag detected! ✓"
        session.invalidate()
    }
}

// MARK: - NFC Tag Writing (Optional)

extension NFCManager {
    func writeTag(message: String, completion: @escaping (Bool) -> Void) {
        // TODO: Implement if you want to write custom data to tags
        // For now, blank tags work fine with their unique IDs
    }
}
