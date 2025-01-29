package com.qurtas.b2b.fragments.signup

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.InputFilter.LengthFilter
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentCreateAccountBinding
import com.qurtas.b2b.databinding.UploadFileDialogLayoutBinding
import com.qurtas.b2b.dataclass.RegisterUserRequest
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.fragments.verifyotp.VerifyOtpFragment
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.FileUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.emailInputFilter
import com.qurtas.b2b.utils.getFileMultiPart
import com.qurtas.b2b.utils.hasPermissionInManifest
import com.qurtas.b2b.utils.isPermissionGranted
import com.qurtas.b2b.utils.isValidEmail
import com.qurtas.b2b.utils.nameInputFilter
import com.qurtas.b2b.utils.openAppInfo
import com.qurtas.b2b.utils.replaceFragment
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.spaceInputFilter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest


@AndroidEntryPoint
class RegisterUserFragment : Fragment() {

    private var _binding: FragmentCreateAccountBinding? = null
    private val binding get() = _binding!!
    private val registerUserViewModel: RegisterUserViewModel by viewModels()
    private var selectedFilePath: String? = null
    private lateinit var registerUserRequest: RegisterUserRequest

    private var cameraImageUri: Uri? = null
    private lateinit var dialogBuilder: AlertDialog

    private var profileImageUri: String? = null


    //    private var mGoogleSignInClient: GoogleSignInClient? = null
//    private var callbackManager: CallbackManager? = null
    private var uploadedDocumentData: String? = null

    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.data
                if (uri != null) {
                    // Handle single file selection
                    val filePath = FileUtils.getFilePathFromUri(requireActivity(), uri)
                    if (filePath != null) {
                        selectedFilePath = filePath // Store the single file path
                        binding.uploadBusinessDocuments.text = File(filePath).name
                        Log.d("FilePicker", "Selected file path: $filePath")
                    } else {
                        showToast("Failed to resolve file path")
                    }
                } else {
                    showToast("No valid file selected")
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


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateAccountBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        binding.apply {

            /*  // Generate Key Hash for Facebook app configuration
              FacebookSdk.sdkInitialize(requireActivity())
              callbackManager = CallbackManager.Factory.create()
              generateKeyHash()*/

            observeUploadDocumentsResponse()
            observeRegisterUserResponse()
            // observeSocialSignupResponse()

            tvGetUpdateOnWhatsapp.text = com.qurtas.b2b.utils.Utils.getColoredSpannable(
                requireActivity(),
                getString(R.string.number_is_also_available_on_whatsapp_get_latest_updates),
                getString(R.string.get_latest_updates),
                R.color.project_color,
                1f,
                false
            )
            acceptTheTermsCondition.text = com.qurtas.b2b.utils.Utils.getColoredSpannable(
                requireActivity(),
                getString(R.string.accept_the_terms_conditions),
                getString(R.string.terms_conditions),
                R.color.project_color,
                1f,
                false
            )
//            tvAlreadyHaveAccountSignup.text = com.qurtas.b2b.utils.Utils.getColoredSpannable(
//                requireActivity(),
//                getString(R.string.already_have_an_account_sign_up),
//                getString(R.string.sign_up),
//                R.color.project_color,
//                1.1f,
//                false
//            )
            btnContinue.setOnClickListener {
                if (validateFields()) {
                    val name = etFullName.text.toString()
                    val businessName = etBusinessName.text.toString()
                    val countryCode = ccp.selectedCountryCodeWithPlus
                    val mobileNumber = etEnterMobileNumber.text.toString()
                    val emailId = etEnterEmailId.text.toString()
                    val file = selectedFilePath
                    val numberInWhatsapp = if (checkboxWhatsapp.isChecked) "1" else "0"
                    registerUserRequest = RegisterUserRequest(
                        name,
                        businessName,
                        countryCode,
                        mobileNumber,
                        emailId,
                        file.toString(),
                        numberInWhatsapp
                    )
                    if (uploadedDocumentData.isNullOrEmpty()) {
                        registerUserViewModel.uploadFileToDb(
                            file.toString()
                        )
                    }
                    registerUserViewModel.registerUser(registerUserRequest)
                }
            }

            uploadBusinessDocuments.setOnClickListener {
                openDialog()
            }
            tvAlreadyHaveAccountSignup.setOnClickListener {
                replaceFragment(LoginFragment())
            }


//            llGoogle.setOnClickListener {
//                signIn()
//            }


            /*           llApple.setOnClickListener {
                           showLoading(true)
                           val provider = OAuthProvider.newBuilder("apple.com").apply {
                               scopes = arrayOf("email", "name").toMutableList()
                               addCustomParameter("locale", "en")
                           }
                           val auth = FirebaseAuth.getInstance()
                           auth.pendingAuthResult?.addOnSuccessListener { authResult ->
                               authResult.user?.let { user ->
                                   handleAppleSignInSuccess(user)
                               }
                           }?.addOnFailureListener { e ->
                               Log.e("Apple addOnFailureListener -> ", e.message.toString())
                           } ?: run {
                               auth.startActivityForSignInWithProvider(requireActivity(), provider.build())
                                   .addOnSuccessListener { authResult ->
                                       showLoading(false)

                                       authResult.user?.let { user ->
                                           handleAppleSignInSuccess(user)
                                       }
                                   }.addOnFailureListener { e ->
                                       showLoading(false)
                                       Log.d("addOnFailureListener", "Apple Sign In Fail -> ${e.message}")
                                   }
                           }
                           llFacebook.setOnClickListener {
                               faceBookSignIn()
                           }
                       }*/
        }
        // Handle Back Press
//        moveToPreviousPage(LoginFragment())
    }

