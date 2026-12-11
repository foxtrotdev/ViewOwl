import Foundation
import Vision

let deselection = CommandLine.arguments.dropFirst(2).elementsEqual(["--deselection"])
guard CommandLine.arguments.count == 2 || deselection else {
    print("Usage: swift docs/check-measure-render.swift <captures directory> [--deselection]")
    exit(2)
}

let directory = URL(fileURLWithPath: CommandLine.arguments[1], isDirectory: true)
let cases: [(String, [String], [String])] = deselection ? [
    ("phone-result.png", ["Vertical", "53.3 dp"], []),
    ("phone-removed-first.png", ["Tap a second element"], ["53.3 dp", "Vertical"]),
    ("phone-replaced.png", ["Vertical", "33.9 dp"], ["53.3 dp"]),
    ("phone-removed-second.png", ["Tap a second element"], ["33.9 dp", "Vertical"]),
    ("phone-no-selection.png", ["Tap the first element"], ["Vertical"]),
    ("tablet-result.png", ["Vertical", "53.0 dp"], []),
    ("tablet-removed-second.png", ["Tap a second element"], ["53.0 dp", "Vertical"]),
] : [
    ("phone-result.png", ["Horizontal", "0.0 dp", "Vertical", "53.3 dp"], []),
    ("phone-zoom.png", ["Fit screen", "53.3 dp"], []),
    ("phone-reset.png", ["Tap the first element"], ["53.3 dp"]),
    ("phone-inspection-restored.png", ["TextView", "Internet"], ["Reset"]),
    ("tablet-result.png", ["Horizontal", "0.0 dp", "Vertical", "53.0 dp", "Choose Done in the preview"],
        ["Tap an element on the screen to inspect it"]),
]

var failed = false
for (file, required, forbidden) in cases {
    let request = VNRecognizeTextRequest()
    request.recognitionLevel = .accurate
    try VNImageRequestHandler(url: directory.appendingPathComponent(file)).perform([request])
    let text = (request.results ?? []).compactMap { $0.topCandidates(1).first?.string }.joined(separator: " ")
    let missing = required.filter { !text.localizedCaseInsensitiveContains($0) }
    let unexpected = forbidden.filter { text.localizedCaseInsensitiveContains($0) }
    if missing.isEmpty && unexpected.isEmpty {
        print("PASS \(file)")
    } else {
        print("FAIL \(file): missing \(missing), unexpected \(unexpected)")
        failed = true
    }
}
exit(failed ? 1 : 0)
