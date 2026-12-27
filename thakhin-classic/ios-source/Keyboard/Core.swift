import Foundation

struct KeyboardTheme: Codable {
    let id: Int
    let name, group: String
    let background, end, key, action, ink, accent, enter, enterInk, radius: Int
}

struct KeyboardData: Decodable {
    let englishCommon, myanmarCommon: [String]
    let englishTypos, myanmarTypos: [String: String]
    let myanmarContext: [String: [String]]
    let themes: [KeyboardTheme]
    let phrases, toUnicode, toZawgyi: [[String]]
    static func read(_ directory: URL) throws -> KeyboardData {
        try JSONDecoder().decode(Self.self, from: Data(contentsOf: directory.appendingPathComponent("keyboard-data.json")))
    }
}
struct Suggestion: Equatable {
    let label: String
    let expected: String
    let insert: String
    let replace: Bool
    init(_ label: String, expected: String = "", insert: String? = nil, replace: Bool = false) {
        self.label = label; self.expected = expected; self.insert = insert ?? label; self.replace = replace
    }
}

enum KeyboardCore {
    static let myMain = ["ဆ|တ|န|မ|အ|ပ|က|င|သ|စ|ဟ", "ေ|ျ|ိ|်|ါ|့|ြ|ု|ူ|း|ဒ", "<SHIFT>|ဖ|ထ|ခ|လ|ဘ|ည|ာ|ယ|<DEL>", "<NUM>|<LANG>|ဝ|<SPACE>|ရ|<ENTER>"]
    static let myShift = ["ဇ|ဗ|ဂ|ဃ|ဓ|ဈ|ဏ|ဋ|ဌ|ဍ|ဎ", "ဲ|ီ|ံ|ွ|ှ|္|ဿ|ဥ|ဦ|ဧ|ဠ", "<SHIFT>|ဉ|ဣ|ဤ|ဩ|ဪ|၌|၍|၏|<DEL>", "<NUM>|<LANG>|င်္|<SPACE>|။|<ENTER>"]
    static let myExtra = ["ဳ|ဴ|ဵ|ဨ|ၐ|ၑ|ၒ|ၓ|ဢ|၎|၎င်း", "ၔ|ၕ|ၖ|ၗ|ၘ|ၙ|တ္တ|မ္မ|က္က|၊|။", "၁|၂|၃|၄|၅|၆|၇|၈|၉|၀|<DEL>"]
    static let english = ["q|w|e|r|t|y|u|i|o|p", "a|s|d|f|g|h|j|k|l", "<SHIFT>|z|x|c|v|b|n|m|<DEL>", "<NUM>|<LANG>|<SPACE>|.|<ENTER>"]
    static let marks = Set("ျြွှေါာိီဲုူံ့်း္".unicodeScalars)
    static func string<S: Sequence>(_ scalars: S) -> String where S.Element == Unicode.Scalar {
        var output = ""; output.unicodeScalars.append(contentsOf: scalars); return output
    }
    // A Myanmar combining mark can form a grapheme with a preceding "|".
    // Split key specifications by the delimiter scalar, not Character boundaries.
    static func keyLabels(_ row: String) -> [String] {
        row.unicodeScalars.split(separator: "|".unicodeScalars.first!).map { string($0) }
    }
    static func isBase(_ value: Unicode.Scalar) -> Bool { (0x1000...0x102A).contains(value.value) || value.value == 0x103F || value.value == 0x104E }
    static func isConsonant(_ text: String) -> Bool {
        text.unicodeScalars.count == 1 && text.unicodeScalars.first.map { (0x1000...0x1021).contains($0.value) } == true
    }
    static func isMyanmar(_ value: Unicode.Scalar) -> Bool { (0x1000...0x103F).contains(value.value) || value.value == 0x104E }
    static func hasPrefix(_ value: String, _ prefix: String) -> Bool { value.utf8.starts(with: prefix.utf8) }
    static func hasSuffix(_ value: String, _ suffix: String) -> Bool { value.utf8.reversed().starts(with: suffix.utf8.reversed()) }
    static func tail(_ source: String, myanmar: Bool) -> String {
        let suffix = source.unicodeScalars.reversed().prefix { s in
            myanmar ? isMyanmar(s) : (65...90).contains(s.value) || (97...122).contains(s.value)
        }
        return string(suffix.reversed())
    }
    static func myanmarKey(_ key: String, before: String, pending: Bool, held: Bool) -> (insert: String, pending: Bool) {
        if held && isConsonant(key) {
            if pending { return (key + "္" + key + "ေ", false) }
            let last = before.unicodeScalars.last.map { String($0) } ?? ""
            return ((last == "္" ? key : isConsonant(last) ? "္" + key : key + "္" + key), false)
        }
        if key == "ေ" { return ("", true) }
        if pending && key.unicodeScalars.count == 1 && key.unicodeScalars.first.map(isBase) == true { return (key + "ေ", false) }
        if pending && key.unicodeScalars.first.map({ marks.contains($0) }) == true { return ("", true) }
        return (key, false)
    }
    static func caseLike(_ word: String, _ input: String) -> String {
        if input.count > 1 && input == input.uppercased() { return word.uppercased() }
        if input.first?.isUppercase == true { return word.prefix(1).uppercased() + String(word.dropFirst()) }
        return word == "i" ? "I" : word
    }
    static func regexConvert(_ text: String, rules: [[String]]) -> String {
        rules.reduce(text) { value, pair in
            guard pair.count == 2, let re = try? NSRegularExpression(pattern: pair[0]) else { return value }
            return re.stringByReplacingMatches(in: value, range: NSRange(value.startIndex..., in: value), withTemplate: pair[1])
        }
    }
    static func normalizePhrase(_ text: String) -> String {
        text.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
            .replacingOccurrences(of: "[။၊.!?]+$", with: "", options: .regularExpression)
            .replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
    }
}

