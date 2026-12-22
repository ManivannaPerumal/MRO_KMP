import SwiftUI
import SharedLogic

struct HomeView: View {
    var onSelectProduct: (String) -> Void
    var onLogout: () -> Void

    @State private var categories: [Category] = []
    @State private var featuredProducts: [ProductSummary] = []
    @State private var isLoading: Bool = true
    @State private var searchQuery: String = ""

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                // Search Bar
                HStack {
                    Image(systemName: "magnifyingglass")
                        .foregroundColor(.gray)
                    TextField("Search products...", text: $searchQuery)
                }
                .padding()
                .background(Color(.systemGray6))
                .cornerRadius(12)

                // Categories Section
                Text("Top Categories")
                    .font(.headline)

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(categories, id: \.id) { category in
                            HStack {
                                AsyncImage(url: URL(string: category.imageUrl)) { image in
                                    image.resizable().aspectRatio(contentMode: .fill)
                                } placeholder: {
                                    Color.gray.opacity(0.3)
                                }
                                .frame(width: 28, height: 28)
                                .clipShape(Circle())

                                Text(category.name)
                                    .font(.subheadline)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(Color(.systemGray6))
                            .cornerRadius(20)
                        }
                    }
                }

                // Featured Products Grid
                Text("Featured Products")
                    .font(.headline)

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 16) {
                    ForEach(featuredProducts, id: \.id) { product in
                        VStack(alignment: .leading, spacing: 6) {
                            AsyncImage(url: URL(string: product.imageUrl)) { image in
                                image.resizable().aspectRatio(contentMode: .fill)
                            } placeholder: {
                                Color.gray.opacity(0.3)
                            }
                            .frame(height: 120)
                            .clipShape(RoundedRectangle(cornerRadius: 8))

                            Text(product.name)
                                .font(.subheadline)
                                .fontWeight(.bold)
                                .lineLimit(1)

                            Text("\(product.currency) \(product.price)")
                                .font(.caption)
                                .foregroundColor(Color(red: 0.29, green: 0.718, blue: 0.714))
                                .fontWeight(.bold)

                            Text(product.sellerName)
                                .font(.caption2)
                                .foregroundColor(.secondary)
                                .lineLimit(1)
                        }
                        .padding(8)
                        .background(Color(.systemBackground))
                        .cornerRadius(12)
                        .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)
                        .onTapGesture {
                            onSelectProduct(product.id)
                        }
                    }
                }
            }
            .padding()
        }
        .navigationTitle("MRO Marketplace")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button(action: {
                    let authLocal = AuthLocalDataSource(settings: Settings())
                    authLocal.clearSession()
                    onLogout()
                }) {
                    Image(systemName: "rectangle.portrait.and.arrow.right")
                        .foregroundColor(Color(red: 0.29, green: 0.718, blue: 0.714))
                }
            }
        }
        .onAppear {
            loadData()
        }
    }

    private func loadData() {
        let repo = HomeRepositoryImpl(remoteDataSource: HomeRemoteDataSource(client: NetworkClientFactory().createHttpClient()))
        let useCase = GetHomePageDataUseCase(repository: repo)
        Task {
            let authLocal = AuthLocalDataSource(settings: Settings())
            let result = try? await useCase.invoke(partyId: authLocal.partyId)
            DispatchQueue.main.async {
                isLoading = false
                if let data = (result as? NetworkResultSuccess<HomePageData>)?.data {
                    self.categories = data.categories
                    self.featuredProducts = data.featuredProducts
                }
            }
        }
    }
}
