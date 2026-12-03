import SwiftUI

@main
struct NexKeyboardApp: App {
    @State private var deepLinkSection: String? = nil

    var body: some Scene {
        WindowGroup {
            ContentView(requestedSection: $deepLinkSection)
                .onOpenURL { url in
                    if url.scheme == "nexkeyboard" {
                        deepLinkSection = url.host ?? "general"
                    }
                }
        }
    }
}
