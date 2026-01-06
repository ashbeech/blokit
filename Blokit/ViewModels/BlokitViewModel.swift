import Foundation
import FamilyControls
import SwiftUI

@MainActor
class BlokitViewModel: ObservableObject {
    // MARK: - Published Properties
    
    @Published var isLocked = false
    @Published var activeSession: FocusSession?
    @Published var sessions: [FocusSession] = []
    @Published var appSelection = FamilyActivitySelection()
    @Published var hasConfiguredApps = false
    @Published var errorMessage: String?
    
    var isAuthorized: Bool {
        AuthorizationCenter.shared.authorizationStatus == .approved
    }
    
    // Services
    let screenTimeManager = ScreenTimeManager.shared
    private let nfcManager = NFCManager.shared
    private let storage = StorageManager.shared
    
    // Timer for active session
    private var timer: Timer?
    
    // MARK: - Initialization
    
    init() {
        loadData()
        startTimerIfNeeded()
    }
    
    // MARK: - Data Loading
    
    func loadData() {
        sessions = storage.loadSessions()
        activeSession = storage.loadActiveSession()
        appSelection = storage.loadAppSelection()
        hasConfiguredApps = storage.hasConfiguredApps()
        isLocked = activeSession != nil
        
        // If there's an active session but no timer, restart timer
        if activeSession != nil && timer == nil {
            startTimer()
        }
    }
    
    // MARK: - App Configuration
    
    func saveAppSelection() {
        storage.saveAppSelection(appSelection)
        hasConfiguredApps = !appSelection.applicationTokens.isEmpty || 
                           !appSelection.categoryTokens.isEmpty
    }
    
    // MARK: - Lock/Unlock
    
    func lock() {
        guard !isLocked else { return }
        guard hasConfiguredApps else {
            errorMessage = "Please configure apps to block first"
            return
        }
        
        // Activate Screen Time blocking
        screenTimeManager.activateBlocking(selectedApps: appSelection)
        
        // Create session
        let session = FocusSession(startTime: Date())
        activeSession = session
        isLocked = true
        
        // Save active session
        storage.saveActiveSession(session)
        
        // Start timer
        startTimer()
    }
    
    func unlock() {
        guard isLocked, var session = activeSession else { return }
        
        // End session
        session.end()
        
        // Save to history
        sessions.append(session)
        storage.saveSessions(sessions)
        
        // Clear active session
        activeSession = nil
        isLocked = false
        storage.saveActiveSession(nil)
        
        // Deactivate Screen Time blocking
        screenTimeManager.deactivateBlocking()
        
        // Stop timer
        stopTimer()
    }
    
    func toggle() {
        if isLocked {
            unlock()
        } else {
            lock()
        }
    }
    
    // MARK: - NFC Handling
    
    func scanNFCTag() {
        nfcManager.scanTag { [weak self] _ in
            guard let self = self else { return }
            
            Task { @MainActor in
                self.toggle()
            }
        }
    }
    
    // MARK: - Timer
    
    private func startTimerIfNeeded() {
        if activeSession != nil && timer == nil {
            startTimer()
        }
    }
    
    private func startTimer() {
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            guard let self = self else { return }
            Task { @MainActor in
                self.objectWillChange.send()
            }
        }
    }
    
    private func stopTimer() {
        timer?.invalidate()
        timer = nil
    }
    
    // MARK: - Authorization
    
    func requestAuthorization() async throws {
        try await screenTimeManager.requestAuthorization()
    }
}
