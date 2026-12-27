import SwiftUI
import UIKit
import PhotosUI

@main
struct ThakhinApp: App {
    var body: some Scene { WindowGroup { SetupView() } }
}

struct SetupView: View {
    @State private var text = ""
    @State private var page = 0
    @State private var translateText = ""
    @State private var targetLanguage = "en"
    @StateObject private var media = TranslationMediaModel()
    @State private var photoItem: PhotosPickerItem?
    @State private var cameraOpen = false
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.openURL) private var openURL
    @Environment(\.colorScheme) private var colorScheme
    private var brand: Color { colorScheme == .dark ? Color(red: 0.66, green: 0.74, blue: 1) : Color(red: 0.10, green: 0.12, blue: 0.58) }
    private let themes = (Bundle.main.resourceURL.flatMap { try? KeyboardData.read($0) })?.themes ?? []
    private func uiColor(_ hex: Int) -> Color { Color(red: Double((hex >> 16) & 255)/255, green: Double((hex >> 8) & 255)/255, blue: Double(hex & 255)/255) }
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    if page == 0 { home }
                    else if page == 1 { gallery }
                    else if page == 2 { settings }
                    else { translatePage }
                }.padding(20)
            }
            .background(Color(uiColor: .systemGroupedBackground))
            .navigationTitle("Thakhin Keyboard")
            .safeAreaInset(edge: .bottom) {
                HStack {
                    tab("ပင်မ", english: "Home", icon: "house", id: 0)
                    tab("အပြင်အဆင်", english: "Themes", icon: "paintpalette", id: 1)
                    tab("ဘာသာပြန်", english: "Translate", icon: "character.bubble", id: 3)
                    tab("ဆက်တင်များ", english: "Settings", icon: "gearshape", id: 2)
                }.padding(.vertical, 9).background(.regularMaterial)
            }
        }.tint(brand)
    }
    private func tab(_ name: String, english: String, icon: String, id: Int) -> some View {
        Button { page = id } label: {
            VStack(spacing: 3) { Image(systemName: icon).font(.title3); Text(name).font(.caption.weight(.semibold)); Text(english).font(.caption2) }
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
                    Text("iPhone & iPad · v1.2.9").foregroundStyle(.secondary)
                    Text("မြန်မာ · English · ပါဠိ").font(.subheadline)
                }
            }
            card {
                Text("ကီးဘုတ် ဖွင့်ရန် · Enable keyboard").font(.headline)
                Text("1. Open Settings → General → Keyboard → Keyboards.")
                Text("2. Tap Add New Keyboard → Thakhin Keyboard.")
                Text("3. Use the globe key to switch to Thakhin.")
                Button { if let url = URL(string: UIApplication.openSettingsURLString) { UIApplication.shared.open(url) } } label: {
                    Label("Open Settings", systemImage: "gear").frame(maxWidth: .infinity)
                }.buttonStyle(.borderedProminent)
            }
            card {
                Text("စာရိုက်စမ်းရန် · Try typing").font(.headline)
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
    private var translatePage: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("ဘာသာပြန် · Translate").font(.title2.bold())
            card {
                Text("Type, scan or speak the text you choose to translate.").font(.headline)
                HStack(spacing: 8) {
                    Button {
                        if UIImagePickerController.isSourceTypeAvailable(.camera) { media.stop(); cameraOpen = true }
                        else { media.status = "Camera not available on this device. Choose Photos instead." }
                    } label: { Label("ကင်မရာ", systemImage: "camera").frame(maxWidth: .infinity) }
                    .buttonStyle(.bordered).disabled(media.isRecording || media.busy)
                    PhotosPicker(selection: $photoItem, matching: .images) {
                        Label("ဓာတ်ပုံ", systemImage: "photo").frame(maxWidth: .infinity)
                    }.buttonStyle(.bordered).disabled(media.isRecording || media.busy)
                    Button {
                        if media.isRecording { media.stopVoice() } else { media.startVoice() }
                    } label: {
                        Label(media.isRecording ? "ရပ်ရန်" : "အသံ", systemImage: media.isRecording ? "stop.circle" : "mic").frame(maxWidth: .infinity)
                    }.buttonStyle(.bordered).disabled(media.busy && !media.isRecording)
                }
                Picker("ပုံထဲက စာဘာသာ", selection: $media.ocrLanguage) {
                    Text("Automatic").tag("")
                    ForEach(media.ocrLanguages, id: \.self) { code in Text(Locale.current.localizedString(forIdentifier: code) ?? code).tag(code) }
                }
                Picker("အသံ ဘာသာစကား", selection: $media.speechLocale) {
                    ForEach(media.speechLocales, id: \.identifier) { locale in
                        Text(Locale.current.localizedString(forIdentifier: locale.identifier) ?? locale.identifier).tag(locale.identifier)
                    }
                }
                Text("Camera and photos use on-device Apple text recognition; unsupported scripts may not be recognized. Voice uses Apple Speech (some languages require internet). No image/audio files are saved by Thakhin.").font(.footnote).foregroundStyle(.secondary)
                if media.busy { ProgressView() }
                if !media.status.isEmpty { Text(media.status).font(.footnote).foregroundStyle(.secondary) }
                if !media.recognizedText.isEmpty {
                    Text("ရရှိသောစာသား · Preview").font(.subheadline.bold())
                    Text(media.recognizedText).textSelection(.enabled)
                    Button("ဒီစာသားကို သုံးရန်") {
                        media.stop()
                        translateText = media.recognizedText
                    }.buttonStyle(.bordered)
                }
                TextEditor(text: $translateText)
                    .frame(minHeight: 150).padding(6)
                    .background(Color(uiColor: .secondarySystemGroupedBackground))
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                    .accessibilityLabel("Text to translate")
                Picker("ဘာသာပြန်ရန်", selection: $targetLanguage) {
                    ForEach(TranslationHandoff.languages, id: \.code) { language in
                        Text(language.name).tag(language.code)
                    }
                }
                Button {
                    guard let url = TranslationHandoff.url(target: targetLanguage) else { return }
                    // Copy only this user's explicitly entered text; never read the clipboard automatically.
                    UIPasteboard.general.setItems([["public.utf8-plain-text": translateText]], options: [
                        .localOnly: true, .expirationDate: Date().addingTimeInterval(300)
                    ])
                    openURL(url)
                } label: {
                    Label("Copy text & open Google Translate", systemImage: "arrow.up.right.square")
                        .frame(maxWidth: .infinity)
                }.buttonStyle(.borderedProminent)
                    .disabled(translateText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                Button("Clear") { translateText = "" }
                Text("Google Translate opens in your browser. Paste the text there to translate, then copy the result back to your chat. Internet is required. Only when you paste or share will your text be sent to that service.").font(.footnote).foregroundStyle(.secondary)
                Text("စာကို ကူးပြီး Google Translate ဖွင့်ပါ။ အဲဒီမှာ Paste လုပ်ပြီး ဘာသာပြန်ရလဒ်ကို ပြန်ကူးနိုင်ပါတယ်။").font(.footnote).foregroundStyle(.secondary)
            }
            card { Label("Offline quick phrases", systemImage: "text.bubble"); Text("The keyboard's Translate menu still supports 40 built-in Myanmar–English phrases without internet.").foregroundStyle(.secondary) }
        }
        .onChange(of: photoItem) { item in
            guard let item else { return }
            media.stop()
            Task {
                do {
                    if let data = try await item.loadTransferable(type: Data.self), let image = UIImage(data: data) {
                        guard item == photoItem else { return }
                        media.recognize(image)
                    } else { media.status = "Could not open selected photo." }
                } catch { media.status = "Could not open selected photo." }
            }
        }
        .sheet(isPresented: $cameraOpen) {
            TranslationCamera { image in
                cameraOpen = false
                if let image { media.recognize(image) }
            }.ignoresSafeArea()
        }
        .onDisappear { media.stop(); photoItem = nil }
        .onChange(of: scenePhase) { phase in
            if phase == .background || (phase != .active && media.isRecording) { media.stop() }
        }
    }
    private var settings: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("ကီးဘုတ် ဆက်တင်များ").font(.title2.bold())
            card {
                Text("စာရိုက်ကွက်တစ်ခုမှာ Thakhin ကီးဘုတ်ဖွင့်ပြီး › → မီနူး → ဆက်တင်များ ကိုနှိပ်ပါ။").font(.body)
                Text("မြန်မာ၊ English စာလုံးပေါင်း၊ အီမိုဂျီ၊ အတိုကောက်၊ ပွတ်ဆွဲစာရိုက်ခြင်း၊ တုန်ခါမှုနှင့် ကီးဘုတ်အရွယ်အစားတို့ကို ကီးဘုတ်ထဲမှာ ချိန်ညှိနိုင်ပါတယ်။")
                Text("Because Full Access is disabled, the companion app does not share preference storage with the keyboard.").font(.footnote).foregroundStyle(.secondary)
            }
            card { Label("ကိုယ်ရေးလုံခြုံမှု · Privacy", systemImage: "lock.shield"); Text("Thakhin does not collect clipboard history and the keyboard cannot use the microphone. Use the Voice menu to switch to Apple’s system keyboard for dictation. External translation opens only by your explicit choice in the app; your text is never transmitted by the keyboard.").foregroundStyle(.secondary) }
        }
    }
    private func card<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 12, content: content).padding(17).frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(uiColor: .systemBackground)).clipShape(RoundedRectangle(cornerRadius: 16))
            .overlay(RoundedRectangle(cornerRadius: 16).stroke(brand.opacity(0.13), lineWidth: 1))
    }
}
