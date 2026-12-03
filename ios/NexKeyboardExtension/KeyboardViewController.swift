import UIKit
import SwiftUI

final class KeyboardViewController: UIInputViewController {

    private var hostingController: UIHostingController<KeyboardView>?

    override func viewDidLoad() {
        super.viewDidLoad()
        NexConfigStore.shared.reloadFromDefaults()

        let keyboardView = KeyboardView(
            hasFullAccess: self.hasFullAccess,
            needsGlobeKey: self.needsInputModeSwitchKey,
            onInsertText: { [weak self] text in
                self?.textDocumentProxy.insertText(text)
            },
            onDeleteBackward: { [weak self] in
                self?.textDocumentProxy.deleteBackward()
            },
            onNextKeyboard: { [weak self] in
                self?.advanceToNextInputMode()
            },
            onOpenSettings: { [weak self] in
                self?.openContainerApp(path: "settings")
            },
            getContextBeforeCursor: { [weak self] in
                self?.textDocumentProxy.documentContextBeforeInput ?? ""
            },
            onDeleteCharacters: { [weak self] count in
                guard let proxy = self?.textDocumentProxy else { return }
                for _ in 0..<max(0, count) {
                    proxy.deleteBackward()
                }
            }
        )

        let host = UIHostingController(rootView: keyboardView)
        host.view.backgroundColor = .clear
        host.view.translatesAutoresizingMaskIntoConstraints = false

        addChild(host)
        view.addSubview(host.view)
        NSLayoutConstraint.activate([
            host.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            host.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            host.view.topAnchor.constraint(equalTo: view.topAnchor),
            host.view.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        host.didMove(toParent: self)
        self.hostingController = host
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        NexConfigStore.shared.reloadFromDefaults()
    }

    private func openContainerApp(path: String) {
        guard let url = URL(string: "nexkeyboard://\(path)") else { return }
        extensionContext?.open(url, completionHandler: nil)
        let selector = NSSelectorFromString("openURL:")
        var responder: UIResponder? = self
        while let current = responder {
            if current.responds(to: selector) {
                current.perform(selector, with: url as NSURL)
                return
            }
            responder = current.next
        }
    }
}