    private fun openDialog() {
        val dialogBinding = UploadFileDialogLayoutBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireActivity()).create()
        dialog.setView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.ivCameraImg.setOnClickListener {
            // Handle camera image selection
            dialog.dismiss()
            if (hasPermissionInManifest(
                    requireContext(),
                    Manifest.permission.CAMERA
                ) && !requireContext().isPermissionGranted(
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
        val filePart =
            getFileMultiPart(requireContext(), requireContext().contentResolver, imageUri, "file")
        filePart?.let {
            registerUserViewModel.uploadFileApi(filePart)
        }
    }


    private fun createImageUri(): Uri {
        val image =
            File(
                requireContext().applicationContext.getExternalFilesDir(null),
                "${getString(R.string.app_name)}${System.currentTimeMillis()}.jpg"
            )
        return FileProvider.getUriForFile(
            requireContext(),
            "com.qurtas.b2b.fileprovider",
            image
        )
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { it ->
            if (it) {
                launchCamera()
            } else {
                requireContext().openAppInfo()
                showToast("Please allow camera permission to capture Photos")
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { it ->
            if (it) {
                lifecycleScope.launch {
                    cameraImageUri?.let {
                        binding.uploadBusinessDocuments.text = getFileName(requireContext(), it)
                        uploadFile(it)
                    }
                }
            }
        }


    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) {
        it?.let { uri ->
            lifecycleScope.launch {
                binding.uploadBusinessDocuments.text = getFileName(requireContext(), uri)
                uploadFile(uri)
            }
        }
    }


    private fun showDialog() {
        val dialog = Dialog(requireActivity())
        dialog.setContentView(R.layout.dialog_account_verified)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        lifecycleScope.launch {
            delay(2000)
            dialog.dismiss()
        }
    }

    private fun validateFields(): Boolean {
        binding.apply {
            return when {
                etFullName.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_full_name))
                    false
                }

                etBusinessName.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_business_name))
                    false
                }

                etEnterMobileNumber.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_mobile_number))
                    false
                }

                etEnterMobileNumber.text.toString().length < 5 -> {
                    showCustomToast(getString(R.string.please_enter_a_valid_mobile_number))
                    false
                }

                etEnterEmailId.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_email_id))
                    false
                }

                !etEnterEmailId.text.toString().isValidEmail() -> {
                    showToast(getString(R.string.please_enter_email_id))
                    false
                }


                !checkboxTermsCondition.isChecked -> {
                    showToast(getString(R.string.please_accept_terms_and_conditions))
                    false
                }

                selectedFilePath.toString().isEmpty() || selectedFilePath.toString().isBlank() -> {
                    showToast(getString(R.string.please_upload_business_documents))
                    false
                }

                else -> true
            }
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*" // Accept any file type
            /*"image*/
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/pdf"))
        }
        filePickerLauncher.launch(intent)
    }

    private fun showLoading(showLoading: Boolean) {
        binding.apply {
            if (showLoading) {
                btnContinue.visibility = View.INVISIBLE
                progressBar.visibility = View.VISIBLE
            } else {
                btnContinue.visibility = View.VISIBLE
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun observeUploadDocumentsResponse() {
        registerUserViewModel.uploadDocumentsResponse.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResult.Success -> {
                    showLoading(false)
                    uploadedDocumentData = it.data.data
                    profileImageUri = it.data.data

                }

                is ApiResult.APIError -> {
                    selectedFilePath?.let { it1 -> registerUserViewModel.uploadFileToDb(it1) }
                    showLoading(false)
                }

                is ApiResult.Error -> {
                    showLoading(false)
                }

                is ApiResult.Loading -> {
                    showLoading(true)
                }
            }
        }
    }

    private fun observeRegisterUserResponse() {
        registerUserViewModel.registerUserResponse.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResult.Success -> {
                    showLoading(false)
                    showToast(it.data.message)
                    Prefs.putString(QurtasConstants.ID, it.data.data.id.toString())
                    val verifyOtpFragment = VerifyOtpFragment()
                    val bundle = Bundle()
                    bundle.putString(QurtasConstants.KEY, "signup")
                    bundle.putString(QurtasConstants.COUNTRY_CODE, it.data.data.country_code)
                    bundle.putString(QurtasConstants.MOBILE_NUMBER, it.data.data.mobile)
                    verifyOtpFragment.arguments = bundle
                    replaceFragment(verifyOtpFragment)
                    showLoading(false)
                }

                is ApiResult.APIError -> {
                    showLoading(false)
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showLoading(false)
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    showLoading(true)
                }
            }
        }
    }

    /*private fun signIn() {
        val intent = mGoogleSignInClient!!.signInIntent
        startActivityForResult(intent, 1000)
    }*/

    /*  override fun onActivityResult(
          requestCode: Int, resultCode: Int, data: Intent?
      ) {
          super.onActivityResult(requestCode, resultCode, data)
          if (requestCode == 1000) {
              val task = GoogleSignIn.getSignedInAccountFromIntent(data)
              try {
                  val account: GoogleSignInAccount? = task.getResult(ApiException::class.java)
                  if (account != null) {
                      registerUserViewModel.socialSignUp(
                          SocialSignUpRequest(
                              "m-laptop",
                              "1",
                              account.email!!,
                              account.givenName!!,
                              account.photoUrl.toString(),
                              "1",
                              account.id!!
                          )
                      )
                  }
              } catch (e: ApiException) {
                  Log.e("TAG", e.message.toString())
              }

          } else {
              callbackManager?.onActivityResult(requestCode, resultCode, data)
          }
          // Pass the activity result back to the Facebook SDK
          callbackManager?.onActivityResult(requestCode, resultCode, data)
      }*/

    /* private fun handleAppleSignInSuccess(user: FirebaseUser) {
         val providerData = user.providerData.getOrNull(1)
         val uniqueId = providerData?.uid.takeIf { !it.isNullOrEmpty() } ?: user.uid
         val userName = user.displayName.orEmpty()
         val email = user.email.orEmpty()
         val profileImage = user.photoUrl.toString()
         registerUserViewModel.socialSignUp(
             SocialSignUpRequest(
                 "m-laptop", "1", email, userName, profileImage, "3", uniqueId
             )
         )
     }
 *//*
        private fun observeSocialSignupResponse() {
            registerUserViewModel.socialSignupResponse.observe(viewLifecycleOwner) {
                when (it) {
                    is ApiResult.Success -> {
                        showLoading(false)
                        showToast(it.data.message)
                        startActivity(Intent(requireActivity(), MainActivity::class.java))
                        requireActivity().finish()
                    }

                    is ApiResult.APIError -> {
                        showLoading(false)
                        showToast(it.string)
                    }

                    is ApiResult.Error -> {
                        showLoading(false)
                        showToast(it.exception.message.toString())
                    }

                    is ApiResult.Loading -> {
                        showLoading(true)
                    }
                }
            }
        }
    */

    private fun generateKeyHash() {
        try {
            val info = requireActivity().packageManager.getPackageInfo(
                requireActivity().packageName, PackageManager.GET_SIGNATURES
            )
            for (signature in info.signatures!!) {
                val md = MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val keyHash = Base64.encodeToString(md.digest(), Base64.DEFAULT)
                Log.d("KeyHash", "KeyHash: $keyHash")
            }
        } catch (e: Exception) {
            Log.e("KeyHashError", "Error generating Key Hash", e)
        }
    }

    /*  private fun faceBookSignIn() {
          LoginManager.getInstance().logInWithReadPermissions(
              requireActivity(), listOf("email", "public_profile")
          )
          LoginManager.getInstance()
              .registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                  override fun onSuccess(result: LoginResult) {
                      // Successful login
                      handleFacebookAccessToken(result.accessToken)
                  }

                  override fun onCancel() {
                      showToast("Login Cancelled")
                  }

                  override fun onError(error: FacebookException) {
                      showToast(error.message.toString())
                      Log.e("Facebook Login", "Error: ", error)
                  }
              })
      }*/

    /*   private fun handleFacebookAccessToken(accessToken: AccessToken) {
           showToast("Login Successful")
           // Use GraphRequest to get additional user information
           val request = GraphRequest.newMeRequest(accessToken) { jsonObject, _ ->
               parseUserData(jsonObject!!)
           }
           val parameters = Bundle()
           parameters.putString("fields", "id,first_name,last_name,name,email,picture.type(large)")
           request.parameters = parameters
           request.executeAsync()
       }*/

    /*  private fun parseUserData(jsonObject: JSONObject) {
          try {
              val userId = jsonObject.getString("id")
              val firstName = jsonObject.optString("first_name")
              val lastName = jsonObject.optString("last_name")
              val fullName = jsonObject.optString("name")
              val email = jsonObject.optString("email")
              val profilePic =
                  jsonObject.getJSONObject("picture").getJSONObject("data").getString("url")

              Log.d("Facebook Login", "User Data: ID=$userId, Name=$fullName, Email=$email")
              Log.d("Facebook Login", "Profile Picture: $profilePic")

              // Redirect to MainActivity with user details
              val intent = Intent(requireActivity(), MainActivity::class.java).apply {
                  putExtra("USER_ID", userId)
                  putExtra("FIRST_NAME", firstName)
                  putExtra("LAST_NAME", lastName)
                  putExtra("FULL_NAME", fullName)
                  putExtra("EMAIL", email)
                  putExtra("PROFILE_PIC", profilePic)
              }
              startActivity(intent)
              requireActivity().finish()
          } catch (e: Exception) {
              Log.e("Facebook Login", "Error parsing user data", e)
          }
      }*/


    private fun initView() {
        binding.etFullName.filters = arrayOf(nameInputFilter, LengthFilter(50))
        binding.etBusinessName.filters = arrayOf(nameInputFilter, LengthFilter(50))
        binding.etEnterEmailId.filters = arrayOf(emailInputFilter)
        binding.etEnterMobileNumber.filters = arrayOf(spaceInputFilter, LengthFilter(10))
    }


    @SuppressLint("MissingInflatedId")
    private fun showCustomToast(message: String) {
        val inflater = layoutInflater
        val layout = inflater.inflate(
            R.layout.custom_toast_layout, null
        )

        val text = layout.findViewById<TextView>(R.id.text)
        text.text = message

        val toast = Toast(requireContext().applicationContext)
        toast.duration = Toast.LENGTH_LONG
        toast.view = layout
        toast.show()
    }
}