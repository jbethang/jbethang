import SwiftUI
import UIKit

@main
struct ThakhinApp: App {
    var body: some Scene { WindowGroup { SetupView() } }
}

struct SetupView: View {
    @State private var text = ""
    @State private var page = 0
    private let brand = Color(red: 0.08, green: 0.38, blue: 0.36)
    private let themes = (Bundle.main.resourceURL.flatMap { try? KeyboardData.read($0) })?.themes ?? []
    private func uiColor(_ hex: Int) -> Color { Color(red: Double((hex >> 16) & 255)/255, green: Double((hex >> 8) & 255)/255, blue: Double(hex & 255)/255) }
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    if page == 0 { home }
                    else if page == 1 { gallery }
                    else { settings }
                }.padding(20)
            }
            .background(Color(uiColor: .systemGroupedBackground))
            .navigationTitle("Thakhin Keyboard")
            .safeAreaInset(edge: .bottom) {
                HStack {
                    tab("Home", icon: "house", id: 0)
                    tab("Themes", icon: "paintpalette", id: 1)
                    tab("Settings", icon: "gearshape", id: 2)
                }.padding(.vertical, 9).background(.regularMaterial)
            }
        }.tint(brand)
    }
    private func tab(_ name: String, icon: String, id: Int) -> some View {
        Button { page = id } label: {
            VStack(spacing: 5) { Image(systemName: icon).font(.title3); Text(name).font(.caption) }
                .foregroundStyle(page == id ? brand : Color.secondary).frame(maxWidth: .infinity)
        }.buttonStyle(.plain)
    }
    private var home: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(spacing: 14) {
                if let url = Bundle.main.url(forResource: "brand", withExtension: "png"), let photo = UIImage(contentsOfFile: url.path) {
                    Image(uiImage: photo).resizable().scaledToFit().frame(width: 74, height: 74).clipShape(RoundedRectangle(cornerRadius: 17))
                }
                VStack(alignment: .leading, spacing: 5) {
                    Text("Thakhin Classic").font(.title.bold())
                    Text("iPhone & iPad · v1.2.7").foregroundStyle(.secondary)
                    Text("မြန်မာ · English · ပါဠိ").font(.subheadline)
                }
            }
            card {
                Text("Enable keyboard").font(.headline)
                Text("1. Open Settings → General → Keyboard → Keyboards.")
                Text("2. Tap Add New Keyboard → Thakhin Keyboard.")
                Text("3. Use the globe key to switch to Thakhin.")
                Button { if let url = URL(string: UIApplication.openSettingsURLString) { UIApplication.shared.open(url) } } label: {
                    Label("Open Settings", systemImage: "gear").frame(maxWidth: .infinity)
                }.buttonStyle(.borderedProminent)
            }
            card {
                Text("Try typing").font(.headline)
                TextEditor(text: $text).frame(minHeight: 130).padding(6)
                    .background(Color(uiColor: .secondarySystemGroupedBackground)).clipShape(RoundedRectangle(cornerRadius: 10))
                Text("Try K, hel, မေ or နေ. Use the keyboard’s › menu for tools.").font(.footnote).foregroundStyle(.secondary)
                Button("Clear") { text = "" }
            }
            card { Label("No Full Access required", systemImage: "lock.shield"); Text("Offline dictionaries and local settings. No typed-text logging or network transmission.").foregroundStyle(.secondary) }
        }
    }
    private var gallery: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("22 offline themes").font(.title2.bold())
            Text("Preview here. Apply a theme using the keyboard’s palette menu.").foregroundStyle(.secondary)
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 145))], spacing: 12) {
                ForEach(themes, id: \.id) { theme in
                    VStack(alignment: .leading, spacing: 8) {
                        VStack(spacing: 4) {
                            ForEach(["Q W E R T","A S D F G","ဆ တ န မ အ"], id: \.self) { row in
                                HStack(spacing: 3) {
                                    ForEach(row.split(separator:" "), id: \.self) { key in
                                        Text(String(key)).font(.system(size: 13)).foregroundStyle(uiColor(theme.ink))
                                            .frame(maxWidth: .infinity).frame(height: 24)
                                            .background(uiColor(theme.key)).clipShape(RoundedRectangle(cornerRadius: 4))
                                    }
                                }
                            }
                            RoundedRectangle(cornerRadius: 5).fill(uiColor(theme.enter)).frame(height: 12)
                        }.padding(7).background(uiColor(theme.background)).clipShape(RoundedRectangle(cornerRadius: 10))
                        Text(theme.name).font(.subheadline.bold()); Text(theme.group).font(.caption).foregroundStyle(.secondary)
                    }.padding(10).background(Color(uiColor: .systemBackground)).clipShape(RoundedRectangle(cornerRadius: 13))
                }
            }
        }
    }
    private var settings: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Keyboard settings").font(.title2.bold())
            card {
                Text("Open the keyboard inside any text field, tap › then the grid menu → Settings.").font(.body)
                Text("Myanmar and English spelling, emoji suggestions, Roman shortcuts, swipe, haptics and keyboard size are managed inside the extension.")
                Text("Because Full Access is disabled, the companion app does not share preference storage with the keyboard.").font(.footnote).foregroundStyle(.secondary)
            }
            card { Label("Privacy", systemImage: "lock.shield"); Text("Thakhin does not collect clipboard history and cannot use the microphone. Use the Voice menu to switch to Apple's system keyboard for dictation; secure fields use the system keyboard.").foregroundStyle(.secondary) }
        }
    }
    private func card<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 12, content: content).padding(17).frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(uiColor: .systemBackground)).clipShape(RoundedRectangle(cornerRadius: 16))
    }
}
