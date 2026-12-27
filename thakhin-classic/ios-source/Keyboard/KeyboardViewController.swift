import UIKit

final class KeyboardViewController: UIInputViewController {
    private enum Mode: Equatable { case myanmar, english, numbers, symbols, extra, emoji }
    private enum Panel: Hashable { case menu, themes, phrases, calculator, translate, convert, oneHand, height, settings, dictation, limitations }
    private var mode: Mode = .myanmar
    private var language: Mode = .myanmar
    private var panel: Panel?
    private var shift = false, pending = false, toolbar = true
    private var engine: Lexicon?
    private var activeTheme: KeyboardTheme?
    private let prefs = UserDefaults.standard
    private let root = UIStackView(), suggestionRow = UIStackView()
    private var heightConstraint: NSLayoutConstraint?
    private var deleteTimer: Timer?
    private var undo: (original: String, replacement: String)?
    private var emojiCategory = 0, emojiPage = 0
    private var calc = "", calcResult = false, convertToUnicode = true
    private var previewSource = "", previewOutput = ""
    private var info = ""
    private var buttons: [(UIButton, String)] = []
    private var panPath: [String] = []
    private var panStart: CGPoint?
    private var gestureChoices: [Suggestion] = []
    private var gestureToken = ""
    private var previousLayoutWidth: CGFloat = 0

    private var themeID: Int { prefs.integer(forKey: "theme") }
    private func enabled(_ name: String, fallback: Bool = true) -> Bool { prefs.object(forKey: name) == nil ? fallback : prefs.bool(forKey: name) }
    private func number(_ name: String, fallback: Double) -> Double { prefs.object(forKey: name) == nil ? fallback : prefs.double(forKey: name) }
    private var isPad: Bool { traitCollection.userInterfaceIdiom == .pad }
    private var rowHeightKey: String { isPad ? "ipadRowHeight" : "rowHeight" }
    private var myFontKey: String { isPad ? "ipadMyanmarFont" : "fontSize" }
    private var enFontKey: String { isPad ? "ipadEnglishFont" : "englishFont" }
    private var chosenRowHeight: Double { number(rowHeightKey, fallback: KeyboardSizing.rowDefault(isPad: isPad)) }
    private var myFontSize: Double { number(myFontKey, fallback: KeyboardSizing.myanmarDefault(isPad: isPad)) }
    private var enFontSize: Double { number(enFontKey, fallback: KeyboardSizing.englishDefault(isPad: isPad)) }
    private func color(_ hex: Int) -> UIColor { UIColor(red: CGFloat((hex >> 16) & 255)/255, green: CGFloat((hex >> 8) & 255)/255, blue: CGFloat(hex & 255)/255, alpha: 1) }
    // The logo-inspired settings palette is independent of the selected typing theme.
    private var darkPanel: Bool { traitCollection.userInterfaceStyle == .dark }
    private var panelInk: UIColor { color(darkPanel ? 0xE1E8FF : 0x18256B) }
    private var panelAccent: UIColor { color(darkPanel ? 0xB2C3FF : 0x2625A0) }
    private var panelCard: UIColor { color(darkPanel ? 0x252C45 : 0xFFFFFF) }
    private var panelAction: UIColor { color(darkPanel ? 0x344063 : 0xE6EBFF) }
    private var ink: UIColor { panel != nil ? panelInk : (activeTheme.map { color($0.ink) } ?? .label) }
    private var accent: UIColor { panel != nil ? panelAccent : (activeTheme.map { color($0.accent) } ?? .systemTeal) }
    private var keyColor: UIColor { panel != nil ? panelCard : (activeTheme.map { color($0.key) } ?? .secondarySystemBackground) }
    private var actionColor: UIColor { panel != nil ? panelAction : (activeTheme.map { color($0.action) } ?? .tertiarySystemFill) }

