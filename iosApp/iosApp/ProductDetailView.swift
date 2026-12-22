import SwiftUI
import SharedLogic

struct ProductDetailView: View {
    let productId: String
    var onBack: () -> Void

    @State private var detail: ProductDetail? = nil
    @State private var isLoading: Bool = true

    var body: some View {
        ScrollView {
            if isLoading {
                ProgressView()
                    .padding(.top, 50)
            } else if let product = detail {
                VStack(alignment: .leading, spacing: 16) {
                    AsyncImage(url: URL(string: product.images.first ?? "")) { image in
                        image.resizable().aspectRatio(contentMode: .fill)
                    } placeholder: {
                        Color.gray.opacity(0.3)
                    }
                    .frame(height: 240)
                    .clipShape(RoundedRectangle(cornerRadius: 12))

                    Text(product.name)
                        .font(.title2)
                        .fontWeight(.bold)

                    Text("\(product.currency) \(product.price)")
                        .font(.title3)
                        .foregroundColor(Color(red: 0.29, green: 0.718, blue: 0.714))
                        .fontWeight(.bold)

                    Divider()

                    Text("Seller Information")
                        .font(.headline)
                    Text(product.sellerName)
                        .font(.subheadline)

                    Divider()

                    Text("Description")
                        .font(.headline)
                    Text(product.description_)
                        .font(.body)
                        .foregroundColor(.secondary)

                    Spacer(minLength: 30)

                    Button(action: {
                        if let phoneURL = URL(string: "tel://\(product.sellerMobile)"), UIApplication.shared.canOpenURL(phoneURL) {
                            UIApplication.shared.open(phoneURL)
                        }
                    }) {
                        Text("Contact Seller")
                            .font(.headline)
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(Color(red: 0.29, green: 0.718, blue: 0.714))
                            .foregroundColor(.white)
                            .cornerRadius(10)
                    }
                }
                .padding()
            }
        }
        .navigationTitle("Product Details")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            loadProduct()
        }
    }

    private func loadProduct() {
        let repo = ProductRepositoryImpl(remoteDataSource: ProductRemoteDataSource(client: NetworkClientFactory().createHttpClient()))
        let useCase = GetProductInfoUseCase(repository: repo)
        Task {
            let authLocal = AuthLocalDataSource(settings: Settings())
            let result = try? await useCase.invoke(productId: productId, buyerPartyId: authLocal.partyId)
            DispatchQueue.main.async {
                isLoading = false
                if let data = (result as? NetworkResultSuccess<ProductDetail>)?.data {
                    self.detail = data
                }
            }
        }
    }
}
