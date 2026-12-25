import SwiftUI
import UIKit
import ComposeApp

/// Hosts the shared Compose Multiplatform UI.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.keyboard)
            .background(Color(red: 0x12 / 255, green: 0x10 / 255, blue: 0x16 / 255).ignoresSafeArea())
    }
}
