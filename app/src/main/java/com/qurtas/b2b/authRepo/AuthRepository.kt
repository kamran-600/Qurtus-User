package com.qurtas.b2b.authRepo

import android.content.Context
import com.qurtas.b2b.adapter.AddToCartResponse
import com.qurtas.b2b.adapter.ProductHistorySingleClearResponse
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentRequest
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentResponse
import com.qurtas.b2b.dataclass.AddMoneyWalletRequest
import com.qurtas.b2b.dataclass.AddMoneyWalletResponse
import com.qurtas.b2b.dataclass.AddNewAddressRequest
import com.qurtas.b2b.dataclass.AddNewAddressResponse
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistResponse
import com.qurtas.b2b.dataclass.AddToCartRequest
import com.qurtas.b2b.dataclass.AllProduct
import com.qurtas.b2b.dataclass.ApplyPromoCodeRequest
import com.qurtas.b2b.dataclass.ApplyPromoCodeResponse
import com.qurtas.b2b.dataclass.BannerResponse
import com.qurtas.b2b.dataclass.CancelOrReturnOrderReasonListResponse
import com.qurtas.b2b.dataclass.CancelOrderRequest
import com.qurtas.b2b.dataclass.CancelOrderResponse
import com.qurtas.b2b.dataclass.CartDetailsShowResponse
import com.qurtas.b2b.dataclass.CartIncrementDecrementRequest
import com.qurtas.b2b.dataclass.CartIncrementDecrementResponse
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.dataclass.CompletePaymentRequest
import com.qurtas.b2b.dataclass.CompletePaymentResponse
import com.qurtas.b2b.dataclass.CreditPointResponse
import com.qurtas.b2b.dataclass.DeleteAddressResponse
import com.qurtas.b2b.dataclass.EditAddressResponse
import com.qurtas.b2b.dataclass.GeneratePdfResponse
import com.qurtas.b2b.dataclass.GetAllAddressResponse
import com.qurtas.b2b.dataclass.GetPromoCodeListResponse
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.LoginResponseDataClass
import com.qurtas.b2b.dataclass.LogoutResponseDataClass
import com.qurtas.b2b.dataclass.LoyaltyPointResponse
import com.qurtas.b2b.dataclass.MyOrderResponse
import com.qurtas.b2b.dataclass.OrderCompleteStatusResponse
import com.qurtas.b2b.dataclass.OrderInvoiceLinkResponse
import com.qurtas.b2b.dataclass.OrderProductRatingRequest
import com.qurtas.b2b.dataclass.OrderProductRatingResponse
import com.qurtas.b2b.dataclass.PayCreditAmountRequest
import com.qurtas.b2b.dataclass.PayCreditAmountResponse
import com.qurtas.b2b.dataclass.PlacedOrderRequest
import com.qurtas.b2b.dataclass.PlacedOrderResponse
import com.qurtas.b2b.dataclass.ProductBrandListResponse
import com.qurtas.b2b.dataclass.ProductBySubCategoryRequest
import com.qurtas.b2b.dataclass.ProductBySubCategoryResponse
import com.qurtas.b2b.dataclass.ProductDetailsRequest
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.dataclass.ProductHistoryClearAllResponse
import com.qurtas.b2b.dataclass.ProductHistoryDisplayResponse
import com.qurtas.b2b.dataclass.ProductHistorySingleClearRequest
import com.qurtas.b2b.dataclass.ProductSearchRequest
import com.qurtas.b2b.dataclass.ProductSearchResponse
import com.qurtas.b2b.dataclass.RecommendedResponse
import com.qurtas.b2b.dataclass.RegisterUserRequest
import com.qurtas.b2b.dataclass.RegisterUserResponseDataClass
import com.qurtas.b2b.dataclass.ResendOtpRequest
import com.qurtas.b2b.dataclass.ResendOtpResponseDataClass
import com.qurtas.b2b.dataclass.ReturnOrderRequest
import com.qurtas.b2b.dataclass.ReturnOrderResponse
import com.qurtas.b2b.dataclass.SingleOrderDetailsResponse
import com.qurtas.b2b.dataclass.SocialSignUpRequest
import com.qurtas.b2b.dataclass.SocialSignUpResponseDataClass
import com.qurtas.b2b.dataclass.SubCategoryRequest
import com.qurtas.b2b.dataclass.SubCategoryResponse
import com.qurtas.b2b.dataclass.UpdateAddressRequest
import com.qurtas.b2b.dataclass.UpdateAddressResponse
import com.qurtas.b2b.dataclass.UploadImageResponseDataClass
import com.qurtas.b2b.dataclass.VerifyOtpRequest
import com.qurtas.b2b.dataclass.VerifyOtpResponseDataClass
import com.qurtas.b2b.dataclass.WalletTransactionResponse
import com.qurtas.b2b.dataclass.WishListDisplayResponse
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ApiService
import com.qurtas.b2b.utils.NetworkConnectionInterceptor
import com.qurtas.b2b.utils.RetrofitInstance
import com.qurtas.b2b.utils.SafeApiCall
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.URLs
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MultipartBody
import javax.inject.Inject

