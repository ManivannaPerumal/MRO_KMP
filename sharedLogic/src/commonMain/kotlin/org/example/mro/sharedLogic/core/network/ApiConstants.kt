package org.example.mro.sharedLogic.core.network

object ApiConstants {
    const val BASE_URL = "https://api.mroonhand.com"
    const val SOCKET_URL = "wss://api.mroonhand.com/chat-ws"

    // Auth endpoints
    const val SEND_OTP = "$BASE_URL/api/v1/send-otp"
    const val VERIFY_OTP = "$BASE_URL/api/v1/verify-otp"
    const val LOGIN = "$BASE_URL/api/v1/login"
    const val REGISTER = "$BASE_URL/api/v1/register"
    const val CHECK_USER_EXIST = "$BASE_URL/api/v1/check-user-exist"
    const val CHANGE_PASSWORD = "$BASE_URL/api/v1/change-password"
    const val GET_COUNTRY_CODE = "$BASE_URL/api/v1/get-country-code"

    // Home & Catalog endpoints
    const val PRODUCT_HOME = "$BASE_URL/api/v1/product/home"
    const val GET_CATEGORY_MASTER = "$BASE_URL/api/v1/product/get-category-master"
    const val PRODUCT_SEARCH = "$BASE_URL/api/v1/product/search"
    const val NEW_PRODUCT_LIST = "$BASE_URL/api/v1/product/new-product-list"
    const val PRODUCT_INFO = "$BASE_URL/api/v1/product/product-info"
    const val SIMILAR_PRODUCTS = "$BASE_URL/api/v1/product/similar-products"

    // Product Management endpoints
    const val ADD_PRODUCT = "$BASE_URL/api/v1/product/add-product"
    const val EDIT_PRODUCT = "$BASE_URL/api/v1/product/edit-product"
    const val DELETE_PRODUCT = "$BASE_URL/api/v1/product/delete-product"
    const val UPDATE_SOLDOUT = "$BASE_URL/api/v1/product/update-soldout"
    const val SELLER_PRODUCTS = "$BASE_URL/api/v1/seller/get-seller-products"
    const val UPLOAD_PRODUCT_IMAGE = "$BASE_URL/images/product"

    // Services endpoints
    const val GET_SERVICE_MASTER = "$BASE_URL/api/v1/service-provider/get-service-master"
    const val NEW_SERVICE_LIST = "$BASE_URL/api/v1/service-provider/new-service-list"
    const val MY_SERVICES = "$BASE_URL/api/v1/service-provider/my-services"
    const val SEARCH_SERVICES = "$BASE_URL/api/v1/service-provider/search"
    const val SERVICE_INFO = "$BASE_URL/api/v1/service-provider/service-info"
    const val ADD_SERVICE = "$BASE_URL/api/v1/service-provider/add-service"
    const val EDIT_SERVICE = "$BASE_URL/api/v1/service-provider/edit-service"
    const val DELETE_SERVICE = "$BASE_URL/api/v1/service-provider/delete-service"
    const val UPDATE_SERVICE_AVAILABLE = "$BASE_URL/api/v1/service-provider/update-service-available"
    const val UPLOAD_SERVICE_IMAGE = "$BASE_URL/images/service-provider"

    // Buyer endpoints
    const val BUYER_PREFERENCE = "$BASE_URL/api/v1/product/buyer-preference"
    const val ADD_RECENTLY_VIEWED = "$BASE_URL/api/v1/buyer/add-recently-viewed"
    const val ADD_FAVOURITE = "$BASE_URL/api/v1/buyer/add-favourite"
    const val GET_FAVOURITE_PRODUCTS = "$BASE_URL/api/v1/buyer/get-favourite-products"
    const val REVIEW_SELLER = "$BASE_URL/api/v1/buyer/review-seller"
    const val FOLLOW_SELLER = "$BASE_URL/api/v1/buyer/follow-seller"
    const val DELETE_REVIEW = "$BASE_URL/api/v1/buyer/delete-review"
    const val MY_REVIEWS = "$BASE_URL/api/v1/buyer/my-reviews"
    const val MY_FOLLOWING = "$BASE_URL/api/v1/buyer/my-following"

    // Profile & Seller Info
    const val GET_PROFILE = "$BASE_URL/api/v1/profile"
    const val UPDATE_PROFILE = "$BASE_URL/api/v1/update-profile"
    const val SELLER_REVIEWS = "$BASE_URL/api/v1/seller/my-reviews"
    const val SELLER_FOLLOWERS = "$BASE_URL/api/v1/seller/my-followers"
    const val INTERESTED_BUYERS = "$BASE_URL/api/v1/seller/interested-buyers"
    const val DELIVERY_MASTER = "$BASE_URL/api/v1/product/get-delivery-master"

    // Enquiry & Subscription
    const val CREATE_ENQUIRY = "$BASE_URL/api/v1/create-enquiry"
    const val SUBSCRIPTION_PLANS = "$BASE_URL/api/v1/subscription/seller/plans"
    const val CREATE_SUBSCRIPTION = "$BASE_URL/api/v1/subscription/seller/create"
    const val ACTIVE_SUBSCRIPTION = "$BASE_URL/api/v1/subscription/seller/active/"
    const val UNREAD_NOTIFICATIONS = "$BASE_URL/api/v1/unread-notification-list/"

    // Chat endpoints
    const val SEND_MESSAGE = "$BASE_URL/api/v1/chat/send-message"
    const val CHAT_LIST = "$BASE_URL/api/v1/chat/list"
    const val GET_CHAT_ID = "$BASE_URL/api/v1/chat/get-chat-id"

    // WebSockets STOMP routes
    const val STOMP_SEND_MSG = "/app/chat.send"
    const val STOMP_RECEIVE_MSG = "/user/queue/messages"
    const val STOMP_TYPING = "/user/queue/typing"
    const val STOMP_READ = "/user/queue/read"
}
