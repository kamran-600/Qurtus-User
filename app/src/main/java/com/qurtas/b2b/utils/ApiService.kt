package com.qurtas.b2b.utils

import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.adapter.ProductHistorySingleClearResponse
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentRequest
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentResponse
import com.qurtas.b2b.dataclass.AddMoneyWalletRequest
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.LoginResponseDataClass
import com.qurtas.b2b.dataclass.LogoutResponseDataClass
import com.qurtas.b2b.dataclass.RegisterUserRequest
import com.qurtas.b2b.dataclass.RegisterUserResponseDataClass
import com.qurtas.b2b.dataclass.ResendOtpResponseDataClass
import com.qurtas.b2b.dataclass.SocialSignUpRequest
import com.qurtas.b2b.dataclass.SocialSignUpResponseDataClass
import com.qurtas.b2b.dataclass.SubCategoryRequest
import com.qurtas.b2b.dataclass.SubCategoryResponse
import com.qurtas.b2b.dataclass.UploadImageResponseDataClass
import com.qurtas.b2b.dataclass.VerifyOtpRequest
import com.qurtas.b2b.dataclass.VerifyOtpResponseDataClass
import com.qurtas.b2b.dataclass.AddMoneyWalletResponse
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistResponse
import com.qurtas.b2b.dataclass.AllProduct
import com.qurtas.b2b.dataclass.BannerResponse
import com.qurtas.b2b.dataclass.GeneratePdfResponse
import com.qurtas.b2b.dataclass.ProductBrandListResponse
import com.qurtas.b2b.dataclass.ProductBySubCategoryRequest
import com.qurtas.b2b.dataclass.ProductBySubCategoryResponse
import com.qurtas.b2b.dataclass.ProductDetailsRequest
import com.qurtas.b2b.dataclass.ProductHistoryClearAllResponse
import com.qurtas.b2b.dataclass.ProductSearchRequest
import com.qurtas.b2b.dataclass.ProductSearchResponse
import com.qurtas.b2b.dataclass.ResendOtpRequest
import com.qurtas.b2b.dataclass.WalletTransactionResponse
import com.qurtas.b2b.dataclass.WishListDisplayResponse
import com.qurtas.b2b.dataclass.ProductHistoryDisplayResponse
import com.qurtas.b2b.dataclass.ProductHistorySingleClearRequest
import com.qurtas.b2b.dataclass.RecommendedResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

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


}