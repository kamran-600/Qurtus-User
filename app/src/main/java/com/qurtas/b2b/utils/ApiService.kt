package com.qurtas.b2b.utils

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
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @POST(QurtasConstants.LOGIN)
    suspend fun login(
        @Body loginRequest: LoginRequest
    ): Response<LoginResponseDataClass>

    @POST(QurtasConstants.VERIFY_OTP)
    suspend fun verifyOtp(
        @Body verifyOtpRequest: VerifyOtpRequest
    ): Response<VerifyOtpResponseDataClass>

    @POST(QurtasConstants.RESEND_OTP)
    suspend fun resendOtp(
        @Body loginRequest: ResendOtpRequest
    ): Response<ResendOtpResponseDataClass>

    @POST(QurtasConstants.REGISTER)
    suspend fun registerUser(
        @Body registerUserRequest: RegisterUserRequest
    ): Response<RegisterUserResponseDataClass>

    @Multipart
    @POST(QurtasConstants.UPLOAD_IMAGES_TO_DB)
    suspend fun uploadBusinessDocumentsToDB(
        @Part files: MultipartBody.Part
    ): Response<UploadImageResponseDataClass>

    @POST(QurtasConstants.SOCIAL_SIGNUP)
    suspend fun socialSignup(
        @Body socialSignUpRequest: SocialSignUpRequest
    ): Response<SocialSignUpResponseDataClass>

    @POST(QurtasConstants.LOGIN)
    suspend fun logoutUser(
        @Header("Authorization") token: String
    ): Response<LogoutResponseDataClass>


    //m2
    @POST(QurtasConstants.allCategory)
    suspend fun allCategory(
        @Header("Authorization") token: String
    ): Response<CategoryResponse>

    @POST(QurtasConstants.allsubCategory)
    suspend fun allSubCategory(
        @Header("Authorization") token: String, @Body subCategoryRequest: SubCategoryRequest
    ): Response<SubCategoryResponse>


    @POST(QurtasConstants.addMoneywallet)
    suspend fun addMoneywallet(
        @Header("Authorization") token: String, @Body addMoneyWalletRequest: AddMoneyWalletRequest
    ): Response<AddMoneyWalletResponse>


    @POST(QurtasConstants.addMoneyCompletePayment)
    suspend fun addMoneyCompletePayment(
        @Header("Authorization") token: String,
        @Body addMoneyCompletePaymentRequest: AddMoneyCompletePaymentRequest
    ): Response<AddMoneyCompletePaymentResponse>


    @POST(QurtasConstants.walletTransaction)
    suspend fun walletTransaction(
        @Header("Authorization") token: String,
    ): Response<WalletTransactionResponse>


    @POST(QurtasConstants.generatePdf)
    suspend fun generatePdf(
        @Header("Authorization") token: String,
    ): Response<GeneratePdfResponse>


    //m3
    @POST(QurtasConstants.banner)
    suspend fun bannerApi(
        @Header("Authorization") token: String,
    ): Response<BannerResponse>


    @POST(QurtasConstants.addOrRemove_wishlist)
    suspend fun addRemoveWishList(
        @Header("Authorization") token: String, @Body request: AddOrRemoveWishlistRequest
    ): Response<AddOrRemoveWishlistResponse>


    @POST(QurtasConstants.subCategoriProductAndSearch)
    suspend fun SubCategoryProductAndSearch(
        @Header("Authorization") token: String, @Body request: ProductBySubCategoryRequest
    ): Response<ProductBySubCategoryResponse>


    @GET(QurtasConstants.showWishList)
    suspend fun showWishList(
        @Header("Authorization") token: String,
    ): Response<WishListDisplayResponse>


    @POST(QurtasConstants.searchProduct)
    suspend fun searchProduct(
        @Header("Authorization") token: String, @Body request: ProductSearchRequest
    ): Response<ProductSearchResponse>


    @GET(QurtasConstants.productHistoryDisplay)
    suspend fun productHistoryDisplay(
        @Header("Authorization") token: String,
    ): Response<ProductHistoryDisplayResponse>

    @GET("https://www.qurtas.app/api/user/recent-searches")
    suspend fun hitRecentSearchData(
        @Header("Authorization") token: String,
    ): Response<ProductSearchResponse>


    @POST(QurtasConstants.productHistorySingleClear)
    suspend fun productHistorySingleClear(
        @Header("Authorization") token: String, @Body request: ProductHistorySingleClearRequest
    ): Response<ProductHistorySingleClearResponse>


    @POST(QurtasConstants.productHistoryClearAll)
    suspend fun productHistoryClearAll(
        @Header("Authorization") token: String,
    ): Response<ProductHistoryClearAllResponse>

    @GET(QurtasConstants.recomendedProducts)
    suspend fun hitRecommendedProduct(
        @Header("Authorization") token: String,
    ): Response<RecommendedResponse>

    @POST(QurtasConstants.allProduct)
    suspend fun hitAllProduct(
        @Header("Authorization") token: String, @Body request: AllProduct? = null
    ): Response<RecommendedResponse>


    //M4
    @POST(QurtasConstants.productDetails)
    suspend fun productDetails(
        @Header("Authorization") token: String,
        @Body request: ProductDetailsRequest
    ): Response<ProductDetailsResponse>


    @GET(QurtasConstants.brandList)
    suspend fun brandList(
        @Header("Authorization") token: String,
    ): Response<ProductBrandListResponse>


    //M5
    @POST(QurtasConstants.addToCart)
    suspend fun addToCart(
        @Header("Authorization") token: String,
        @Body request: AddToCartRequest
    ): Response<AddToCartResponse>


    @GET(QurtasConstants.cartDetailsShow)
    suspend fun cartDetailsShow(
        @Header("Authorization") token: String
    ): Response<CartDetailsShowResponse>


    @POST(QurtasConstants.cartIncrementDecrement)
    suspend fun cartIncrementDecrement(
        @Header("Authorization") token: String,
        @Body request: CartIncrementDecrementRequest
    ): Response<CartIncrementDecrementResponse>


    @POST(QurtasConstants.applyPromoCode)
    suspend fun applyPromoCode(
        @Header("Authorization") token: String,
        @Body request: ApplyPromoCodeRequest
    ): Response<ApplyPromoCodeResponse>


    @GET(QurtasConstants.getAllAddress)
    suspend fun getAllAddress(
        @Header("Authorization") token: String,
    ): Response<GetAllAddressResponse>


    @POST(QurtasConstants.addNewAddress)
    suspend fun addNewAddress(
        @Header("Authorization") token: String,
        @Body request: AddNewAddressRequest
    ): Response<AddNewAddressResponse>


    @GET(QurtasConstants.showEditAddress + "/{id}")
    suspend fun showEditAddress(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
    ): Response<EditAddressResponse>


    @POST(QurtasConstants.deleteAddress + "/{id}")
    suspend fun deleteAddress(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
    ): Response<DeleteAddressResponse>


    //get all data after payment successful
    @GET(QurtasConstants.orderCompleteStatus + "/{orderId}")
    suspend fun orderCompleteStatus(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: String,
    ): Response<OrderCompleteStatusResponse>

    @POST(QurtasConstants.userUpdateAddress)
    suspend fun userUpdateAddress(
        @Header("Authorization") token: String,
        @Body request: UpdateAddressRequest
    ): Response<UpdateAddressResponse>


    @GET(QurtasConstants.allPromoCodeShow)
    suspend fun allPromoCodeShow(
        @Header("Authorization") token: String,
    ): Response<GetPromoCodeListResponse>


    @POST(QurtasConstants.placeOrder)
    suspend fun placeOrder(
        @Header("Authorization") token: String,
        @Body request: PlacedOrderRequest
    ): Response<PlacedOrderResponse>


    @POST(QurtasConstants.completePayment)
    suspend fun completePayment(
        @Header("Authorization") token: String,
        @Body request: CompletePaymentRequest
    ): Response<CompletePaymentResponse>

    @POST(QurtasConstants.loyaltyPoint)
    suspend fun loyaltyPoint(
        @Header("Authorization") token: String
    ): Response<LoyaltyPointResponse>


    @GET(QurtasConstants.creditPoint)
    suspend fun creditPoint(
        @Header("Authorization") token: String
    ): Response<CreditPointResponse>


    //M6

    @POST(QurtasConstants.PayCreditAmount)
    suspend fun PayCreditAmount(
        @Header("Authorization") token: String,
        @Body request: PayCreditAmountRequest
    ): Response<PayCreditAmountResponse>


    @POST(QurtasConstants.myOrders)
    suspend fun myOrders(
        @Header("Authorization") token: String,
//        @Body request: MyOrderRequest
    ): Response<MyOrderResponse>


    @POST(QurtasConstants.cancelOrder)
    suspend fun cancelOrder(
        @Header("Authorization") token: String,
        @Body request: CancelOrderRequest
    ): Response<CancelOrderResponse>


    @GET(QurtasConstants.singleOrderdetails + "/{orderId}")
    suspend fun singleOrderdetails(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: String,
    ): Response<SingleOrderDetailsResponse>


    @POST(QurtasConstants.returnOrder)
    suspend fun returnOrder(
        @Header("Authorization") token: String,
        @Body request: ReturnOrderRequest,
    ): Response<ReturnOrderResponse>


    @GET(QurtasConstants.returnOrderReasonlist)
    suspend fun returnOrderReasonList(
        @Header("Authorization") token: String,
    ): Response<CancelOrReturnOrderReasonListResponse>


    @GET(QurtasConstants.cancelOrderReasonlist)
    suspend fun cancelOrderReasonList(
        @Header("Authorization") token: String,
    ): Response<CancelOrReturnOrderReasonListResponse>

    @POST(QurtasConstants.orderInvoiceLink)
    suspend fun addProductRatingAndReview(
        @Header("Authorization") token: String,
        @Body request: OrderProductRatingRequest
    ): Response<OrderProductRatingResponse>


    @GET(QurtasConstants.orderInvoiceLink + "/{orderId}")
    suspend fun orderInvoiceLink(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: String,
    ): Response<OrderInvoiceLinkResponse>


}