class AuthRepository @Inject constructor(networkConnectionInterceptor: NetworkConnectionInterceptor) :
    SafeApiCall() {

    private val service = RetrofitInstance.getRetrofitInstance(
        networkConnectionInterceptor, URLs.BASE_URL
    ).create(ApiService::class.java)

    suspend fun login(loginRequest: LoginRequest): ApiResult<LoginResponseDataClass> {
        return safeApiCall({
            service.login( loginRequest)
        }, "")
    }

    suspend fun verifyOtp(
        verifyOtpRequest: VerifyOtpRequest
    ): ApiResult<VerifyOtpResponseDataClass> {
        return safeApiCall({
            service.verifyOtp(
                verifyOtpRequest
            )
        }, "")
    }

    suspend fun resendOtp(
        loginRequest: ResendOtpRequest
    ): ApiResult<ResendOtpResponseDataClass> {
        return safeApiCall({
            service.resendOtp(
                loginRequest
            )
        }, "")
    }

    suspend fun registerUser(registerUserRequest: RegisterUserRequest): ApiResult<RegisterUserResponseDataClass> {
        return safeApiCall({
            service.registerUser(
                registerUserRequest
            )
        }, "")
    }

    suspend fun uploadBusinessDocumentsToDB(
        fileParts: MultipartBody.Part
    ): ApiResult<UploadImageResponseDataClass> {
        return safeApiCall({
            service.uploadBusinessDocumentsToDB(fileParts)
        }, "")
    }

    suspend fun socialSignup(
        socialSignUpRequest: SocialSignUpRequest
    ): ApiResult<SocialSignUpResponseDataClass> {
        return safeApiCall({
            service.socialSignup(socialSignUpRequest)
        }, "")
    }

    suspend fun logoutUser(
        accessToken: String
    ): ApiResult<LogoutResponseDataClass> {
        return safeApiCall({
            service.logoutUser(accessToken)
        }, "")
    }


    //M2
    suspend fun getCategoryList(
        accessToken: String
    ): ApiResult<CategoryResponse> {
        return safeApiCall({
            service.allCategory(accessToken)
        }, "")
    }


    suspend fun getSubCategoryList(
        accessToken: String, request: SubCategoryRequest
    ): ApiResult<SubCategoryResponse> {
        return safeApiCall({
            service.allSubCategory(accessToken, request)
        }, "")
    }


    suspend fun addMoneyWallet(
        accessToken: String, request: AddMoneyWalletRequest
    ): ApiResult<AddMoneyWalletResponse> {
        return safeApiCall({
            service.addMoneywallet(accessToken, request)
        }, "")
    }


    suspend fun addMoneyCompletePayment(
        accessToken: String, request: AddMoneyCompletePaymentRequest
    ): ApiResult<AddMoneyCompletePaymentResponse> {
        return safeApiCall({
            service.addMoneyCompletePayment(accessToken, request)
        }, "")
    }


    suspend fun walletTransaction(accessToken: String): ApiResult<WalletTransactionResponse> {
        return safeApiCall({
            service.walletTransaction(accessToken)
        }, "")
    }

    suspend fun generatePdf(accessToken: String): ApiResult<GeneratePdfResponse> {
        return safeApiCall({
            service.generatePdf(accessToken)
        }, "")
    }


    suspend fun banner(accessToken: String): ApiResult<BannerResponse> {
        return safeApiCall({
            service.bannerApi(accessToken)
        }, "")
    }


    suspend fun addRemoveWishList(
        accessToken: String, request: AddOrRemoveWishlistRequest
    ): ApiResult<AddOrRemoveWishlistResponse> {
        return safeApiCall({
            service.addRemoveWishList(accessToken, request)
        }, "")
    }

    suspend fun SubCategoryProductAndSearch(
        accessToken: String, request: ProductBySubCategoryRequest
    ): ApiResult<ProductBySubCategoryResponse> {
        return safeApiCall({
            service.SubCategoryProductAndSearch(accessToken, request)
        }, "")
    }


    suspend fun showWishList(
        accessToken: String
    ): ApiResult<WishListDisplayResponse> {
        return safeApiCall({
            service.showWishList(accessToken)
        }, "")
    }

    suspend fun searchProduct(
        accessToken: String, request: ProductSearchRequest
    ): ApiResult<ProductSearchResponse> {
        return safeApiCall({
            service.searchProduct(accessToken, request)
        }, "")
    }


    suspend fun productHistoryDisplay(
        accessToken: String,
    ): ApiResult<ProductHistoryDisplayResponse> {
        return safeApiCall({
            service.productHistoryDisplay(accessToken)
        }, "")
    }

    suspend fun hitRecentSearch(
        accessToken: String,
    ): ApiResult<ProductSearchResponse> {
        return safeApiCall({
            service.hitRecentSearchData(accessToken)
        }, "")
    }


    suspend fun productHistorySingleClear(
        accessToken: String, request: ProductHistorySingleClearRequest,
    ): ApiResult<ProductHistorySingleClearResponse> {
        return safeApiCall({
            service.productHistorySingleClear(accessToken, request)
        }, "")
    }


    suspend fun productHistoryClearAll(
        accessToken: String,
    ): ApiResult<ProductHistoryClearAllResponse> {
        return safeApiCall({
            service.productHistoryClearAll(accessToken)
        }, "")
    }

    suspend fun hitRecommendProduct(
        accessToken: String
    ): ApiResult<RecommendedResponse> {
        return safeApiCall({
            service.hitRecommendedProduct(accessToken)
        }, "")
    }

    suspend fun hitAllProduct(
        accessToken: String, reqAllProduct: AllProduct? = null
    ): ApiResult<RecommendedResponse> {
        return safeApiCall({
            service.hitAllProduct(accessToken, reqAllProduct)
        }, "")
    }


    suspend fun productDetails(
        accessToken: String, request: ProductDetailsRequest
    ): ApiResult<ProductDetailsResponse> {
        return safeApiCall({
            service.productDetails(accessToken, request)
        }, "")
    }


    suspend fun brandList(
        accessToken: String,
    ): ApiResult<ProductBrandListResponse> {
        return safeApiCall({
            service.brandList(accessToken)
        }, "")
    }


    //M5
    suspend fun addToCart(
        accessToken: String, request: AddToCartRequest
    ): ApiResult<AddToCartResponse> {
        return safeApiCall({
            service.addToCart(accessToken, request)
        }, "")
    }


    suspend fun cartDetailsShow(
        accessToken: String
    ): ApiResult<CartDetailsShowResponse> {
        return safeApiCall({
            service.cartDetailsShow(accessToken)
        }, "")
    }


    suspend fun cartIncrementDecrement(
        accessToken: String, request: CartIncrementDecrementRequest
    ): ApiResult<CartIncrementDecrementResponse> {
        return safeApiCall({
            service.cartIncrementDecrement(accessToken, request)
        }, "")
    }


    suspend fun getAllAddress(
        accessToken: String
    ): ApiResult<GetAllAddressResponse> {
        return safeApiCall({
            service.getAllAddress(accessToken)
        }, "")
    }


    suspend fun addNewAddress(
        accessToken: String, request: AddNewAddressRequest
    ): ApiResult<AddNewAddressResponse> {
        return safeApiCall({
            service.addNewAddress(accessToken, request)
        }, "")
    }


    suspend fun applyPromoCode(
        accessToken: String, request: ApplyPromoCodeRequest
    ): ApiResult<ApplyPromoCodeResponse> {
        return safeApiCall({
            service.applyPromoCode(token = accessToken, request = request)
        }, "")
    }


    suspend fun showEditAddress(
        accessToken: String, id: Int
    ): ApiResult<EditAddressResponse> {
        return safeApiCall({
            service.showEditAddress(accessToken, id)
        }, "")
    }


    suspend fun userUpdateAddress(
        accessToken: String, request: UpdateAddressRequest
    ): ApiResult<UpdateAddressResponse> {
        return safeApiCall({
            service.userUpdateAddress(accessToken, request)
        }, "")
    }


    suspend fun allPromoCodeShow(
        accessToken: String
    ): ApiResult<GetPromoCodeListResponse> {
        return safeApiCall({
            service.allPromoCodeShow(accessToken)
        }, "")
    }

    suspend fun placeOrder(
        accessToken: String, request: PlacedOrderRequest
    ): ApiResult<PlacedOrderResponse> {
        return safeApiCall({
            service.placeOrder(accessToken, request)
        }, "")
    }


    suspend fun completePayment(
        accessToken: String, request: CompletePaymentRequest
    ): ApiResult<CompletePaymentResponse> {
        return safeApiCall({
            service.completePayment(accessToken, request)
        }, "")
    }


    suspend fun loyaltyPoint(
        accessToken: String
    ): ApiResult<LoyaltyPointResponse> {
        return safeApiCall({
            service.loyaltyPoint(accessToken)
        }, "")
    }


    suspend fun deleteAddress(
        accessToken: String, id: Int
    ): ApiResult<DeleteAddressResponse> {
        return safeApiCall({
            service.deleteAddress(accessToken, id)
        }, "")
    }


    suspend fun orderCompleteStatus(
        accessToken: String, orderId: String
    ): ApiResult<OrderCompleteStatusResponse> {
        return safeApiCall({
            service.orderCompleteStatus(accessToken, orderId = orderId)
        }, "")
    }


    suspend fun creditPoint(
        accessToken: String
    ): ApiResult<CreditPointResponse> {
        return safeApiCall({
            service.creditPoint(accessToken)
        }, "")
    }


    //m6

    suspend fun PayCreditAmount(
        accessToken: String, request: PayCreditAmountRequest
    ): ApiResult<PayCreditAmountResponse> {
        return safeApiCall({
            service.PayCreditAmount(accessToken, request)
        }, "")
    }


    suspend fun myOrders(
        accessToken: String
    ): ApiResult<MyOrderResponse> {
        return safeApiCall({
            service.myOrders(accessToken)
        }, "")
    }


    suspend fun cancelOrder(
        accessToken: String, request: CancelOrderRequest
    ): ApiResult<CancelOrderResponse> {
        return safeApiCall({
            service.cancelOrder(accessToken, request)
        }, "")
    }


    suspend fun singleOrderdetails(
        accessToken: String, orderId: String
    ): ApiResult<SingleOrderDetailsResponse> {
        return safeApiCall({
            service.singleOrderdetails(accessToken, orderId)
        }, "")
    }


    suspend fun returnOrder(
        accessToken: String, request: ReturnOrderRequest
    ): ApiResult<ReturnOrderResponse> {
        return safeApiCall({
            service.returnOrder(accessToken, request = request)
        }, "")
    }


    suspend fun returnOrderReasonList(
        accessToken: String
    ): ApiResult<CancelOrReturnOrderReasonListResponse> {
        return safeApiCall({
            service.returnOrderReasonList(accessToken)
        }, "")
    }


    suspend fun cancelOrderReasonList(
        accessToken: String
    ): ApiResult<CancelOrReturnOrderReasonListResponse> {
        return safeApiCall({
            service.cancelOrderReasonList(accessToken)
        }, "")
    }


    suspend fun addProductRatingAndReview(
        accessToken: String, request: OrderProductRatingRequest
    ): ApiResult<OrderProductRatingResponse> {
        return safeApiCall({
            service.addProductRatingAndReview(accessToken, request)
        }, "")
    }


    suspend fun orderInvoiceLink(
        accessToken: String, orderId: String
    ): ApiResult<OrderInvoiceLinkResponse> {
        return safeApiCall({
            service.orderInvoiceLink(accessToken,orderId)
        }, "")
    }


}