    override func viewDidLoad() {
        super.viewDidLoad()
        // The extension's resources and preferences are local: no Full Access, networking, or keystroke history.
        if let folder = Bundle.main.resourceURL { engine = try? Lexicon(directory: folder) }
        root.axis = .vertical; root.spacing = 4
        root.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(root)
        NSLayoutConstraint.activate([
            root.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 4),
            root.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -4),
            root.topAnchor.constraint(equalTo: view.topAnchor, constant: 4),
            root.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -4)
        ])
        heightConstraint = view.heightAnchor.constraint(equalToConstant: 280)
        heightConstraint?.priority = .defaultHigh; heightConstraint?.isActive = true
        let swipe = UIPanGestureRecognizer(target: self, action: #selector(pan(_:)))
        swipe.maximumNumberOfTouches = 1; swipe.cancelsTouchesInView = true
        swipe.delegate = self
        view.addGestureRecognizer(swipe)
        rebuild()
    }
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated); chooseFieldLayout(); rebuild()
    }
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        if abs(view.bounds.width - previousLayoutWidth) > 20 {
            previousLayoutWidth = view.bounds.width
            DispatchQueue.main.async { [weak self] in self?.updateHeight() }
        }
    }
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated); stopDelete(); pending = false; undo = nil
    }
    override func didReceiveMemoryWarning() {
        super.didReceiveMemoryWarning()
        engine?.releaseOtherLanguage(myanmar: language == .myanmar)
    }
    override func textDidChange(_ textInput: UITextInput?) {
        super.textDidChange(textInput); chooseFieldLayout(); updateSuggestions()
    }
    override func selectionDidChange(_ textInput: UITextInput?) {
        super.selectionDidChange(textInput); pending = false
        updateSuggestions()
    }
    private var predictionAllowed: Bool {
        let proxy = textDocumentProxy
        guard proxy.isSecureTextEntry != true, proxy.autocorrectionType != .no else { return false }
        switch proxy.keyboardType {
        case .emailAddress, .URL, .numberPad, .phonePad, .decimalPad, .asciiCapableNumberPad: return false
        default: return proxy.selectedText?.isEmpty != false
        }
    }
    private func before() -> String { predictionAllowed ? String((textDocumentProxy.documentContextBeforeInput ?? "").suffix(80)) : "" }
    private func chooseFieldLayout() {
        let target: Mode?
        switch textDocumentProxy.keyboardType {
        case .numberPad, .phonePad, .decimalPad, .asciiCapableNumberPad: target = .numbers
        case .emailAddress, .URL: target = .english
        default: target = nil
        }
        if let target, mode != target { mode = target; if target == .english { language = .english }; panel = nil; pending = false; rebuild() }
    }
    private func updateHeight() {
        let landscape = view.window?.windowScene?.interfaceOrientation.isLandscape == true
        let rowCount: CGFloat = mode == .numbers ? 5 : 4
        let rows = panel == nil ? rowCount : 4
        let h = KeyboardSizing.rowHeight(isPad: isPad, landscape: landscape, chosen: chosenRowHeight)
        heightConstraint?.constant = CGFloat(h) * rows + 54
    }
    private func clear(_ stack: UIStackView) {
        for item in stack.arrangedSubviews { stack.removeArrangedSubview(item); item.removeFromSuperview() }
    }
    private func palette() {
        let dark = traitCollection.userInterfaceStyle == .dark
        let id = themeID == 0 && dark ? 2 : themeID
        activeTheme = engine?.data.themes.first(where: { $0.id == id }) ?? engine?.data.themes.first
        view.backgroundColor = panel != nil ? color(dark ? 0x171D31 : 0xF1F4FF) : (activeTheme.map { color($0.background) } ?? .systemGray5)
    }
    private func rebuild() {
        guard isViewLoaded else { return }
        palette(); clear(root); buttons = []; updateHeight()
        if let panel { buildPanel(panel); return }
        makeToolbar()
        if mode == .emoji { makeEmoji(); return }
        let rows: [String]
        switch mode {
        case .myanmar: rows = shift ? KeyboardCore.myShift : KeyboardCore.myMain
        case .english: rows = shift ? KeyboardCore.english.map { row in row.split(separator: "|").map { $0.first == "<" ? String($0) : $0.uppercased() }.joined(separator: "|") } : KeyboardCore.english
        case .numbers:
            let digits = "1|2|3|4|5|6|7|8|9|0", my = "၁|၂|၃|၄|၅|၆|၇|၈|၉|၀"
            rows = (language == .myanmar ? [my,digits] : [digits,my]) + ["@|#|$|%|&|*|+|-|=|<DEL>", "(|)|[|]|/|?|!|:|၊|။", "<NUM>|<LANG>|<SPACE>|<SYM>|<ENTER>"]
        case .symbols: rows = ["€|£|¥|₹|₩|¢|©|®|™|•","@|#|$|%|&|*|+|-|=|<DEL>","✓|★|♥|…|~|^|_|<|>|?","<NUM>|<LANG>|<SPACE>|<SYM>|<MORE>|<ENTER>"]
        case .extra: rows = KeyboardCore.myExtra + ["<NUM>|<LANG>|<SPACE>|<SYM>|<ENTER>"]
        case .emoji: rows = []
        }
        let keys = UIStackView(); keys.axis = .vertical; keys.spacing = 4; keys.distribution = .fillEqually
        for row in rows { keys.addArrangedSubview(keyRow(KeyboardCore.keyLabels(row))) }
        let wrapper = UIView(); wrapper.addSubview(keys); keys.translatesAutoresizingMaskIntoConstraints = false
        let hand = prefs.integer(forKey: "hand")
        NSLayoutConstraint.activate([
            keys.topAnchor.constraint(equalTo: wrapper.topAnchor), keys.bottomAnchor.constraint(equalTo: wrapper.bottomAnchor),
            keys.widthAnchor.constraint(equalTo: wrapper.widthAnchor, multiplier: hand == 0 ? 1 : 0.82),
            hand == 2 ? keys.trailingAnchor.constraint(equalTo: wrapper.trailingAnchor) : keys.leadingAnchor.constraint(equalTo: wrapper.leadingAnchor)
        ])
        root.addArrangedSubview(wrapper)
    }
    private func makeToolbar() {
        let row = horizontal()
        let arrow = makeButton(toolbar ? "‹" : "›", action: true, size: 34, label: toolbar ? "Hide keyboard tools" : "Show keyboard tools") { [weak self] in self?.toolbar.toggle(); self?.rebuild() }
        row.addArrangedSubview(arrow); arrow.widthAnchor.constraint(equalToConstant: 40).isActive = true
        if toolbar || (mode != .myanmar && mode != .english) {
            for (icon, label, p) in [("calculator","Calculator",Panel.calculator),("text.bubble","Quick phrases",.phrases),("waveform","Apple Dictation",.dictation),("paintpalette","Themes",.themes),("doc.on.clipboard","Clipboard",.limitations),("square.grid.2x2","Keyboard menu",.menu)] {
                let b = symbol(icon, label: label) { [weak self] in self?.open(p, info: p == .limitations ? "Use the host app’s Copy/Paste commands. Thakhin has no Full Access and does not collect clipboard data." : "") }
                row.addArrangedSubview(b)
            }
        } else {
            clear(suggestionRow); suggestionRow.axis = .horizontal; suggestionRow.spacing = 3; suggestionRow.distribution = .fillEqually
            row.addArrangedSubview(suggestionRow); updateSuggestions()
        }
        let emoji = symbol("face.smiling", label: "Emoji") { [weak self] in guard let self else { return }; self.changeMode(self.mode == .emoji ? self.language : .emoji) }
        row.addArrangedSubview(emoji); emoji.widthAnchor.constraint(equalToConstant: 37).isActive = true
        if needsInputModeSwitchKey {
            let globe = makeButton("🌐", action: true, size: 21, label: "Next system keyboard") {}
            globe.removeTarget(nil, action: nil, for: .allEvents)
            globe.addTarget(self, action: #selector(handleInputModeList(from:with:)), for: .allTouchEvents)
            row.addArrangedSubview(globe); globe.widthAnchor.constraint(equalToConstant: 37).isActive = true
        }
        row.heightAnchor.constraint(equalToConstant: 42).isActive = true
        root.addArrangedSubview(row)
    }
    private func horizontal() -> UIStackView { let s = UIStackView(); s.axis = .horizontal; s.spacing = 3; s.alignment = .fill; s.distribution = .fill; return s }
    private func makeButton(_ title: String, action: Bool = false, size: CGFloat = 21, label: String? = nil, handler: @escaping () -> Void) -> UIButton {
        let b = UIButton(type: .system); b.setTitle(title, for: .normal); b.setTitleColor(ink, for: .normal)
        b.titleLabel?.font = .systemFont(ofSize: size, weight: action ? .semibold : .regular)
        b.titleLabel?.adjustsFontSizeToFitWidth = true; b.titleLabel?.minimumScaleFactor = 0.52; b.titleLabel?.numberOfLines = 1
        b.backgroundColor = action ? actionColor : keyColor; b.layer.cornerRadius = CGFloat(activeTheme?.radius ?? 8)
        b.accessibilityLabel = label ?? title
        b.titleLabel?.baselineAdjustment = .alignCenters
        b.addAction(UIAction { [weak self] _ in
            if self?.enabled("haptic", fallback: false) == true { UISelectionFeedbackGenerator().selectionChanged() }
            handler()
        }, for: .touchUpInside)
        return b
    }
    private func symbol(_ icon: String, label: String, handler: @escaping () -> Void) -> UIButton {
        let b = makeButton("", action: true, size: 19, label: label, handler: handler)
        b.setImage(UIImage(systemName: icon, withConfiguration: UIImage.SymbolConfiguration(pointSize: 19, weight: .medium)), for: .normal)
        b.tintColor = ink; return b
    }
    private func keyRow(_ keys: [String]) -> UIStackView {
        let row = horizontal()
        var first: UIButton?, firstWeight: CGFloat = 1
        for key in keys {
            let special = key.hasPrefix("<")
            let label: String
            switch key {
            case "<SHIFT>": label = shift ? "⬆" : "⇧"
            case "<DEL>": label = "⌫"
            case "<ENTER>": label = "↵"
            case "<SPACE>": label = mode == .myanmar ? "မြန်မာ" : "English"
            case "<LANG>": label = language == .myanmar ? "EN" : "MY"
            case "<NUM>": label = mode == .myanmar ? "၁၂၃" : mode == .english ? "123" : "ABC"
            case "<SYM>": label = mode == .symbols ? "123" : "#+="
            case "<MORE>": label = "ပါဠိ"
            default: label = key.unicodeScalars.count == 1 && key.unicodeScalars.first.map({ KeyboardCore.marks.contains($0) }) == true ? "◌" + key : key
            }
            let size: CGFloat = ["<SHIFT>","<DEL>","<ENTER>"].contains(key) ? 29 : special ? 16 : mode == .myanmar || mode == .extra ? CGFloat(myFontSize) : CGFloat(enFontSize)
            let access = ["<SHIFT>":"Shift","<DEL>":"Delete","<ENTER>":"Return","<SPACE>":"Space","<LANG>":"Switch Myanmar and English","<NUM>":"Numbers or letters","<SYM>":"Symbols","<MORE>":"Rare Myanmar and Pali letters"][key] ?? key
            let b = makeButton(label, action: special && key != "<SPACE>", size: size, label: access) { [weak self] in self?.tap(key) }
            if key == "<ENTER>" { b.backgroundColor = activeTheme.map { color($0.enter) } ?? accent; b.setTitleColor(activeTheme.map { color($0.enterInk) } ?? .white, for: .normal) }
            let weight: CGFloat = key == "<SPACE>" ? 4.2 : key == "<ENTER>" ? 1.45 : key == "<NUM>" ? 1.35 : 1
            row.addArrangedSubview(b); b.setContentHuggingPriority(.defaultLow, for: .horizontal); b.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
            if let first { b.widthAnchor.constraint(equalTo: first.widthAnchor, multiplier: weight/firstWeight).isActive = true } else { first = b; firstWeight = weight }
            if key == "<DEL>" || (mode == .myanmar && KeyboardCore.isConsonant(key)) {
                let hold = UILongPressGestureRecognizer(target: self, action: #selector(longPress(_:)))
                hold.minimumPressDuration = 0.42; b.addGestureRecognizer(hold); b.accessibilityIdentifier = key
            }
            if !special && (mode == .myanmar || mode == .english) { buttons.append((b, key)) }
        }
        return row
    }
    private func changeMode(_ to: Mode) {
        mode = to; if to == .myanmar || to == .english { language = to; engine?.releaseOtherLanguage(myanmar: to == .myanmar) }
        pending = false; shift = false; panel = nil; undo = nil; gestureChoices = []; gestureToken = ""; rebuild()
    }
    private func insert(_ text: String) { if !text.isEmpty { textDocumentProxy.insertText(text) } }
    // Delete only a verified trailing token. Restore only what was removed if the host's deletion behavior differs.
    @discardableResult private func replaceSuffix(_ expected: String, with replacement: String) -> Bool {
        guard predictionAllowed, !expected.isEmpty,
              let source = textDocumentProxy.documentContextBeforeInput, KeyboardCore.hasSuffix(source, expected) else { return false }
        let prefix = KeyboardCore.string(source.unicodeScalars.dropLast(expected.unicodeScalars.count))
        var last = source; var removed = ""
        for _ in 0..<expected.unicodeScalars.count {
            if last == prefix { insert(replacement); return true }
            textDocumentProxy.deleteBackward()
            guard let current = textDocumentProxy.documentContextBeforeInput,
                  current.utf8.count < last.utf8.count,
                  KeyboardCore.hasPrefix(last, current) else { return false }
            let deleted = KeyboardCore.string(last.unicodeScalars.dropFirst(current.unicodeScalars.count))
            removed = deleted + removed
            if !KeyboardCore.hasSuffix(expected, removed) { insert(removed); return false }
            last = current
        }
        if last == prefix { insert(replacement); return true }
        insert(removed); return false
    }
    private func tap(_ key: String, held: Bool = false) {
        if key != "<DEL>" { undo = nil }
        gestureChoices = []; gestureToken = ""
        switch key {
        case "<LANG>": changeMode(language == .myanmar ? .english : .myanmar); return
        case "<NUM>": changeMode(mode == .english || mode == .myanmar ? .numbers : language); return
        case "<SYM>": changeMode(mode == .symbols ? .numbers : .symbols); return
        case "<MORE>": changeMode(.extra); return
        case "<SHIFT>": shift.toggle(); rebuild(); return
        case "<DEL>":
            if pending { pending = false; updateSuggestions(); return }
            if let undo, replaceSuffix(undo.replacement + " ", with: undo.original + " ") { self.undo = nil }
            else { self.undo = nil; textDocumentProxy.deleteBackward() }
        case "<ENTER>": pending = false; insert("\n")
        case "<SPACE>":
            if pending { pending = false; insert(" ") }
            else if mode == .myanmar, predictionAllowed, enabled("myAuto"), let correction = engine?.autocorrectMyanmar(before()) {
                let token = KeyboardCore.tail(before(), myanmar: true)
                if replaceSuffix(token, with: correction + " ") { undo = (token, correction) } else { insert(" ") }
            } else if mode == .english, predictionAllowed, let engine {
                let raw = KeyboardCore.tail(before(), myanmar: false)
                let expansion = enabled("shortcuts") ? engine.shortcut(raw) : nil
                let correction = enabled("enAuto") ? engine.autocorrectEnglish(raw, expand: false) : nil
                let final = expansion ?? correction
                if let final, replaceSuffix(raw, with: final + " ") { undo = (raw, final) } else { insert(" ") }
            } else { insert(" ") }
        default:
            if mode == .myanmar {
                let edit = KeyboardCore.myanmarKey(key, before: before(), pending: pending, held: held)
                pending = edit.pending; insert(edit.insert)
            } else { pending = false; insert(key) }
            if toolbar || (mode == .english && shift) { toolbar = false; if mode == .english { shift = false }; rebuild(); return }
        }
        updateSuggestions()
    }
    private func updateSuggestions() {
        guard !toolbar, panel == nil, mode == .english || mode == .myanmar, suggestionRow.superview != nil else { return }
        clear(suggestionRow)
        let choices: [Suggestion]
        if !predictionAllowed { choices = [] }
        else if pending { choices = [Suggestion("◌ေ", insert: "")] }
        else if !gestureChoices.isEmpty { choices = gestureChoices }
        else if mode == .myanmar { choices = engine?.myanmarSuggestions(before(), allowEmoji: enabled("myEmoji")) ?? [] }
        else { choices = engine?.englishSuggestions(before(), allowCorrection: enabled("enAuto"), allowEmoji: enabled("enEmoji")) ?? [] }
        if choices.isEmpty { let l = UILabel(); l.text = mode == .myanmar ? "မြန်မာ" : "English"; l.textColor = ink; l.textAlignment = .center; suggestionRow.addArrangedSubview(l) }
        for choice in choices {
            suggestionRow.addArrangedSubview(makeButton(choice.label, action: true, size: 16) { [weak self] in self?.apply(choice) })
        }
    }
    private func apply(_ choice: Suggestion) {
        guard predictionAllowed, choice.expected.isEmpty || KeyboardCore.hasSuffix(before(), choice.expected) else { return }
        if choice.replace { _ = replaceSuffix(choice.expected, with: choice.insert) } else { insert(choice.insert) }
        undo = nil; pending = false; gestureChoices = []; gestureToken = ""; updateSuggestions()
    }
    @objc private func longPress(_ gesture: UILongPressGestureRecognizer) {
        guard let key = gesture.view?.accessibilityIdentifier else { return }
        if gesture.state == .began {
            tap(key, held: true)
            if key == "<DEL>" {
                deleteTimer = Timer.scheduledTimer(withTimeInterval: 0.10, repeats: true) { [weak self] _ in self?.tap("<DEL>") }
            }
        } else if gesture.state == .ended || gesture.state == .cancelled || gesture.state == .failed { stopDelete() }
    }
    private func stopDelete() { deleteTimer?.invalidate(); deleteTimer = nil }
    @objc private func pan(_ g: UIPanGestureRecognizer) {
        guard panel == nil, predictionAllowed, enabled("swipe"), mode == .english || mode == .myanmar else { return }
        let location = g.location(in: view)
        if g.state == .began { panPath = []; if let first = panStart { recordPan(first) } }
        if g.state == .began || g.state == .changed { recordPan(location) }
        if g.state == .ended {
            recordPan(location)
            if panPath.count >= 3, let engine {
                let candidates = mode == .english ? engine.data.englishCommon : engine.data.myanmarCommon
                let path = panPath.joined().lowercased()
                let best = candidates.filter { $0.count > 1 }.map { ($0, swipeDistance(path, $0.lowercased())) }.sorted { ($0.1, $0.0) < ($1.1, $1.0) }.prefix(3).filter { $0.1 < max(4, path.count) }
                if let word = best.first?.0 {
                    let suffix = word + (mode == .english ? " " : "")
                    insert(suffix); gestureToken = suffix
                    gestureChoices = best.map { Suggestion($0.0, expected: suffix, insert: $0.0 + (mode == .english ? " " : ""), replace: true) }
                    toolbar = false; rebuild()
                }
            }
            panPath = []
        }
    }
    private func recordPan(_ point: CGPoint) {
        if let match = buttons.first(where: { $0.0.convert($0.0.bounds, to: view).insetBy(dx: -2, dy: -1).contains(point) }), panPath.last != match.1 {
            if panPath.count < 32 { panPath.append(match.1) }
        }
    }
    private func swipeDistance(_ a: String, _ b: String) -> Int {
        let aa = Array(a.unicodeScalars), bb = Array(b.unicodeScalars)
        var prev = Array(0...bb.count)
        for (i, x) in aa.enumerated() {
            var row = [i + 1]
            for (j, y) in bb.enumerated() { row.append(min(row[j]+1, prev[j+1]+1, prev[j]+(x == y ? 0 : 1))) }
            prev = row
        }
        return prev.last ?? 100
    }
}
extension KeyboardViewController: UIGestureRecognizerDelegate {
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        guard gestureRecognizer is UIPanGestureRecognizer, panel == nil, enabled("swipe"), predictionAllowed else { return false }
        let point = touch.location(in: view)
        guard buttons.contains(where: { $0.0.convert($0.0.bounds, to: view).contains(point) }) else { return false }
        panStart = point; return true
    }
}

