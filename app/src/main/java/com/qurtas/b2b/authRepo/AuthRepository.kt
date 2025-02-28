package com.qurtas.b2b.authRepo

import com.qurtas.b2b.adapter.ProductHistorySingleClearResponse
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentRequest
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentResponse
import com.qurtas.b2b.dataclass.AddMoneyWalletRequest
import com.qurtas.b2b.dataclass.AddMoneyWalletResponse
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistResponse
import com.qurtas.b2b.dataclass.AllProduct
import com.qurtas.b2b.dataclass.BannerResponse
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.dataclass.GeneratePdfResponse
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.LoginResponseDataClass
import com.qurtas.b2b.dataclass.LogoutResponseDataClass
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
import com.qurtas.b2b.dataclass.SocialSignUpRequest
import com.qurtas.b2b.dataclass.SocialSignUpResponseDataClass
import com.qurtas.b2b.dataclass.SubCategoryRequest
import com.qurtas.b2b.dataclass.SubCategoryResponse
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
import com.qurtas.b2b.utils.URLs
import okhttp3.MultipartBody
import javax.inject.Inject

class AuthRepository @Inject constructor(networkConnectionInterceptor: NetworkConnectionInterceptor) :
    SafeApiCall() {

    private val service = RetrofitInstance.getRetrofitInstance(
        networkConnectionInterceptor, URLs.BASE_URL
    ).create(ApiService::class.java)

    suspend fun login(loginRequest: LoginRequest): ApiResult<LoginResponseDataClass> {
        return safeApiCall({
            service.login(loginRequest)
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
        accessToken: String,
        request: SubCategoryRequest
    ): ApiResult<SubCategoryResponse> {
        return safeApiCall({
            service.allSubCategory(accessToken, request)
        }, "")
    }


    suspend fun addMoneyWallet(
        accessToken: String,
        request: AddMoneyWalletRequest
    ): ApiResult<AddMoneyWalletResponse> {
        return safeApiCall({
            service.addMoneywallet(accessToken, request)
        }, "")
    }


    suspend fun addMoneyCompletePayment(
        accessToken: String,
        request: AddMoneyCompletePaymentRequest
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
        accessToken: String,
        request: AddOrRemoveWishlistRequest
    ): ApiResult<AddOrRemoveWishlistResponse> {
        return safeApiCall({
            service.addRemoveWishList(accessToken, request)
        }, "")
    }

    suspend fun SubCategoryProductAndSearch(
        accessToken: String,
        request: ProductBySubCategoryRequest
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
        accessToken: String,
        request: ProductSearchRequest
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
        accessToken: String,
        reqAllProduct: AllProduct? = null
    ): ApiResult<RecommendedResponse> {
        return safeApiCall({
            service.hitAllProduct(accessToken, reqAllProduct)
        }, "")
    }


    suspend fun productDetails(
        accessToken: String,
        request: ProductDetailsRequest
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


}