import SwiftUI
import FamilyControls

struct MainView: View {
    @EnvironmentObject var viewModel: GrassViewModel
    
    var body: some View {
        ZStack {
            // Background
            LinearGradient(
                colors: viewModel.isLocked 
                    ? [Color(hex: "1a1a2e"), Color(hex: "16213e")]
                    : [Color(hex: "667eea"), Color(hex: "764ba2")],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            .ignoresSafeArea()
            
            if viewModel.isLocked {
                LockedView()
            } else {
                HomeView()
            }
        }
        .preferredColorScheme(.dark)
    }
}

// MARK: - Home View (Unblocked State)

struct HomeView: View {
    @EnvironmentObject var viewModel: GrassViewModel
    @State private var showingAppPicker = false
    
    var body: some View {
        VStack(spacing: 40) {
            Spacer()
            
            // App icon/logo
            Image(systemName: "lock.open.fill")
                .font(.system(size: 60))
                .foregroundColor(.white.opacity(0.9))
            
            // Configure Apps button
            Button {
                showingAppPicker = true
            } label: {
                HStack {
                    Image(systemName: "app.badge.checkmark")
                    Text("Configure Apps")
                }
                .font(.headline)
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .padding()
                .background(
                    RoundedRectangle(cornerRadius: 16)
                        .fill(Color.white.opacity(0.2))
                        .overlay(
                            RoundedRectangle(cornerRadius: 16)
                                .stroke(Color.white.opacity(0.3), lineWidth: 1)
                        )
                )
            }
            .padding(.horizontal, 40)
            
            // Tap block button
            Button {
                viewModel.scanNFCTag()
            } label: {
                VStack(spacing: 12) {
                    Image(systemName: "antenna.radiowaves.left.and.right")
                        .font(.system(size: 40))
                    Text("Engage the Grass™")
                        .font(.title2)
                        .bold()
                }
                .foregroundColor(.white)
                .frame(width: 180, height: 180)
                .background(
                    Circle()
                        .fill(
                            LinearGradient(
                                colors: [Color(hex: "4ECDC4"), Color(hex: "44A08D")],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .shadow(color: Color(hex: "4ECDC4").opacity(0.5), radius: 20, x: 0, y: 10)
                )
            }
            .disabled(!viewModel.hasConfiguredApps)
            .opacity(viewModel.hasConfiguredApps ? 1.0 : 0.5)
            
            // Status
            VStack(spacing: 8) {
                HStack {
                    Circle()
                        .fill(Color.green)
                        .frame(width: 10, height: 10)
                    Text("Currently: Not Touching Grass™")
                        .font(.subheadline)
                        .foregroundColor(.white.opacity(0.8))
                }
                
                if !viewModel.hasConfiguredApps {
                    Text("Configure which apps to blok")
                        .font(.caption)
                        .foregroundColor(.white.opacity(0.6))
                } else {
                    let appCount = viewModel.appSelection.applicationTokens.count
                    let categoryCount = viewModel.appSelection.categoryTokens.count
                    
                    if categoryCount > 0 && appCount > 0 {
                        Text("\(appCount) apps + \(categoryCount) categories selected")
                            .font(.caption)
                            .foregroundColor(.white.opacity(0.6))
                    } else if categoryCount > 0 {
                        Text("\(categoryCount) \(categoryCount == 1 ? "category" : "categories") selected")
                            .font(.caption)
                            .foregroundColor(.white.opacity(0.6))
                    } else {
                        Text("\(appCount) \(appCount == 1 ? "app" : "apps") selected")
                            .font(.caption)
                            .foregroundColor(.white.opacity(0.6))
                    }
                }
            }
            
            Spacer()
            Spacer()
        }
        .familyActivityPicker(
            isPresented: $showingAppPicker,
            selection: $viewModel.appSelection
        )
        .onChange(of: viewModel.appSelection) { _, _ in
            viewModel.saveAppSelection()
        }
        .alert("Error", isPresented: .init(
            get: { viewModel.errorMessage != nil },
            set: { if !$0 { viewModel.errorMessage = nil } }
        )) {
            Button("OK") { viewModel.errorMessage = nil }
        } message: {
            Text(viewModel.errorMessage ?? "")
        }
    }
}

// MARK: - Locked View

struct LockedView: View {
    @EnvironmentObject var viewModel: GrassViewModel
    
    var body: some View {
        VStack(spacing: 40) {
            Spacer()
            
            // Lock icon
            Image(systemName: "lock.fill")
                .font(.system(size: 80))
                .foregroundColor(.white)
            
            Text("Touching the Grass™")
                .font(.largeTitle)
                .bold()
                .foregroundColor(.white)
            
            // Timer
            if let session = viewModel.activeSession {
                Text(session.formattedDuration())
                    .font(.system(size: 56, weight: .light, design: .monospaced))
                    .foregroundColor(.white)
            }
            
            Spacer()
            
            // NFC unlock button
            Button {
                viewModel.scanNFCTag()
            } label: {
                VStack(spacing: 16) {
                    Image(systemName: "antenna.radiowaves.left.and.right")
                        .font(.system(size: 40))
                        .foregroundColor(.white.opacity(0.8))
                    
                    Text("Tap to Deactivate the Grass™")
                        .font(.headline)
                        .foregroundColor(.white.opacity(0.8))
                    
                    Text("Place phone to the Grass™")
                        .font(.caption)
                        .foregroundColor(.white.opacity(0.5))
                }
                .frame(width: 180, height: 180)
                .background(
                    Circle()
                        .fill(Color.white.opacity(0.1))
                        .overlay(
                            Circle()
                                .stroke(Color.white.opacity(0.3), lineWidth: 1)
                        )
                )
            }
            .padding(.bottom, 60)
        }
    }
}

// Color extension is defined in GrassApp.swift

#Preview {
    MainView()
        .environmentObject(GrassViewModel())
}
