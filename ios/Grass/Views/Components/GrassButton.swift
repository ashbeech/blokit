import SwiftUI

struct GrassButton: View {
    let title: String
    let icon: String
    var color: Color = .blue
    var textColor: Color = .white
    let action: () -> Void
    
    @State private var isPressed = false
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: icon)
                    .font(.headline)
                
                Text(title)
                    .font(.headline)
            }
            .foregroundColor(textColor)
            .frame(maxWidth: .infinity)
            .padding()
            .background(
                RoundedRectangle(cornerRadius: 16)
                    .fill(color)
            )
            .scaleEffect(isPressed ? 0.95 : 1.0)
        }
        .buttonStyle(PlainButtonStyle())
        .simultaneousGesture(
            DragGesture(minimumDistance: 0)
                .onChanged { _ in isPressed = true }
                .onEnded { _ in isPressed = false }
        )
    }
}

#Preview {
    VStack(spacing: 20) {
        GrassButton(
            title: "Engage the Grass™",
            icon: "play.fill",
            color: .blue
        ) {
            print("Tapped")
        }
        
        GrassButton(
            title: "Touch the Grass™",
            icon: "antenna.radiowaves.left.and.right",
            color: .purple
        ) {
            print("Tapped")
        }
        
        GrassButton(
            title: "Deactivate Grass™",
            icon: "lock.open.fill",
            color: .white.opacity(0.2),
            textColor: .white
        ) {
            print("Tapped")
        }
    }
    .padding()
    .background(Color.black)
}