final class Lexicon {
    private let directory: URL
    let data: KeyboardData
    let aliases: [String: [String]]
    private var englishWords: [String]?
    private var myanmarWords: [(word: String, frequency: Int)]?
    private var englishRank: [String: Int] = [:]
    private var myanmarRank: [String: Int] = [:]
    private var emojiRows: [(String, String)]?
    init(directory: URL) throws {
        self.directory = directory
        data = try KeyboardData.read(directory)
        let raw = try Data(contentsOf: directory.appendingPathComponent("phrase-dictionary.json"))
        aliases = try JSONDecoder().decode([String: [String]].self, from: raw)
        for (i, word) in data.englishCommon.enumerated() where englishRank[word] == nil { englishRank[word] = i }
        for (i, word) in data.myanmarCommon.enumerated() where myanmarRank[word] == nil { myanmarRank[word] = i }
    }
    func releaseOtherLanguage(myanmar: Bool) {
        if myanmar { englishWords = nil } else { myanmarWords = nil }
    }
    private func wordsEN() -> [String] {
        if let englishWords { return englishWords }
        let raw = (try? String(contentsOf: directory.appendingPathComponent("english-lexicon.txt"), encoding: .utf8)) ?? ""
        var words = Set(raw.split(whereSeparator: \.isNewline).map { String($0).lowercased() })
        words.formUnion(data.englishCommon); words.formUnion(data.englishTypos.values)
        let sorted = words.sorted { $0.utf8.lexicographicallyPrecedes($1.utf8) }
        englishWords = sorted; return sorted
    }
    private func wordsMY() -> [(word: String, frequency: Int)] {
        if let myanmarWords { return myanmarWords }
        let raw = (try? String(contentsOf: directory.appendingPathComponent("myanmar-lexicon.tsv"), encoding: .utf8)) ?? ""
        var values: [String: Int] = [:]
        for row in raw.split(whereSeparator: \.isNewline) {
            let parts = row.split(separator: "\t")
            if parts.count == 2, let frequency = Int(parts[1]) { values[String(parts[0])] = frequency }
        }
        for word in data.myanmarCommon + Array(data.myanmarTypos.values) where values[word] == nil { values[word] = 0 }
        let sorted = values.map { (word: $0.key, frequency: $0.value) }.sorted { $0.word.utf8.lexicographicallyPrecedes($1.word.utf8) }
        myanmarWords = sorted; return sorted
    }
    private func lowerBound<T>(_ words: [T], _ text: String, value: (T) -> String) -> Int {
        var lo = 0, hi = words.count
        while lo < hi {
            let mid = (lo + hi) / 2
            if value(words[mid]).utf8.lexicographicallyPrecedes(text.utf8) { lo = mid + 1 } else { hi = mid }
        }
        return lo
    }
    private func known(_ word: String, words: [String]) -> Bool {
        let i = lowerBound(words, word, value: { $0 })
        return i < words.count && words[i] == word
    }
    func shortcut(_ input: String) -> String? {
        ["hi":"hello", "ne":"နေကောင်းလား", "metta":"မေတ္တာ", "cetana":"စေတနာ", "setana":"စေတနာ", "seitana":"စေတနာ", "saytana":"စေတနာ"][input.lowercased()]
    }
    func autocorrectEnglish(_ input: String, expand: Bool = true) -> String? {
        let t = input.lowercased()
        if expand, let result = shortcut(input) { return result }
        guard input.count >= 3, input.count <= 32, input != input.uppercased(),
              input == t || input.dropFirst() == t.dropFirst(),
              let correction = data.englishTypos[t],
              correction.contains("'") || !known(t, words: wordsEN()) else { return nil }
        return KeyboardCore.caseLike(correction, input)
    }
    func autocorrectMyanmar(_ text: String) -> String? {
        let tail = KeyboardCore.tail(text, myanmar: true)
        guard tail.unicodeScalars.count <= 32,
              !["တောင်းပန်ပါဒယ်","မင်္ဂလာပ","ကျွန်တော","ကောင်တယ်"].contains(tail) else { return nil }
        return data.myanmarTypos[tail]
    }
    private func englishPriority(_ s: String) -> Int { englishRank[s] ?? 100_000 + s.count * 10 }
    private func myRank(_ item: (word: String, frequency: Int)) -> (Int, Int, Int, String) {
        (myanmarRank[item.word] ?? Int.max, -item.frequency, item.word.unicodeScalars.count, item.word)
    }
    func englishSuggestions(_ before: String, allowCorrection: Bool = true, allowEmoji: Bool = true) -> [Suggestion] {
        let raw = KeyboardCore.tail(before, myanmar: false)
        if raw.isEmpty {
            let last = before.trimmingCharacters(in: .whitespacesAndNewlines).split(whereSeparator: \.isWhitespace).last?.lowercased() ?? ""
            let next = ["thank":["you","for","again"],"good":["morning","night","luck"],"how":["are","much","many"],"are":["you","we","they"],"hello":["there","friend","everyone"],"see":["you","you soon","you later"]]
            return (next[last] ?? ["hello","thank you","good morning"]).map { Suggestion($0, insert: $0 + " ") }
        }
        guard raw.count <= 32 else { return [] }
        let t = raw.lowercased(), words = wordsEN()
        var result: [Suggestion] = []; var seen = Set<String>()
        func add(_ word: String) {
            let value = KeyboardCore.caseLike(word, raw)
            if value != raw && seen.insert(value).inserted { result.append(Suggestion(value, expected: raw, insert: value + " ", replace: true)) }
        }
        if allowCorrection, let correction = autocorrectEnglish(raw, expand: false) { add(correction) }
        let start = lowerBound(words, t, value: { $0 })
        var index = start, matches: [String] = []
        while index < words.count && KeyboardCore.hasPrefix(words[index], t) {
            if words[index] != t { matches.append(words[index]) }; index += 1
        }
        let ranked = matches.sorted { (englishPriority($0), $0) < (englishPriority($1), $1) }
        for w in ranked.prefix(3) { add(w) }
        if let aliases = aliases[t] {
            for word in aliases where word.unicodeScalars.contains(where: KeyboardCore.isMyanmar) {
                if seen.insert(word).inserted { result.append(Suggestion(word, expected: raw, insert: word + " ", replace: true)) }
            }
        }
        if result.count < 3 && !known(t, words: words) && t.count >= 3 && t.count <= 24 {
            let chars = Array(t), alphabet = Array("abcdefghijklmnopqrstuvwxyz")
            var edits = Set<String>()
            func keep(_ word: String) { if word != t && known(word, words: words) { edits.insert(word) } }
            for i in chars.indices {
                var v = chars; v.remove(at: i); keep(String(v))
                if i + 1 < chars.count { var v = chars; v.swapAt(i, i + 1); keep(String(v)) }
                for char in alphabet where char != chars[i] { var v = chars; v[i] = char; keep(String(v)) }
            }
            for i in 0...chars.count { for char in alphabet { var v = chars; v.insert(char, at: i); keep(String(v)) } }
            for word in edits.sorted(by: { (englishPriority($0), $0) < (englishPriority($1), $1) }).prefix(3) { add(word) }
        }
        if allowEmoji, let emoji = ["hel":"👋","hell":"👋","hello":"👋","hi":"👋","hey":"👋","love":"❤️","happy":"😊","thank":"🙏","thanks":"🙏","sad":"😢","football":"⚽","coffee":"☕"][t] {
            result = Array(result.prefix(2)) + [Suggestion(emoji, expected: raw, insert: " " + emoji)]
        }
        return Array(result.prefix(3))
    }
    func myanmarSuggestions(_ before: String, allowEmoji: Bool = true) -> [Suggestion] {
        let raw = KeyboardCore.tail(before, myanmar: true)
        let words = wordsMY()
        var result: [Suggestion] = [], seen = Set<String>()
        func add(_ choice: Suggestion) { if seen.insert(choice.label).inserted { result.append(choice) } }
        if let key = data.myanmarTypos.keys.filter({ KeyboardCore.hasSuffix(raw, $0) }).max(by: {$0.unicodeScalars.count < $1.unicodeScalars.count}), let correction = data.myanmarTypos[key] {
            add(Suggestion(correction, expected: key, replace: true))
        }
        let scalars = Array(raw.unicodeScalars)
        if !scalars.isEmpty {
            for i in max(0, scalars.count - 20)..<scalars.count {
                guard KeyboardCore.isBase(scalars[i]), i == 0 || scalars[i - 1].value != 0x1039 else { continue }
                let part = KeyboardCore.string(scalars[i...])
                var j = lowerBound(words, part, value: { $0.word })
                var matches: [(word: String, frequency: Int)] = []
                while j < words.count && KeyboardCore.hasPrefix(words[j].word, part) {
                    if words[j].word != part && data.myanmarTypos[words[j].word] == nil { matches.append(words[j]) }; j += 1
                }
                for match in matches.sorted(by: { myRank($0) < myRank($1) }).prefix(3) {
                    let append = KeyboardCore.string(match.word.unicodeScalars.dropFirst(part.unicodeScalars.count))
                    add(Suggestion(match.word, expected: part, insert: append))
                }
                if !matches.isEmpty || result.count >= 3 { break }
            }
        }
        if let key = data.myanmarContext.keys.filter({ KeyboardCore.hasSuffix(before.trimmingCharacters(in: .whitespacesAndNewlines), $0) }).max(by: {$0.unicodeScalars.count < $1.unicodeScalars.count}) {
            for value in data.myanmarContext[key] ?? [] { add(Suggestion(value)) }
        }
        if result.isEmpty && raw.isEmpty { for value in data.myanmarCommon.prefix(3) { add(Suggestion(value)) } }
        if allowEmoji {
            let groups = [("မင်္ဂလာ","👋"),("မင်္ဂလာပါ","👋"),("ချစ်","❤️"),("မေတ္တာ","❤️"),("ကျေးဇူး","🙏"),("ကျေးဇူးတင်ပါတယ်","🙏"),("ပျော်","😊"),("ဘောလုံး","⚽")]
            if let emoji = groups.first(where: { KeyboardCore.hasSuffix(raw, $0.0) })?.1 { result = Array(result.prefix(2)) + [Suggestion(emoji)] }
        }
        return Array(result.prefix(3))
    }
    func emojis() -> [(String, String)] {
        if let emojiRows { return emojiRows }
        let raw = (try? String(contentsOf: directory.appendingPathComponent("emoji-catalog.tsv"), encoding: .utf8)) ?? ""
        let items = raw.split(whereSeparator: \.isNewline).compactMap { row -> (String,String)? in
            let parts = row.split(separator: "\t", maxSplits: 1); return parts.count == 2 ? (String(parts[0]), String(parts[1])) : nil
        }
        emojiRows = items; return items
    }
    func translate(_ text: String) -> String? {
        let q = KeyboardCore.normalizePhrase(text)
        for pair in data.phrases where pair.count == 2 {
            if KeyboardCore.normalizePhrase(pair[0]) == q { return pair[1] }
            if KeyboardCore.normalizePhrase(pair[1]) == q { return pair[0] }
        }
        return nil
    }
}