extension KeyboardViewController {
    private func open(_ selected: Panel, info: String = "") {
        self.info = info; panel = selected; pending = false; undo = nil; previewOutput = ""; previewSource = ""
        if selected == .translate || selected == .convert { previewSource = String((textDocumentProxy.selectedText ?? "").prefix(500)) }
        rebuild()
    }
    private func closePanel() { panel = nil; rebuild() }
    private func textLabel(_ text: String, size: CGFloat = 15) -> UILabel {
        let l = UILabel(); l.text = text; l.textColor = ink; l.font = .systemFont(ofSize: size + (panel != nil && isPad ? 3 : 0), weight: .medium)
        l.numberOfLines = 0; l.textAlignment = .center; return l
    }
    private func scrollBody() -> UIStackView {
        let scroll = UIScrollView(); scroll.showsVerticalScrollIndicator = true; scroll.alwaysBounceVertical = true
        let body = UIStackView(); body.axis = .vertical; body.spacing = 5; body.translatesAutoresizingMaskIntoConstraints = false
        scroll.addSubview(body); NSLayoutConstraint.activate([
            body.leadingAnchor.constraint(equalTo: scroll.contentLayoutGuide.leadingAnchor, constant: 2),
            body.trailingAnchor.constraint(equalTo: scroll.contentLayoutGuide.trailingAnchor, constant: -2),
            body.topAnchor.constraint(equalTo: scroll.contentLayoutGuide.topAnchor, constant: 2),
            body.bottomAnchor.constraint(equalTo: scroll.contentLayoutGuide.bottomAnchor, constant: -2),
            body.widthAnchor.constraint(equalTo: scroll.frameLayoutGuide.widthAnchor, constant: -4)
        ])
        root.addArrangedSubview(scroll); return body
    }
    private func item(_ title: String, size: CGFloat = 15, handler: @escaping () -> Void) -> UIButton {
        let button = makeButton(title, action: true, size: size + (panel != nil && isPad ? 3 : 0), handler: handler)
        button.heightAnchor.constraint(greaterThanOrEqualToConstant: 42).isActive = true; return button
    }
    private func buildPanel(_ panel: Panel) {
        let titles: [Panel: String] = [.menu:"Thakhin · ကီးဘုတ်မီနူး",.themes:"အပြင်အဆင် · Themes",.phrases:"အမြန်စာစု · Phrases",.calculator:"ဂဏန်းတွက်စက် · Calculator",.translate:"ဘာသာပြန် · Translate",.convert:"Unicode ⇄ Zawgyi",.oneHand:"လက်တစ်ဖက်သုံး · One hand",.height:"အရွယ်အစား · Size",.settings:"စာရိုက် ဆက်တင်များ",.dictation:"အသံဖြင့်စာရိုက် · Dictation",.limitations:"iOS ကီးဘုတ် အကူအညီ"]
        let head = horizontal(); head.addArrangedSubview(textLabel(titles[panel] ?? "Thakhin"))
        let back = makeButton("×", action: true, size: 29, label: "Close menu") { [weak self] in self?.closePanel() }
        head.addArrangedSubview(back); back.widthAnchor.constraint(equalToConstant: 44).isActive = true
        head.heightAnchor.constraint(equalToConstant: 42).isActive = true; root.addArrangedSubview(head)
        let body = scrollBody()
        switch panel {
        case .menu:
            let tools: [(String,String,Panel?)] = [
                ("face.smiling","အီမိုဂျီ\nEmoji",nil),("waveform","အသံဖြင့်\nDictation",.dictation),("doc.on.clipboard","ကလစ်ဘုတ်\nClipboard",.limitations),
                ("text.bubble","အမြန်စာစု\nPhrases",.phrases),("calculator","ဂဏန်းတွက်\nCalculator",.calculator),("arrow.left.arrow.right","ဇော်ဂျီ ⇄ Unicode",.convert),
                ("hand.point.left","လက်တစ်ဖက်သုံး\nOne hand",.oneHand),("character.bubble","ဘာသာပြန်\nTranslate",.translate),("paintpalette","အပြင်အဆင်\nThemes",.themes),
                ("rectangle.dashed","ကီးဘုတ်အလွတ် · Floating",.limitations),("arrow.up.and.down","အမြင့်\nSize",.height),("gearshape","ဆက်တင်များ\nSettings",.settings)
            ]
            for start in stride(from: 0, to: tools.count, by: 3) {
                let row = horizontal(); row.distribution = .fillEqually
                for i in start..<min(start + 3, tools.count) {
                    let tool = tools[i]; var config = UIButton.Configuration.filled()
                    config.title = tool.1; config.image = UIImage(systemName: tool.0); config.imagePlacement = .top; config.imagePadding = 5
                    config.baseBackgroundColor = keyColor; config.baseForegroundColor = ink; config.cornerStyle = .medium; config.titleAlignment = .center
                    config.titleTextAttributesTransformer = UIConfigurationTextAttributesTransformer { [weak self] incoming in
                        var result = incoming; result.font = .systemFont(ofSize: self?.isPad == true ? 17 : 14, weight: .medium); return result
                    }
                    let button = UIButton(configuration: config); button.titleLabel?.font = .systemFont(ofSize: 13); button.titleLabel?.numberOfLines = 2
                    button.heightAnchor.constraint(equalToConstant: isPad ? 80 : 70).isActive = true
                    button.addAction(UIAction { [weak self] _ in
                        guard let self else { return }
                        if i == 0 { self.changeMode(.emoji) }
                        else if i == 1 { self.open(.dictation) }
                        else if i == 2 { self.open(.limitations, info: "Use the host app’s Copy or Paste commands. This keyboard does not collect clipboard data and does not request Full Access.") }
                        else if i == 9 { self.open(.limitations, info: "iOS controls the input window. Android-style draggable floating mode is unavailable; use one-handed width or keyboard size.") }
                        else if let p = tool.2 { self.open(p) }
                    }, for: .touchUpInside); row.addArrangedSubview(button)
                }
                body.addArrangedSubview(row)
            }
        case .themes:
            for theme in engine?.data.themes ?? [] {
                let b = item((themeID == theme.id ? "✓ " : "") + theme.group + " · " + theme.name) { [weak self] in self?.prefs.set(theme.id, forKey: "theme"); self?.rebuild() }
                b.backgroundColor = color(theme.key); b.setTitleColor(color(theme.ink), for: .normal); body.addArrangedSubview(b)
            }
        case .phrases:
            body.addArrangedSubview(textLabel("Offline common phrases"))
            for pair in engine?.data.phrases ?? [] where pair.count == 2 {
                let value = pair[language == .myanmar ? 0 : 1]
                body.addArrangedSubview(item(value) { [weak self] in self?.insert(value); self?.closePanel() })
            }
        case .calculator:
            let display = textLabel(calc.isEmpty ? "0" : calc, size: 22); body.addArrangedSubview(display)
            for r in ["7|8|9|÷|⌫","4|5|6|×|AC","1|2|3|−|%","(|0|.|+|="] {
                let row = horizontal(); row.distribution = .fillEqually
                for key in r.components(separatedBy: "|") {
                    let actual = key
                    row.addArrangedSubview(item(actual, size: 20) { [weak self] in self?.calcKey(actual) })
                }; body.addArrangedSubview(row)
            }
            let controls = horizontal(); controls.distribution = .fillEqually
            controls.addArrangedSubview(item(")") { [weak self] in self?.calcKey(")") })
            controls.addArrangedSubview(item("Insert") { [weak self] in guard let self, self.calcResult else { return }; self.insert(self.calc); self.closePanel() })
            controls.addArrangedSubview(item("၁၂၃ Insert") { [weak self] in
                guard let self, self.calcResult else { return }
                let digits = Array("၀၁၂၃၄၅၆၇၈၉"), value = self.calc.map { ch in ch.wholeNumberValue.map { $0 < 10 ? String(digits[$0]) : String(ch) } ?? String(ch) }.joined()
                self.insert(value); self.closePanel()
            }); body.addArrangedSubview(controls)
        case .convert, .translate:
            body.addArrangedSubview(textLabel("Select text in the host app, then open this tool. Preview before inserting."))
            if panel == .translate {
                body.addArrangedSubview(textLabel("Offline: 40 common Myanmar–English phrases. For full sentences or more languages, copy in the host app, open Thakhin → Translate, paste and choose Google Translate."))
                body.addArrangedSubview(textLabel("စာကြောင်းအပြည့်ဘာသာပြန်ရန် စာကို Copy လုပ်ပြီး Thakhin app → Translate တွင် Paste လုပ်ပါ။"))
            }
            body.addArrangedSubview(textLabel(previewSource.isEmpty ? "No text selected" : previewSource))
            if panel == .convert {
                body.addArrangedSubview(item(convertToUnicode ? "Zawgyi → Unicode · switch" : "Unicode → Zawgyi · switch") { [weak self] in
                    self?.convertToUnicode.toggle(); self?.previewOutput = ""; self?.rebuild()
                })
            }
            body.addArrangedSubview(item(panel == .translate ? "ရွေးထားသည့် စာစုကို ဘာသာပြန်ရန်" : "ရွေးထားသည့် စာသားကို ပြောင်းရန်") { [weak self] in
                guard let self, !self.previewSource.isEmpty, let engine = self.engine else { return }
                self.previewOutput = panel == .translate ? engine.translate(self.previewSource) ?? "" : KeyboardCore.regexConvert(self.previewSource, rules: self.convertToUnicode ? engine.data.toUnicode : engine.data.toZawgyi)
                self.info = self.previewOutput.isEmpty ? "No offline phrase match. Only 40 phrase pairs are supported." : ""; self.rebuild()
            })
            if !previewOutput.isEmpty {
                body.addArrangedSubview(textLabel(previewOutput))
                body.addArrangedSubview(item("စာသား ထည့်ရန်") { [weak self] in
                    guard let self, self.textDocumentProxy.selectedText == self.previewSource else { self?.info = "Selection changed. Please reopen the tool."; self?.rebuild(); return }
                    self.insert(self.previewOutput); self.closePanel()
                })
            }
            if !info.isEmpty { body.addArrangedSubview(textLabel(info)) }
        case .oneHand:
            for (id, label) in ["ပုံမှန်အကျယ်","ဘယ်လက်သုံး","ညာလက်သုံး"].enumerated() {
                body.addArrangedSubview(item((prefs.integer(forKey: "hand") == id ? "✓ " : "") + label) { [weak self] in self?.prefs.set(id, forKey: "hand"); self?.closePanel() })
            }
        case .height:
            body.addArrangedSubview(textLabel("ခလုတ်အမြင့် · Key height"))
            for value in (isPad ? [46,50,54,56,58,62,66] : [46,50,54,58,62]) {
                body.addArrangedSubview(item((Int(chosenRowHeight) == value ? "✓ " : "") + "\(value) pt") { [weak self] in
                    guard let self else { return }; self.prefs.set(Double(value), forKey: self.rowHeightKey); self.rebuild()
                })
            }
            body.addArrangedSubview(textLabel("မြန်မာစာလုံးအရွယ် · Myanmar"))
            for value in (isPad ? [28,30,32,34,36,38,40] : [20,23,25,28,30,32,34]) {
                body.addArrangedSubview(item((Int(myFontSize) == value ? "✓ " : "") + "\(value) pt") { [weak self] in
                    guard let self else { return }; self.prefs.set(Double(value), forKey: self.myFontKey); self.rebuild()
                })
            }
            body.addArrangedSubview(textLabel("အင်္ဂလိပ်စာလုံးအရွယ် · English"))
            for value in (isPad ? [22,24,26,28,30,32] : [20,22,24,26,28]) {
                body.addArrangedSubview(item((Int(enFontSize) == value ? "✓ " : "") + "\(value) pt") { [weak self] in
                    guard let self else { return }; self.prefs.set(Double(value), forKey: self.enFontKey); self.rebuild()
                })
            }
            body.addArrangedSubview(item("ပုံမှန်အရွယ် ပြန်ထားရန် · Reset") { [weak self] in
                guard let self else { return }
                for key in [self.rowHeightKey,self.myFontKey,self.enFontKey] { self.prefs.removeObject(forKey: key) }
                self.rebuild()
            })
        case .settings:
            let heading = textLabel("စာရိုက်ခြင်းနှင့် စာလုံးအကြံပြုချက်", size: 17)
            heading.textAlignment = .left; body.addArrangedSubview(heading)
            for (key, label, fallback) in [
                ("myAuto","မြန်မာ စာလုံးပေါင်းအလိုအလျောက်ပြင်ရန်\nMyanmar autocorrect",true),
                ("enAuto","အင်္ဂလိပ် စာလုံးပေါင်းအလိုအလျောက်ပြင်ရန်\nEnglish autocorrect",true),
                ("myEmoji","မြန်မာ အီမိုဂျီ အကြံပြုချက်\nMyanmar emoji",true),
                ("enEmoji","အင်္ဂလိပ် အီမိုဂျီ အကြံပြုချက်\nEnglish emoji",true),
                ("shortcuts","အတိုကောက်စာရိုက်ခြင်း · hi, ne, metta",true),
                ("swipe","ပွတ်ဆွဲစာရိုက်ခြင်း (စမ်းသပ်ဆဲ)\nSwipe typing",true),
                ("haptic","ခလုတ်နှိပ် တုန်ခါမှု\nHaptic feedback",false)
            ] {
                let row = horizontal()
                row.isLayoutMarginsRelativeArrangement = true
                row.layoutMargins = UIEdgeInsets(top: 8, left: 12, bottom: 8, right: 12)
                row.backgroundColor = keyColor; row.layer.cornerRadius = 12; row.layer.borderWidth = 0.5; row.layer.borderColor = panelAction.cgColor; row.alignment = .center
                let labelView = textLabel(label); labelView.textAlignment = .left
                row.addArrangedSubview(labelView)
                let toggle = UISwitch(); toggle.isOn = enabled(key, fallback: fallback); toggle.onTintColor = accent
                toggle.setContentHuggingPriority(.required, for: .horizontal)
                toggle.setContentCompressionResistancePriority(.required, for: .horizontal)
                toggle.accessibilityLabel = label
                toggle.addAction(UIAction { [weak self, weak toggle] _ in if let toggle { self?.prefs.set(toggle.isOn, forKey: key) } }, for: .valueChanged)
                row.addArrangedSubview(toggle); row.heightAnchor.constraint(greaterThanOrEqualToConstant: 48).isActive = true; body.addArrangedSubview(row)
            }
            let appearance = textLabel("ပုံပန်းသဏ္ဍာန်နှင့် အရွယ်အစား", size: 17)
            appearance.textAlignment = .left; body.addArrangedSubview(appearance)
            body.addArrangedSubview(item("အပြင်အဆင်များ · Themes") { [weak self] in self?.open(.themes) })
            body.addArrangedSubview(item("လက်ကွက်နှင့် စာလုံးအရွယ် · Size") { [weak self] in self?.open(.height) })
            body.addArrangedSubview(textLabel("စာရိုက်သမျှ မှတ်တမ်းမတင်ပါ။ အင်တာနက်နှင့် Full Access မလိုပါ။"))
        case .dictation:
            body.addArrangedSubview(textLabel("iOS third-party keyboards cannot access the microphone. Use Apple's keyboard microphone for system dictation."))
            body.addArrangedSubview(textLabel("🌐 ကမ္ဘာလုံးကို ဖိထားပြီး Apple English keyboard ရွေးပါ။ ပြီးရင် မိုက်ခလုတ်ကို နှိပ်ပါ။"))
            let switcher = makeButton("🌐 ကီးဘုတ် ရွေးရန်", action: true, size: 20, label: "Hold to choose system keyboard") {}
            switcher.removeTarget(nil, action: nil, for: .allEvents)
            switcher.addTarget(self, action: #selector(handleInputModeList(from:with:)), for: .allTouchEvents)
            switcher.heightAnchor.constraint(greaterThanOrEqualToConstant: 48).isActive = true
            body.addArrangedSubview(switcher)
            body.addArrangedSubview(item("နောက်ကီးဘုတ် ပြောင်းရန်") { [weak self] in self?.advanceToNextInputMode() })
        case .limitations:
            body.addArrangedSubview(textLabel(info.isEmpty ? "Full Access ဖွင့်ရန် မလိုပါ။" : info))
        }
    }
    private func calcKey(_ key: String) {
        if key == "AC" { calc = ""; calcResult = false }
        else if key == "⌫" { if !calc.isEmpty { calc.removeLast() }; calcResult = false }
        else if key == "=" { do { var parser = Calculator(calc); calc = try parser.run(); calcResult = true } catch { calc = "Error"; calcResult = false } }
        else { if calc == "Error" || (calcResult && !"×÷−+".contains(key)) { calc = "" }; calcResult = false; if calc.count < 64 { calc += key } }
        rebuild()
    }
    private func makeEmoji() {
        let entries = engine?.emojis() ?? []
        var categories: [String] = []
        for (category, _) in entries where !categories.contains(category) { categories.append(category) }
        guard !categories.isEmpty else { root.addArrangedSubview(textLabel("Emoji data unavailable")); return }
        emojiCategory = min(emojiCategory, categories.count - 1)
        let current = categories[emojiCategory], values = entries.filter { $0.0 == current }.map { $0.1 }
        let pages = max(1, (values.count + 29)/30); emojiPage = min(emojiPage, pages - 1)
        let nav = horizontal()
        nav.addArrangedSubview(item("‹") { [weak self] in guard let self else { return }; self.emojiCategory = (self.emojiCategory + categories.count - 1) % categories.count; self.emojiPage = 0; self.rebuild() })
        nav.addArrangedSubview(textLabel(current + "  \(emojiPage+1)/\(pages)", size: 13))
        nav.addArrangedSubview(item("›") { [weak self] in guard let self else { return }; self.emojiCategory = (self.emojiCategory + 1) % categories.count; self.emojiPage = 0; self.rebuild() })
        root.addArrangedSubview(nav)
        let grid = UIStackView(); grid.axis = .vertical; grid.spacing = 3; grid.distribution = .fillEqually
        let page = Array(values.dropFirst(emojiPage*30).prefix(30))
        for start in stride(from: 0, to: 30, by: 10) {
            let row = horizontal(); row.distribution = .fillEqually
            for index in start..<start+10 {
                if index < page.count { let emoji = page[index]; row.addArrangedSubview(makeButton(emoji, size: 23) { [weak self] in self?.insert(emoji) }) }
                else { row.addArrangedSubview(UIView()) }
            }
            grid.addArrangedSubview(row)
        }
        root.addArrangedSubview(grid)
        let bottom = horizontal(); bottom.distribution = .fillEqually
        bottom.addArrangedSubview(item("ABC") { [weak self] in guard let self else { return }; self.changeMode(self.language) })
        bottom.addArrangedSubview(item("◀ Page") { [weak self] in guard let self else { return }; self.emojiPage = (self.emojiPage + pages - 1) % pages; self.rebuild() })
        bottom.addArrangedSubview(item("Page ▶") { [weak self] in guard let self else { return }; self.emojiPage = (self.emojiPage + 1) % pages; self.rebuild() })
        bottom.addArrangedSubview(item("⌫", size: 25) { [weak self] in self?.textDocumentProxy.deleteBackward() })
        root.addArrangedSubview(bottom)
    }
}
