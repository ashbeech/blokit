import SwiftUI
import FamilyControls

@main
struct BlokitAppApp: App {
    @StateObject private var viewModel = BlokitViewModel()
    @State private var authorizationStatus: AuthorizationStatus = .notDetermined
    
    var body: some Scene {
        WindowGroup {
            Group {
                if authorizationStatus == .approved {
                    MainView()
                        .environmentObject(viewModel)
                } else {
                    AuthorizationView(authorizationStatus: $authorizationStatus)
                }
            }
            .onAppear {
                authorizationStatus = AuthorizationCenter.shared.authorizationStatus
            }
        }
    }
}

// MARK: - Authorization View

struct AuthorizationView: View {
    @Binding var authorizationStatus: AuthorizationStatus
    @State private var isRequesting = false
    @State private var errorMessage: String?
    
    var body: some View {
        ZStack {
            // Background
            LinearGradient(
                colors: [Color(hex: "667eea"), Color(hex: "764ba2")],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            .ignoresSafeArea()
            
            VStack(spacing: 30) {
                Spacer()
                
                Image(systemName: "lock.shield.fill")
                    .font(.system(size: 80))
                    .foregroundColor(.white)
                
                Text("Screen Time Access Required")
                    .font(.title)
                    .bold()
                    .foregroundColor(.white)
                
                Text("Blokit needs Screen Time permissions to block apps during focus sessions.")
                    .multilineTextAlignment(.center)
                    .foregroundColor(.white.opacity(0.8))
                    .padding(.horizontal, 40)
                
                if let error = errorMessage {
                    Text(error)
                        .foregroundColor(.orange)
                        .font(.caption)
                        .padding(.horizontal, 40)
                        .multilineTextAlignment(.center)
                }
                
                Button {
                    requestAuthorization()
                } label: {
                    if isRequesting {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                            .frame(maxWidth: .infinity)
                            .padding()
                    } else {
                        Text("Grant Access")
                            .bold()
                            .frame(maxWidth: .infinity)
                            .padding()
                    }
                }
                .background(Color.white.opacity(0.2))
                .foregroundColor(.white)
                .cornerRadius(16)
                .padding(.horizontal, 40)
                .disabled(isRequesting)
                
                VStack(spacing: 12) {
                    Text("What this allows:")
                        .font(.headline)
                        .foregroundColor(.white)
                    
                    VStack(alignment: .leading, spacing: 8) {
                        Label("Block distracting apps", systemImage: "app.badge.checkmark")
                        Label("Track focus time", systemImage: "clock")
                        Label("Manage screen time", systemImage: "hourglass")
                    }
                    .font(.subheadline)
                    .foregroundColor(.white.opacity(0.7))
                }
                .padding(.top, 20)
                
                Spacer()
                
                // Debug info
                Text("Status: \(statusText)")
                    .font(.caption2)
                    .foregroundColor(.white.opacity(0.4))
                    .padding(.bottom, 20)
            }
            .padding()
        }
        .preferredColorScheme(.dark)
    }
    
    private var statusText: String {
        switch authorizationStatus {
        case .notDetermined: return "Not Determined"
        case .denied: return "Denied"
        case .approved: return "Approved"
        @unknown default: return "Unknown"
        }
    }
    
    private func requestAuthorization() {
        isRequesting = true
        errorMessage = nil
        
        Task {
            do {
                try await AuthorizationCenter.shared.requestAuthorization(for: .individual)
                await MainActor.run {
                    authorizationStatus = AuthorizationCenter.shared.authorizationStatus
                    isRequesting = false
                    
                    if authorizationStatus != .approved {
                        errorMessage = "Authorization was not granted. Please try again or check Settings → Screen Time."
                    }
                }
            } catch {
                await MainActor.run {
                    isRequesting = false
                    errorMessage = "Error: \(error.localizedDescription)"
                    // Re-check status in case it changed
                    authorizationStatus = AuthorizationCenter.shared.authorizationStatus
                }
            }
        }
    }
}

// Color extension for AuthorizationView
extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3:
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6:
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8:
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (255, 0, 0, 0)
        }
        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue: Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}

#Preview("Authorization") {
    AuthorizationView(authorizationStatus: .constant(.notDetermined))
}
