package com.qurtas.b2b.fragments.category

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.adapter.AddToCartResponse
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.AddNewAddressRequest
import com.qurtas.b2b.dataclass.AddNewAddressResponse
import com.qurtas.b2b.dataclass.AddToCartRequest
import com.qurtas.b2b.dataclass.AllProduct
import com.qurtas.b2b.dataclass.ApplyPromoCodeRequest
import com.qurtas.b2b.dataclass.ApplyPromoCodeResponse
import com.qurtas.b2b.dataclass.CartDetailsShowResponse
import com.qurtas.b2b.dataclass.CartIncrementDecrementRequest
import com.qurtas.b2b.dataclass.CartIncrementDecrementResponse
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.dataclass.CompletePaymentRequest
import com.qurtas.b2b.dataclass.CompletePaymentResponse
import com.qurtas.b2b.dataclass.CreditPointResponse
import com.qurtas.b2b.dataclass.DeleteAddressResponse
import com.qurtas.b2b.dataclass.EditAddressResponse
import com.qurtas.b2b.dataclass.GetAllAddressResponse
import com.qurtas.b2b.dataclass.GetPromoCodeListResponse
import com.qurtas.b2b.dataclass.LoyaltyPointResponse
import com.qurtas.b2b.dataclass.OrderCompleteStatusResponse
import com.qurtas.b2b.dataclass.PlacedOrderRequest
import com.qurtas.b2b.dataclass.PlacedOrderResponse
import com.qurtas.b2b.dataclass.ProductBrandListResponse
import com.qurtas.b2b.dataclass.ProductDetailsRequest
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.dataclass.ProductHistoryClearAllResponse
import com.qurtas.b2b.dataclass.RecommendedResponse
import com.qurtas.b2b.dataclass.SubCategoryRequest
import com.qurtas.b2b.dataclass.SubCategoryResponse
import com.qurtas.b2b.dataclass.UpdateAddressRequest
import com.qurtas.b2b.dataclass.UpdateAddressResponse
import com.qurtas.b2b.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategorySubCategoryViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _allCategoryListResponse: MutableLiveData<ApiResult<CategoryResponse>> =
        MutableLiveData()
    val allCategoryListResponse: LiveData<ApiResult<CategoryResponse>> = _allCategoryListResponse

    fun getCategoryList(accessToken: String) {
        viewModelScope.launch {
            _allCategoryListResponse.value = ApiResult.Loading
            val response = authRepository.getCategoryList(accessToken)
            _allCategoryListResponse.value = response
        }
    }

    private val _recommendedProduct: MutableLiveData<ApiResult<RecommendedResponse>> =
        MutableLiveData()
    val recommenedProductData: LiveData<ApiResult<RecommendedResponse>> = _recommendedProduct

    fun hitRecommendedProduct(accessToken: String) {
        viewModelScope.launch {
            _recommendedProduct.value = ApiResult.Loading
            val response = authRepository.hitRecommendProduct(accessToken)
            _recommendedProduct.value = response
        }
    }

    private val _allProduct: MutableLiveData<ApiResult<RecommendedResponse>> = MutableLiveData()
    val allProductData: LiveData<ApiResult<RecommendedResponse>> = _allProduct

    fun hitAllProduct(accessToken: String) {
        viewModelScope.launch {
            _allProduct.value = ApiResult.Loading
            val response = authRepository.hitAllProduct(accessToken, AllProduct(search = ""))
            _allProduct.value = response
        }
    }


    private val _allSubCategoryListResponse: MutableLiveData<ApiResult<SubCategoryResponse>> =
        MutableLiveData()
    val allSubCategoryListResponse: LiveData<ApiResult<SubCategoryResponse>> =
        _allSubCategoryListResponse

    fun getSubCategoryList(accessToken: String, request: SubCategoryRequest) {
        viewModelScope.launch {
            _allSubCategoryListResponse.value = ApiResult.Loading
            val response = authRepository.getSubCategoryList(accessToken, request)
            _allSubCategoryListResponse.value = response
        }
    }

    //M4 api

    private val _productDetailsResponse: MutableLiveData<ApiResult<ProductDetailsResponse>> =
        MutableLiveData()
    val productDetailsResponse: LiveData<ApiResult<ProductDetailsResponse>> =
        _productDetailsResponse

    fun productDetailsHitApi(accessToken: String, request: ProductDetailsRequest) {
        viewModelScope.launch {
            _productDetailsResponse.value = ApiResult.Loading
            val response = authRepository.productDetails(accessToken, request)
            _productDetailsResponse.value = response
        }
    }


    private val _brandListResponse: MutableLiveData<ApiResult<ProductBrandListResponse>> =
        MutableLiveData()
    val brandListResponse: LiveData<ApiResult<ProductBrandListResponse>> = _brandListResponse

    fun brandListHitApi(accessToken: String) {
        viewModelScope.launch {
            _brandListResponse.value = ApiResult.Loading
            val response = authRepository.brandList(accessToken)
            _brandListResponse.value = response
        }
    }


    //M5
    private val _addToCartResponse: MutableLiveData<ApiResult<AddToCartResponse>> =
        MutableLiveData()
    val addToCartResponse: LiveData<ApiResult<AddToCartResponse>> = _addToCartResponse

    fun addToCartHitApi(accessToken: String, request: AddToCartRequest) {
        viewModelScope.launch {
            _addToCartResponse.value = ApiResult.Loading
            val response = authRepository.addToCart(accessToken, request = request)
            _addToCartResponse.value = response
        }
    }


    private val _cartDetailsShowResponse: MutableLiveData<ApiResult<CartDetailsShowResponse>> =
        MutableLiveData()
    val cartDetailsShowResponse: LiveData<ApiResult<CartDetailsShowResponse>> =
        _cartDetailsShowResponse

    fun cartDetailsShowHitApi(accessToken: String) {
        viewModelScope.launch {
            _cartDetailsShowResponse.value = ApiResult.Loading
            val response = authRepository.cartDetailsShow(accessToken)
            _cartDetailsShowResponse.value = response
        }
    }


    private val _cartIncrementDecrementResponse: MutableLiveData<ApiResult<CartIncrementDecrementResponse>> =
        MutableLiveData()
    val cartIncrementDecrementResponse: LiveData<ApiResult<CartIncrementDecrementResponse>> =
        _cartIncrementDecrementResponse

    fun cartIncrementDecrementHitApi(accessToken: String, request: CartIncrementDecrementRequest) {
        viewModelScope.launch {
            _cartIncrementDecrementResponse.value = ApiResult.Loading
            val response =
                authRepository.cartIncrementDecrement(accessToken = accessToken, request = request)
            _cartIncrementDecrementResponse.value = response
        }
    }


    private val _getAllAddressResponse: MutableLiveData<ApiResult<GetAllAddressResponse>> =
        MutableLiveData()
    val getAllAddressResponse: LiveData<ApiResult<GetAllAddressResponse>> = _getAllAddressResponse

    fun getAllAddressHitApi(accessToken: String) {
        viewModelScope.launch {
            _getAllAddressResponse.value = ApiResult.Loading
            val response = authRepository.getAllAddress(accessToken = accessToken)
            _getAllAddressResponse.value = response
        }
    }

    private val _addNewAddressResponse: MutableLiveData<ApiResult<AddNewAddressResponse>> =
        MutableLiveData()
    val addNewAddressResponse: LiveData<ApiResult<AddNewAddressResponse>> = _addNewAddressResponse

    fun addNewAddressHitApi(accessToken: String, request: AddNewAddressRequest) {
        viewModelScope.launch {
            _addNewAddressResponse.value = ApiResult.Loading
            val response = authRepository.addNewAddress(accessToken = accessToken, request)
            _addNewAddressResponse.value = response
        }
    }


    private val _applyPromoCodeResponse: MutableLiveData<ApiResult<ApplyPromoCodeResponse>> =
        MutableLiveData()
    val applyPromoCodeResponse: LiveData<ApiResult<ApplyPromoCodeResponse>> =
        _applyPromoCodeResponse

    fun applyPromoCodeHitApi(accessToken: String, request: ApplyPromoCodeRequest) {
        viewModelScope.launch {
            _applyPromoCodeResponse.value = ApiResult.Loading
            val response = authRepository.applyPromoCode(accessToken = accessToken, request)
            _applyPromoCodeResponse.value = response
        }
    }


    private val _showEditAddressResponse: MutableLiveData<ApiResult<EditAddressResponse>> =
        MutableLiveData()
    val showEditAddressResponse: LiveData<ApiResult<EditAddressResponse>> = _showEditAddressResponse

    fun showEditAddressHitApi(accessToken: String, id: Int) {
        viewModelScope.launch {
            _showEditAddressResponse.value = ApiResult.Loading
            val response = authRepository.showEditAddress(accessToken = accessToken, id)
            _showEditAddressResponse.value = response
        }
    }


    private val _userUpdateAddressResponse: MutableLiveData<ApiResult<UpdateAddressResponse>> =
        MutableLiveData()
    val userUpdateAddressResponse: LiveData<ApiResult<UpdateAddressResponse>> =
        _userUpdateAddressResponse

    fun userUpdateAddressHitApi(accessToken: String, request: UpdateAddressRequest) {
        viewModelScope.launch {
            _userUpdateAddressResponse.value = ApiResult.Loading
            val response =
                authRepository.userUpdateAddress(accessToken = accessToken, request = request)
            _userUpdateAddressResponse.value = response
        }
    }


    private val _allPromoCodeShowResponse: MutableLiveData<ApiResult<GetPromoCodeListResponse>> =
        MutableLiveData()
    val allPromoCodeShowResponse: LiveData<ApiResult<GetPromoCodeListResponse>> =
        _allPromoCodeShowResponse

    fun allPromoCodeShowHitApi(accessToken: String) {
        viewModelScope.launch {
            _allPromoCodeShowResponse.value = ApiResult.Loading
            val response = authRepository.allPromoCodeShow(accessToken = accessToken)
            _allPromoCodeShowResponse.value = response
        }
    }


    private val _placeOrderResponse: MutableLiveData<ApiResult<PlacedOrderResponse>> =
        MutableLiveData()
    val placeOrderResponse: LiveData<ApiResult<PlacedOrderResponse>> = _placeOrderResponse

    fun placeOrderHitApi(accessToken: String, request: PlacedOrderRequest) {
        viewModelScope.launch {
            _placeOrderResponse.value = ApiResult.Loading
            val response = authRepository.placeOrder(accessToken = accessToken, request = request)
            _placeOrderResponse.value = response
        }
    }


    private val _completePaymentResponse: MutableLiveData<ApiResult<CompletePaymentResponse>> =
        MutableLiveData()
    val completePaymentResponse: LiveData<ApiResult<CompletePaymentResponse>> =
        _completePaymentResponse

    fun completePaymentHitApi(accessToken: String, request: CompletePaymentRequest) {
        viewModelScope.launch {
            _completePaymentResponse.value = ApiResult.Loading
            val response =
                authRepository.completePayment(accessToken = accessToken, request = request)
            _completePaymentResponse.value = response
        }
    }


    private val _loyaltyPointResponse: MutableLiveData<ApiResult<LoyaltyPointResponse>> =
        MutableLiveData()
    val loyaltyPointResponse: LiveData<ApiResult<LoyaltyPointResponse>> = _loyaltyPointResponse

    fun loyaltyPointHitApi(accessToken: String) {
        viewModelScope.launch {
            _loyaltyPointResponse.value = ApiResult.Loading
            val response = authRepository.loyaltyPoint(accessToken = accessToken)
            _loyaltyPointResponse.value = response
        }
    }


    private val _deleteAddressResponse: MutableLiveData<ApiResult<DeleteAddressResponse>> =
        MutableLiveData()
    val deleteAddressResponse: LiveData<ApiResult<DeleteAddressResponse>> = _deleteAddressResponse

    fun deleteAddressHitApi(accessToken: String, id: Int) {
        viewModelScope.launch {
            _deleteAddressResponse.value = ApiResult.Loading
            val response = authRepository.deleteAddress(accessToken = accessToken, id = id)
            _deleteAddressResponse.value = response
        }
    }


    private val _orderCompleteStatusResponse: MutableLiveData<ApiResult<OrderCompleteStatusResponse>> =
        MutableLiveData()
    val orderCompleteStatusResponse: LiveData<ApiResult<OrderCompleteStatusResponse>> =
        _orderCompleteStatusResponse

    fun orderCompleteStatusHitApi(accessToken: String, orderId: String) {
        viewModelScope.launch {
            _orderCompleteStatusResponse.value = ApiResult.Loading
            val response =
                authRepository.orderCompleteStatus(accessToken = accessToken, orderId = orderId)
            _orderCompleteStatusResponse.value = response
        }
    }


    private val _creditPointResponse: MutableLiveData<ApiResult<CreditPointResponse>> =
        MutableLiveData()
    val creditPointResponse: LiveData<ApiResult<CreditPointResponse>> = _creditPointResponse

    fun creditPointHitApi(accessToken: String) {
        viewModelScope.launch {
            _creditPointResponse.value = ApiResult.Loading
            val response = authRepository.creditPoint(accessToken = accessToken)
            _creditPointResponse.value = response
        }
    }


}