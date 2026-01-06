import Foundation
import FamilyControls
import ManagedSettings

@MainActor
class ScreenTimeManager: ObservableObject {
    static let shared = ScreenTimeManager()
    
    private let store: ManagedSettingsStore
    private let authCenter = AuthorizationCenter.shared
    
    @Published var isAuthorized = false
    @Published var authorizationError: Error?
    
    private init() {
        self.store = ManagedSettingsStore()
        
        // Check authorization status
        Task {
            await checkAuthorization()
        }
    }
    
    // MARK: - Authorization
    
    func checkAuthorization() async {
        switch authCenter.authorizationStatus {
        case .approved:
            isAuthorized = true
        case .denied, .notDetermined:
            isAuthorized = false
        @unknown default:
            isAuthorized = false
        }
    }
    
    func requestAuthorization() async throws {
        do {
            try await authCenter.requestAuthorization(for: .individual)
            isAuthorized = true
            authorizationError = nil
        } catch {
            isAuthorized = false
            authorizationError = error
            throw error
        }
    }
    
    // MARK: - App Blocking
    
    func activateBlocking(selectedApps: FamilyActivitySelection) {
        guard isAuthorized else {
            print("Not authorized to use Family Controls")
            return
        }
        
        // Block selected apps
        store.shield.applications = selectedApps.applicationTokens
        store.shield.applicationCategories = .specific(selectedApps.categoryTokens)
        store.shield.webDomains = selectedApps.webDomainTokens
        
        print("✅ Blocking activated")
    }
    
    func deactivateBlocking() {
        // Clear all shields
        store.shield.applications = nil
        store.shield.applicationCategories = nil
        store.shield.webDomains = nil
        
        print("✅ Blocking deactivated")
    }
    
    // MARK: - Helper Methods
    
    func isBlocking() -> Bool {
        return store.shield.applications != nil ||
               store.shield.applicationCategories != nil ||
               store.shield.webDomains != nil
    }
}
