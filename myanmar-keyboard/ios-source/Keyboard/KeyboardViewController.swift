import UIKit

final class KeyboardViewController: UIInputViewController {
    private enum Layout { case myanmar, english, numbers, symbols, emoji }
    private var layout: Layout = .myanmar
    private var uppercase = false
    private var theme = 0
    private var pendingPrefix = ""
    private let stack = UIStackView()
    private var heightConstraint: NSLayoutConstraint?
    private let vowels = Set("ါာိီုူေဲံ့း္်ျြွှ")
    private let bases = Set("ကခဂဃငစဆဇဈညဋဌဍဎဏတထဒဓနပဖဗဘမယရလဝသဟဠအဣဤဥဦဧဩဪ")
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemGray5
        stack.axis = .vertical
        stack.spacing = 4
        stack.distribution = .fillEqually
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 4),
            stack.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -4),
            stack.topAnchor.constraint(equalTo: view.topAnchor, constant: 4),
            stack.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -4)
        ])
        heightConstraint = view.heightAnchor.constraint(equalToConstant: 300)
        heightConstraint?.priority = .defaultHigh
        heightConstraint?.isActive = true
        rebuild()
    }
    override func textDidChange(_ textInput: UITextInput?) {
        super.textDidChange(textInput)
        let type = textDocumentProxy.keyboardType
        if type == .numberPad || type == .phonePad || type == .decimalPad {
            if layout != .numbers { layout = .numbers; rebuild() }
        } else if type == .emailAddress || type == .URL {
            if layout != .english { layout = .english; rebuild() }
        }
    }
    override func selectionDidChange(_ textInput: UITextInput?) {
        super.selectionDidChange(textInput)
        pendingPrefix = ""
    }
    private func rebuild() {
        view.backgroundColor = theme == 1 ? .systemGray5 : theme == 2 ? UIColor(white: 0.15, alpha: 1) : theme == 3 ? UIColor(red: 0.06, green: 0.17, blue: 0.2, alpha: 1) : .systemGray5
        for row in stack.arrangedSubviews {
            stack.removeArrangedSubview(row); row.removeFromSuperview()
        }
        addRow(["MY", "EN", "123", "#+=", "☺", "⇄", "🎨"])
        switch layout {
        case .myanmar:
            let rows = uppercase ? ["ဳဴဵဨၐၑၒၓဢ","ဋဌဍဎၔၕၖၗၘၙ","ဈဃဿဣဤဥဦဧဩဪ","ဠဉဏ၌၍၏"] : ["ဇဗဂဒဓရဝွှဲံ","ဆတနမအပကငသစဟ","ေျိီ်ါ့ြုူး","ဖထခလဘညာယဥ"]
            for letters in rows { addRow(letters.unicodeScalars.map { String($0) }) }
            addRow(["⇧", "ဏ", "္", "၊", "။"])
        case .english:
            for letters in ["qwertyuiop", "asdfghjkl", "zxcvbnm"] {
                let row = Array(uppercase ? letters.uppercased() : letters).map(String.init)
                addRow(letters == "zxcvbnm" ? ["⇧"] + row + ["⌫"] : row)
            }
        case .emoji:
            addRow(["😀","😂","😍","🥰","😊","😎","😭","🤔"])
            addRow(["👍","🙏","❤️","💚","🎉","🔥","✨","⭐"])
        case .symbols:
            for letters in ["€£¥₹₩¢©®™•", "@#$%&*+-=", "✓★♥…~^_<>?"] { addRow(letters.unicodeScalars.map { String($0) }) }
        case .numbers:
            for letters in ["1234567890", "၀၁၂၃၄၅၆၇၈၉", "@#$%&*+-=", "()[]/?!:;"] {
                addRow(letters.unicodeScalars.map { String($0) })
            }
        }
        addRow(["🌐", "⌫", ",", "Space", ".", "↵"])
    }
    private func addRow(_ labels: [String]) {
        let row = UIStackView()
        row.axis = .horizontal
        row.spacing = 4
        row.distribution = .fillEqually
        for key in labels {
            let button = UIButton(type: .system)
            let visible = key.count == 1 && key.first.map({ vowels.contains($0) }) == true ? "◌" + key : key
            button.setTitle(visible, for: .normal)
            button.titleLabel?.font = .systemFont(ofSize: 18)
            button.setTitleColor(theme == 2 || theme == 3 ? .white : .label, for: .normal)
            button.backgroundColor = theme == 2 ? .darkGray : theme == 3 ? UIColor(red: 0.14, green: 0.31, blue: 0.35, alpha: 1) : .systemBackground
            button.layer.cornerRadius = 6
            button.accessibilityLabel = key
            button.addAction(UIAction { [weak self] _ in self?.tap(key) }, for: .touchUpInside)
            row.addArrangedSubview(button)
        }
        stack.addArrangedSubview(row)
    }
    private func expandSpace() {
        let replacements = ["hi":"hello", "ne":"နေကောင်းလား", "gm":"good morning", "gn":"good night", "ty":"thank you", "thx":"thanks", "mgl":"မင်္ဂလာပါ", "kzt":"ကျေးဇူးတင်ပါတယ်"]
        let type = textDocumentProxy.keyboardType
        if layout == .english, type != .emailAddress, type != .URL,
           let before = textDocumentProxy.documentContextBeforeInput,
           before.last?.isWhitespace == false,
           let word = before.split(whereSeparator: { $0.isWhitespace }).last,
           let replacement = replacements[String(word).lowercased()] {
            for _ in word { textDocumentProxy.deleteBackward() }
            textDocumentProxy.insertText(replacement + " ")
        } else { textDocumentProxy.insertText(" ") }
    }
    private func tap(_ key: String) {
        switch key {
        case "MY": pendingPrefix = ""; layout = .myanmar; rebuild()
        case "EN": pendingPrefix = ""; layout = .english; rebuild()
        case "123": pendingPrefix = ""; layout = .numbers; rebuild()
        case "☺": pendingPrefix = ""; layout = .emoji; rebuild()
        case "#+=": pendingPrefix = ""; layout = .symbols; rebuild()
        case "🌐": pendingPrefix = ""; layout = layout == .myanmar ? .english : .myanmar; rebuild()
        case "⇄": pendingPrefix = ""; advanceToNextInputMode()
        case "🎨": theme = (theme + 1) % 4; rebuild()
        case "⇧": uppercase.toggle(); rebuild()
        case "⌫":
            if !pendingPrefix.isEmpty { pendingPrefix.removeLast() }
            else { textDocumentProxy.deleteBackward() }
        case "Space": pendingPrefix = ""; expandSpace()
        case "↵": pendingPrefix = ""; textDocumentProxy.insertText("\n")
        default:
            if layout == .myanmar, let ch = key.first {
                let previous = textDocumentProxy.documentContextBeforeInput?.last
                if key == "ေ" || (key == "ြ" && (previous == nil || previous?.isWhitespace == true)) {
                    pendingPrefix += key; return
                }
                if bases.contains(ch) && !pendingPrefix.isEmpty {
                    textDocumentProxy.insertText(key + pendingPrefix)
                    pendingPrefix = ""
                    return
                }
            }
            if !pendingPrefix.isEmpty {
                textDocumentProxy.insertText(pendingPrefix); pendingPrefix = ""
            }
            textDocumentProxy.insertText(key)
        }
    }
}
