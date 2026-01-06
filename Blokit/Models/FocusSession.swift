import Foundation

struct FocusSession: Identifiable, Codable {
    let id: UUID
    let startTime: Date
    var endTime: Date?
    
    var duration: TimeInterval {
        if let endTime = endTime {
            return endTime.timeIntervalSince(startTime)
        } else {
            return Date().timeIntervalSince(startTime)
        }
    }
    
    var isActive: Bool {
        endTime == nil
    }
    
    init(
        id: UUID = UUID(),
        startTime: Date = Date(),
        endTime: Date? = nil
    ) {
        self.id = id
        self.startTime = startTime
        self.endTime = endTime
    }
    
    mutating func end() {
        endTime = Date()
    }
    
    func formattedDuration() -> String {
        let totalSeconds = Int(duration)
        let hours = totalSeconds / 3600
        let minutes = (totalSeconds % 3600) / 60
        let seconds = totalSeconds % 60
        
        return String(format: "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