struct Calculator {
    private let chars: [Character]
    private var i = 0
    enum Invalid: Error { case expression }
    init(_ input: String) {
        let symbols = ["×":"*", "÷":"/", "−":"-"]
        let normalized = input.map { symbols[String($0)] ?? String($0) }.joined()
        chars = Array(normalized.filter { !$0.isWhitespace })
    }
    mutating func run() throws -> String {
        guard !chars.isEmpty, chars.count <= 64 else { throw Invalid.expression }
        let result = try expression()
        guard i == chars.count, result.isFinite else { throw Invalid.expression }
        return String(format: "%.12g", result)
    }
    private mutating func eat(_ key: Character) -> Bool { if i < chars.count && chars[i] == key { i += 1; return true }; return false }
    private mutating func expression() throws -> Double {
        var value = try term()
        while true { if eat("+") { value += try term() } else if eat("-") { value -= try term() } else { return value } }
    }
    private mutating func term() throws -> Double {
        var value = try factor()
        while true { if eat("*") { value *= try factor() } else if eat("/") { let rhs = try factor(); if rhs == 0 { throw Invalid.expression }; value /= rhs } else { return value } }
    }
    private mutating func factor() throws -> Double {
        if eat("+") { return try factor() }; if eat("-") { return -(try factor()) }
        var value: Double
        if eat("(") { value = try expression(); guard eat(")") else { throw Invalid.expression } }
        else {
            let start = i; while i < chars.count && ("0123456789.".contains(chars[i])) { i += 1 }
            guard start < i, let parsed = Double(String(chars[start..<i])) else { throw Invalid.expression }; value = parsed
        }
        while eat("%") { value /= 100 }; return value
    }
}

