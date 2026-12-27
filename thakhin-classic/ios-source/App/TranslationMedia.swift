import SwiftUI
import UIKit
import PhotosUI
import Vision
import Speech
import AVFoundation

@MainActor
final class TranslationMediaModel: ObservableObject {
    @Published var recognizedText = ""
    @Published var status = ""
    @Published var isRecording = false
    @Published var busy = false
    @Published var speechLocale = SFSpeechRecognizer.supportedLocales().map(\.identifier).contains(Locale.current.identifier) ? Locale.current.identifier : "en-US"
    @Published var ocrLanguage = ""
    let speechLocales = SFSpeechRecognizer.supportedLocales().sorted { $0.identifier < $1.identifier }
    let ocrLanguages: [String] = {
        let request = VNRecognizeTextRequest()
        request.recognitionLevel = .accurate
        return (try? request.supportedRecognitionLanguages()) ?? []
    }()
    private let audioEngine = AVAudioEngine()
    private var activeRecognizer: SFSpeechRecognizer?
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private var tapInstalled = false
    private var token = UUID()
    private var timer: Timer?
    private var didActivateAudio = false

    func recognize(_ image: UIImage) {
        stop()
        let session = UUID(); token = session
        busy = true; recognizedText = ""; status = "Reading selected photo on this device…"
        let maxDimension = max(image.size.width, image.size.height)
        guard maxDimension > 0 else { busy = false; status = "Invalid image."; return }
        let ratio = min(1, 2000 / maxDimension)
        let size = CGSize(width: image.size.width * ratio, height: image.size.height * ratio)
        let format = UIGraphicsImageRendererFormat(); format.scale = 1
        let upright = UIGraphicsImageRenderer(size: size, format: format).image { _ in
            image.draw(in: CGRect(origin: .zero, size: size))
        }
        guard let cg = upright.cgImage else { busy = false; status = "Could not read image."; return }
        let preferred = ocrLanguage
        DispatchQueue.global(qos: .userInitiated).async {
            let request = VNRecognizeTextRequest()
            request.recognitionLevel = .accurate
            request.usesLanguageCorrection = true
            if preferred.isEmpty { request.automaticallyDetectsLanguage = true }
            else { request.recognitionLanguages = [preferred] }
            do {
                try VNImageRequestHandler(cgImage: cg, orientation: .up).perform([request])
                let result = (request.results ?? []).compactMap { $0.topCandidates(1).first?.string }.joined(separator: "\n")
                DispatchQueue.main.async { [weak self] in
                    guard let self, self.token == session else { return }
                    self.busy = false; self.recognizedText = result
                    self.status = result.isEmpty ? "No text recognized. Try a clearer photo or a supported OCR language." : "Review the recognized text before translating."
                }
            } catch {
                DispatchQueue.main.async { [weak self] in
                    guard let self, self.token == session else { return }
                    self.busy = false; self.status = "Text recognition unavailable for this image/language."
                }
            }
        }
    }

    func startVoice() {
        guard !isRecording && !busy else { return }
        stop()
        let session = UUID(); token = session
        busy = true; recognizedText = ""; status = "Waiting for speech and microphone permissions…"
        let chosen = speechLocales.first(where: { $0.identifier == speechLocale }) ?? Locale(identifier: "en-US")
        SFSpeechRecognizer.requestAuthorization { [weak self] authorization in
            DispatchQueue.main.async {
                guard let self, self.token == session else { return }
                guard authorization == .authorized else { self.stop(); self.status = "Speech recognition permission was not granted."; return }
                AVAudioSession.sharedInstance().requestRecordPermission { [weak self] permitted in
                    DispatchQueue.main.async {
                        guard let self, self.token == session else { return }
                        guard permitted else { self.stop(); self.status = "Microphone permission was not granted."; return }
                        self.beginVoice(chosen, session: session)
                    }
                }
            }
        }
    }

    private func beginVoice(_ locale: Locale, session: UUID) {
        guard let recognizer = SFSpeechRecognizer(locale: locale), recognizer.isAvailable else {
            stop(); status = "Speech recognition is not available for this language/device."; return
        }
        let request = SFSpeechAudioBufferRecognitionRequest()
        request.shouldReportPartialResults = true
        if recognizer.supportsOnDeviceRecognition { request.requiresOnDeviceRecognition = true }
        recognitionRequest = request; activeRecognizer = recognizer
        do {
            let audioSession = AVAudioSession.sharedInstance()
            try audioSession.setCategory(.record, mode: .measurement, options: [])
            try audioSession.setActive(true); didActivateAudio = true
            let input = audioEngine.inputNode
            let format = input.outputFormat(forBus: 0)
            guard format.sampleRate > 0, format.channelCount > 0 else { stop(); status = "Microphone is unavailable."; return }
            input.installTap(onBus: 0, bufferSize: 1024, format: format) { buffer, _ in request.append(buffer) }
            tapInstalled = true
            recognitionTask = recognizer.recognitionTask(with: request) { [weak self] result, error in
                DispatchQueue.main.async {
                    guard let self, self.token == session else { return }
                    if let result { self.recognizedText = result.bestTranscription.formattedString }
                    if result?.isFinal == true || error != nil {
                        self.stop()
                        self.status = self.recognizedText.isEmpty ? "No speech recognized. Try again or choose another language." : "Review the transcript before translating."
                    }
                }
            }
            audioEngine.prepare(); try audioEngine.start()
            busy = false; isRecording = true
            status = recognizer.supportsOnDeviceRecognition ? "Listening on device…" : "Listening using Apple Speech; internet may be needed."
            timer = Timer.scheduledTimer(withTimeInterval: 45, repeats: false) { [weak self] _ in
                DispatchQueue.main.async { self?.stopVoice() }
            }
        } catch {
            stop(); status = "Unable to start microphone. Please try again."
        }
    }

    func stopVoice() {
        stop()
        status = recognizedText.isEmpty ? "Voice stopped." : "Review the transcript before translating."
    }

    func stop() {
        token = UUID()
        timer?.invalidate(); timer = nil
        if audioEngine.isRunning { audioEngine.stop() }
        if tapInstalled { audioEngine.inputNode.removeTap(onBus: 0); tapInstalled = false }
        recognitionRequest?.endAudio(); recognitionRequest = nil
        recognitionTask?.cancel(); recognitionTask = nil; activeRecognizer = nil
        if didActivateAudio {
            try? AVAudioSession.sharedInstance().setActive(false, options: .notifyOthersOnDeactivation)
            didActivateAudio = false
        }
        isRecording = false; busy = false
    }
}

struct TranslationCamera: UIViewControllerRepresentable {
    let onResult: (UIImage?) -> Void
    func makeCoordinator() -> Coordinator { Coordinator(onResult) }
    func makeUIViewController(context: Context) -> UIImagePickerController {
        let picker = UIImagePickerController()
        picker.sourceType = .camera
        picker.delegate = context.coordinator
        return picker
    }
    func updateUIViewController(_ controller: UIImagePickerController, context: Context) {}
    final class Coordinator: NSObject, UIImagePickerControllerDelegate, UINavigationControllerDelegate {
        let result: (UIImage?) -> Void
        init(_ result: @escaping (UIImage?) -> Void) { self.result = result }
        func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey : Any]) {
            result(info[.originalImage] as? UIImage)
        }
        func imagePickerControllerDidCancel(_ picker: UIImagePickerController) { result(nil) }
    }
}
