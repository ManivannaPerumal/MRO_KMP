import SwiftUI
import SharedLogic

class ObservableAuthViewModel: ObservableObject {
    let viewModel: AuthViewModel
    @Published var state: AuthUiState
    private var stateCancel: (() -> Void)?
    private var effectCancel: (() -> Void)?

    init(viewModel: AuthViewModel = KoinHelper().getAuthViewModel()) {
        self.viewModel = viewModel
        self.state = viewModel.uiState.value
        self.stateCancel = viewModel.observeUiState { [weak self] newState in
            DispatchQueue.main.async {
                self?.state = newState
            }
        }
    }

    func onIntent(_ intent: AuthUiIntent) {
        viewModel.onIntent(intent: intent)
    }

    func observeEffects(onEffect: @escaping (AuthUiEffect) -> Void) {
        self.effectCancel = viewModel.observeUiEffect { effect in
            DispatchQueue.main.async {
                onEffect(effect)
            }
        }
    }

    deinit {
        stateCancel?()
        effectCancel?()
    }
}
