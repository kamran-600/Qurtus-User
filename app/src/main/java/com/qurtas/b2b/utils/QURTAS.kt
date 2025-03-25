package com.qurtas.b2b.utils

object QurtasConstants {
    const val API = "api"
    const val IS_LANGUAGE_SELECTED = "isLanguageSelected"
    const val FLAG = "flag"
    const val CHANGE_LANGUAGE = "changeLanguage"
    const val LOGOUT = "logout"
    const val WALLET = "wallet"
    const val ID = "id"
    const val COUNTRY_CODE = "countryCode"
    const val MOBILE_NUMBER = "mobileNumber"
    const val ACCESS_TOKEN = "access_token"
    const val KEY = "key"

    // API END POINTS
    const val LOGIN = "$API/login"
    const val VERIFY_OTP = "$API/otpVerify"
    const val RESEND_OTP = "$API/resendotp"
    const val REGISTER = "$API/register"
    const val UPLOAD_IMAGES_TO_DB = "$API/uploadimages"
    const val SOCIAL_SIGNUP = "$API/socialSignup"
    const val LOGOUT_USER = "$API/user/logout"


    //m2

    const val allCategory = "$API/user/allCategory"
    const val allsubCategory = "$API/user/allsubCategory"
    const val addMoneywallet = "$API/user/addMoneywallet"
    const val addMoneyCompletePayment = "$API/user/addMoneycompletePayment"
    const val walletTransaction = "$API/user/WalletTransaction"
    const val generatePdf = "$API/user/generatepdf"

    //m3
    const val banner = "$API/user/banner"
    const val addOrRemove_wishlist = "$API/user/AddOrRemove_wishlist"
    const val subCategoriProductAndSearch = "$API/user/product/search"
    const val showWishList = "$API/user/showwishlist"
    const val searchProduct = "$API/user/product/list/search"
    const val productHistoryDisplay = "$API/user/product-history/display"
    const val productHistorySingleClear = "$API/user/product-history/singleClear"
    const val productHistoryClearAll = "$API/user/product-history/clearAll"
    const val recomendedProducts = "api/user/recommended-product"
    const val allProduct = "api/user/product/display"

    // M4
    const val productDetails = "api/user/product-details"
    const val brandList = "api/user/product/brand-list"

    //M5
    const val addToCart = "api/user/Add_to_cart"
    const val cartDetailsShow = "api/user/Cart_details_show"
    const val applyPromoCode = "api/user/Apply_promo_code"
    const val cartIncrementDecrement = "api/user/cart_increment_decrement"
    const val loyaltyPoint = "api/user/loyalty_point"
    const val getAllAddress = "api/user/get_All_Address"
    const val addNewAddress = "api/user/add_address"
    const val showEditAddress = "api/user/show_edit_address"
    const val deleteAddress = "api/user/delete_address"
    const val userUpdateAddress = "api/user/user_update_address"
    const val allPromoCodeShow = "api/user/All_promo_code_show"
    const val placeOrder = "api/user/place_order"
    const val completePayment = "api/user/complete_payment"
    const val orderCompleteStatus = "api/user/order_complete_status"
    const val creditPoint = "api/user/credit_point"

    //M6
    const val PayCreditAmount="api/user/Pay-credit-Amount"
    const val myOrders="api/user/my-orders"
    const val cancelOrder="api/user/Cancel-Order"
    const val singleOrderdetails="api/user/single-orderdetails"
    const val returnOrder="api/user/return-order"
    const val returnOrderReasonlist="api/user/return-order-reasonlist"
    const val cancelOrderReasonlist="api/user/cancel-order-reasonlist"
    const val addProductReview="api/user/add-product-review"
    const val orderInvoiceLink="api/user/order-invoice"


}