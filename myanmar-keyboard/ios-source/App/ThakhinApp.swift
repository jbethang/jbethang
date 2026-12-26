import SwiftUI
import UIKit
@main
struct ThakhinApp: App {
    var body: some Scene {
        WindowGroup { SetupView() }
    }
}
struct SetupView: View {
    @State private var text = ""
    var body: some View {
        NavigationStack {
            Form {
                Section("Enable Thakhin") {
                    Text("Settings → General → Keyboard → Keyboards → Add New Keyboard → Thakhin")
                    Text("Then tap the globe on the keyboard to select Thakhin.")
                    Button("Open Settings") {
                        if let url = URL(string: UIApplication.openSettingsURLString) {
                            UIApplication.shared.open(url)
                        }
                    }
                    Text("No Full Access required. Thakhin does not transmit keystrokes.")
                        .foregroundStyle(.secondary)
                }
                Section("Try typing") {
                    TextEditor(text: $text)
                        .frame(minHeight: 120)
                }
            }
            .navigationTitle("Thakhin Keyboard")
        }
    }
}