// Visual-weight calibration compensates for the smaller native Myanmar glyphs on iPad.
enum KeyboardSizing {
    static func rowDefault(isPad: Bool) -> Double { isPad ? 56 : 54 }
    static func myanmarDefault(isPad: Bool) -> Double { isPad ? 34 : 25 }
    static func englishDefault(isPad: Bool) -> Double { isPad ? 26 : 22 }
    static func rowHeight(isPad: Bool, landscape: Bool, chosen: Double) -> Double {
        let bounded = min(isPad ? 66 : 62, max(46, chosen))
        return landscape && !isPad ? min(46, bounded) : bounded
    }
}

// External translation is an explicit user handoff. No typed text belongs in the URL.
enum TranslationHandoff {
    static let languages: [(code: String, name: String)] = [
        ("my", "မြန်မာ · Myanmar"), ("en", "English"), ("ms", "Malay"),
        ("th", "Thai"), ("zh-CN", "Chinese (Simplified)"), ("zh-TW", "Chinese (Traditional)"),
        ("id", "Indonesian"), ("vi", "Vietnamese"), ("ja", "Japanese"), ("ko", "Korean"),
        ("hi", "Hindi"), ("ta", "Tamil"), ("fr", "French"), ("de", "German"),
        ("es", "Spanish"), ("ar", "Arabic")
    ]
    static func url(target: String) -> URL? {
        guard languages.contains(where: { $0.code == target }) else { return nil }
        var components = URLComponents()
        components.scheme = "https"; components.host = "translate.google.com"; components.path = "/"
        components.queryItems = [URLQueryItem(name: "sl", value: "auto"), URLQueryItem(name: "tl", value: target), URLQueryItem(name: "op", value: "translate")]
        return components.url
    }
}
