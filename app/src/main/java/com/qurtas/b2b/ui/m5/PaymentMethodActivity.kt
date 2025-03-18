package com.qurtas.b2b.ui.m5

import android.Manifest
import android.app.TaskStackBuilder
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.facebook.CallbackManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.adapter.WalletHistoryAdapter
import com.qurtas.b2b.databinding.ActivityPaymentMethodBinding
import com.qurtas.b2b.databinding.BankDetailDialogBinding
import com.qurtas.b2b.databinding.UploadFileDialogLayoutBinding
import com.qurtas.b2b.dataclass.CompletePaymentRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.fragments.signup.RegisterUserViewModel
import com.qurtas.b2b.ui.m4.wallet.WalletViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.getFileMultiPart
import com.qurtas.b2b.utils.hasPermissionInManifest
import com.qurtas.b2b.utils.isPermissionGranted
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.openAppInfo
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

@AndroidEntryPoint
class PaymentMethodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentMethodBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val walletViewModel by viewModels<WalletViewModel>()
    private val registerUserViewModel: RegisterUserViewModel by viewModels()

    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }
    private lateinit var selectedPaymentMethod: String
    private var cameraImageUri: Uri? = null
    private var uploadedDocumentData: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()

    }

    private fun initView() {

        walletViewModel.walletTransaction("Bearer " + sharedPreference.accessToken.toString())
        categoryViewModel.creditPointHitApi("Bearer " + sharedPreference.accessToken.toString())

        binding.tvWalletAmount.text =
            if (SharedPreference.get(this).amount == "") "0 د.ع" else SharedPreference.get(this).amount + " د.ع"


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        handlePaymentMethodClick()
        binding.btnProceed.setOnClickListener {
            if (isAnyPaymentMethodSelected()) {
                categoryViewModel.completePaymentHitApi(
                    accessToken = "Bearer " + sharedPreference.accessToken,
                    request = CompletePaymentRequest(
                        Payment_status = "complete",
                        online_transactionId = "transactionId" + randum(111111, 999999).toString(),
                        payment_method = selectedPaymentMethod,
                        unique_id = intent.getStringExtra("unique_transactionId")!!,
                        upload_receipt = if (binding.clTransferToBank.isSelected && uploadedDocumentData != null) uploadedDocumentData!! else ""
                    )
                )
//
            } else {
                showToast("Please select payment method")
            }
        }

        binding.tvUploadPaymentReceipt.setOnClickListener {
            openDialog()
        }

    }

    private fun observer() {


        categoryViewModel.creditPointResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvMyCreditsAmount.text = it.data.data.remaining_amount.toString()
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@PaymentMethodActivity, false)
                }
            }
        }



        registerUserViewModel.uploadDocumentsResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    uploadedDocumentData = it.data.data
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@PaymentMethodActivity, false)
                }
            }
        }

        categoryViewModel.completePaymentResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    startActivity(
                        Intent(
                            this@PaymentMethodActivity,
                            OrderPlacedSuccessfulActivity::class.java
                        ).putExtra("unique_transactionId", it.data.data.unique_transactionId)
                    )
                    finishAffinity()
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@PaymentMethodActivity, false)
                }
            }
        }



        walletViewModel.walletTransactionResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
