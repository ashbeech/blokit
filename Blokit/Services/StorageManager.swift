import Foundation
import FamilyControls

class StorageManager: ObservableObject {
    static let shared = StorageManager()
    
    private let defaults = UserDefaults.standard
    
    // Keys
    private let sessionsKey = "blokit_sessions"
    private let activeSessionKey = "blokit_active_session"
    private let appSelectionKey = "blokit_app_selection"
    private let hasConfiguredKey = "blokit_has_configured"
    
    private init() {}
    
    // MARK: - App Selection
    
    func saveAppSelection(_ selection: FamilyActivitySelection) {
        if let encoded = try? JSONEncoder().encode(selection) {
            defaults.set(encoded, forKey: appSelectionKey)
            defaults.set(true, forKey: hasConfiguredKey)
        }
    }
    
    func loadAppSelection() -> FamilyActivitySelection {
        guard let data = defaults.data(forKey: appSelectionKey),
              let selection = try? JSONDecoder().decode(FamilyActivitySelection.self, from: data) else {
            return FamilyActivitySelection()
        }
        return selection
    }
    
    func hasConfiguredApps() -> Bool {
        return defaults.bool(forKey: hasConfiguredKey)
    }
    
    // MARK: - Sessions
    
    func saveSessions(_ sessions: [FocusSession]) {
        if let encoded = try? JSONEncoder().encode(sessions) {
            defaults.set(encoded, forKey: sessionsKey)
        }
    }
    
    func loadSessions() -> [FocusSession] {
        guard let data = defaults.data(forKey: sessionsKey),
              let sessions = try? JSONDecoder().decode([FocusSession].self, from: data) else {
            return []
        }
        return sessions
    }
    
    func saveActiveSession(_ session: FocusSession?) {
        if let session = session,
           let encoded = try? JSONEncoder().encode(session) {
            defaults.set(encoded, forKey: activeSessionKey)
        } else {
            defaults.removeObject(forKey: activeSessionKey)
        }
    }
    
    func loadActiveSession() -> FocusSession? {
        guard let data = defaults.data(forKey: activeSessionKey),
              let session = try? JSONDecoder().decode(FocusSession.self, from: data) else {
            return nil
        }
        return session
    }
    
    // MARK: - Statistics
    
    func getTotalFocusTime() -> TimeInterval {
        let sessions = loadSessions()
        return sessions.reduce(0) { $0 + $1.duration }
    }
    
    func getSessionCount() -> Int {
        return loadSessions().count
    }
    
    // MARK: - Reset
    
    func resetAllData() {
        defaults.removeObject(forKey: sessionsKey)
        defaults.removeObject(forKey: activeSessionKey)
        defaults.removeObject(forKey: appSelectionKey)
        defaults.removeObject(forKey: hasConfiguredKey)
    }
}