//                    showToast(it.data.message)
                    binding.tvWalletAmount.text = it.data.data.WalletAmount.toString() + " د.ع"
                    sharedPreference.amount = it.data.data.WalletAmount.toString()
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())

                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this, false)
                }
            }
        }


    }

    private fun handlePaymentMethodClick() {
        binding.apply {
            clTransferToBank.setOnClickListener {
                paymentInstructionDialog()
                it.isSelected = true
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE
                selectedPaymentMethod = "bank_transfer"
                clCreditDebitCard.isSelected = false
                clWallet.isSelected = false
                clMyCredits.isSelected = false
            }
            clCreditDebitCard.setOnClickListener {
                it.isSelected = true
                selectedPaymentMethod = "card"
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE

                clTransferToBank.isSelected = false
                clWallet.isSelected = false
                clMyCredits.isSelected = false
            }
            clCreditDebitCard.performClick()
            clWallet.setOnClickListener {
                it.isSelected = true
                selectedPaymentMethod = "wallet"
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE

                clCreditDebitCard.isSelected = false
                clTransferToBank.isSelected = false
                clMyCredits.isSelected = false
            }
            clMyCredits.setOnClickListener {
                it.isSelected = true
                selectedPaymentMethod = "my_credit"
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE

                clCreditDebitCard.isSelected = false
                clWallet.isSelected = false
                clTransferToBank.isSelected = false
            }
        }


    }

    private fun paymentInstructionDialog() {
        val dialogBinding = BankDetailDialogBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.getWindow()!!.getAttributes().windowAnimations = R.style.DialogAnimation
        dialog.show()

        dialogBinding.ivClose.setOnClickListener {
            dialog.dismiss()
        }
        dialog.setOnDismissListener {
            lifecycleScope.launch {
                delay(200)
                binding.tvUploadPaymentReceipt.visibility = View.VISIBLE
                binding.tvUploadPaymentReceiptsTxt.visibility = View.VISIBLE
            }
        }
    }


    private fun openDialog() {
        val dialogBinding = UploadFileDialogLayoutBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.ivCameraImg.setOnClickListener {
            // Handle camera image selection
            dialog.dismiss()
            if (hasPermissionInManifest(
                    this, Manifest.permission.CAMERA
                ) && !this.isPermissionGranted(
                    Manifest.permission.CAMERA
                )
            ) {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                launchCamera()
            }
        }
        dialogBinding.ivGalleryImg.setOnClickListener {
            // Handle gallery image selection
            galleryLauncher.launch("image/*")
            dialog.dismiss()
        }
        dialogBinding.ivPdfImg.setOnClickListener {
//            openFilePicker()
            galleryLauncher.launch("application/pdf")
            dialog.dismiss()
        }

        dialog.show()
    }


    private fun launchCamera() {
        cameraImageUri = createImageUri()
        Log.d("TAG", cameraImageUri.toString())

        cameraImageUri?.let {
            cameraLauncher.launch(it)
        }
    }

    private suspend fun uploadFile(imageUri: Uri) {
        val filePart = getFileMultiPart(
            this, this.contentResolver, imageUri, "file"
        )
        filePart?.let {
            registerUserViewModel.uploadFileApi(filePart)
        }
    }


    private fun createImageUri(): Uri {
        val image = File(
            this.applicationContext.getExternalFilesDir(null),
            "${getString(R.string.app_name)}${System.currentTimeMillis()}.jpg"
        )
        return FileProvider.getUriForFile(
            this, "com.qurtas.b2b.fileprovider", image
        )
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { it ->
            if (it) {
                launchCamera()
            } else {
                this.openAppInfo()
                showToast("Please allow camera permission to capture Photos")
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { it ->
            if (it) {
                lifecycleScope.launch {
                    cameraImageUri?.let {
                        binding.tvUploadPaymentReceipt.text =
                            getFileName(this@PaymentMethodActivity, it)
                        uploadFile(it)
                    }
                }
            }
        }


    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) {
        it?.let { uri ->
            lifecycleScope.launch {
                binding.tvUploadPaymentReceipt.text = getFileName(this@PaymentMethodActivity, uri)
                uploadFile(uri)
            }
        }
    }

    fun getFileName(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null).use { cursor ->
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = cursor.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.lastPathSegment
        }
        return result
    }


    private fun isAnyPaymentMethodSelected(): Boolean {
        return when {
            binding.clCreditDebitCard.isSelected || binding.clWallet.isSelected || binding.clMyCredits.isSelected -> true

            binding.clTransferToBank.isSelected -> {
                if (uploadedDocumentData.isNullOrEmpty()) {
                    showToast("Please upload bank receipt")
                    false
                } else {
                    true
                }
            }

            else -> false
        }
    }


    fun randum(from: Int, to: Int): Int {
        return Random.nextInt(to - from) + from
    }

}