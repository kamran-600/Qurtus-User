package com.qurtas.b2b.fragments.signup

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.InputFilter.LengthFilter
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.FacebookSdk
import com.facebook.GraphRequest
import com.facebook.appevents.AppEventsLogger
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentCreateAccountBinding
import com.qurtas.b2b.databinding.UploadFileDialogLayoutBinding
import com.qurtas.b2b.dataclass.RegisterUserRequest
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.fragments.verifyotp.VerifyOtpFragment
import com.qurtas.b2b.utils.ApiResult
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
import com.qurtas.b2b.GoogleSignInUtils
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.dataclass.SocialSignUpRequest
import com.qurtas.b2b.fragments.home.HomeFragment
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.getLatLong
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File


@Suppress("DEPRECATION")
@AndroidEntryPoint
class RegisterUserFragment : Fragment() {

    private var _binding: FragmentCreateAccountBinding? = null
    private val binding get() = _binding!!
    private val registerUserViewModel: RegisterUserViewModel by viewModels()
    private var cameraImageUri: Uri? = null

    private lateinit var callbackManager: CallbackManager

    private var uploadedDocumentData: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateAccountBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        callbackManager = CallbackManager.Factory.create()
//        setupFacebookLogin()


        initView()
        initControl()
        observeUploadDocumentsResponse()
        observeRegisterUserResponse()
        observeSocialResponse()


        /*...............FacebookCallback......................................*/
        FacebookSdk.sdkInitialize(requireContext())
        AppEventsLogger.activateApp(requireActivity().application)
        callbackManager = CallbackManager.Factory.create()
        LoginManager.getInstance()
            .registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                /*................fun Sucess.....................................*/
                override fun onSuccess(result: LoginResult) {
                    requestUserProfile(result)
                    Log.e("####Success", result.toString())
                    showToast("fb Success")
                }

                /*................fun Cancel.....................................*/
                override fun onCancel() {
                    Log.e("####onCancel", "onCancel")
                    showToast("fb onCancel")
                }

                /*................fun Error.....................................*/
                override fun onError(error: FacebookException) {
                    Log.e("####onError", "onError    $error")
                    showToast("fb onCancel")

                }
            })


    }

    private fun initView() {

        binding.apply {

            etFullName.filters = arrayOf(nameInputFilter, LengthFilter(50))
            etBusinessName.filters = arrayOf(nameInputFilter, LengthFilter(50))
            etEnterEmailId.filters = arrayOf(emailInputFilter)
            etEnterMobileNumber.filters = arrayOf(spaceInputFilter, LengthFilter(10))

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

            btnContinue.setOnClickListener {
                if (validateFields()) {
                    val name = etFullName.text.toString()
                    val businessName = etBusinessName.text.toString()
                    val countryCode = ccp.text.toString()
                    val mobileNumber = etEnterMobileNumber.text.toString()
                    val emailId = etEnterEmailId.text.toString()
                    val file = uploadedDocumentData
                    val numberInWhatsapp = if (checkboxWhatsapp.isChecked) "1" else "0"

                    context?.getLatLong { lat, long ->
                        if (lat != null && long != null) {
                            registerUserViewModel.registerUser(
                                RegisterUserRequest(
                                    name,
                                    businessName,
                                    countryCode,
                                    mobileNumber,
                                    emailId,
                                    uploadedDocumentData,
                                    numberInWhatsapp,
                                    latitude = lat,  //30.822359,
                                    longitude = long  //-90.510948
                                )
                            )
                        }
                    }
                    if (uploadedDocumentData.isNullOrEmpty()) {
                        registerUserViewModel.uploadFileToDb(
                            file.toString()
                        )
                    }
                }
            }

            uploadBusinessDocuments.setOnClickListener {
                openDialog()
            }
            tvAlreadyHaveAccountSignup.setOnClickListener {
                replaceFragment(LoginFragment())
            }

        }
    }

    val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Handle result here
        GoogleSignInUtils.doGoogleSignIn(
            context = requireContext(),
            scope = lifecycleScope,
            launcher = null,
            login = {})
    }

    private fun initControl() {
        binding.llGoogle.setOnClickListener {
            GoogleSignInUtils.doGoogleSignIn(context = requireContext(),
                scope = lifecycleScope,
                launcher = launcher,
                login = { googleIdTokenCredential ->

                    context?.getLatLong { lat, long ->
                        if (lat != null && long != null) {
                            registerUserViewModel.socialSignUp(
                                socialSignUpRequest = SocialSignUpRequest(
                                    deviceToken = "m-laptop",
                                    deviceType = "1",
                                    email = googleIdTokenCredential.id,
                                    name = googleIdTokenCredential.displayName,
                                    profileImage = googleIdTokenCredential.profilePictureUri.toString(),
                                    socialType = 1,
                                    uniqueId = googleIdTokenCredential.idToken.take(25),
                                    latitude = lat,     //30.822359,
                                    longitude = long    //-90.510948
                                )
                            )
                        }
                    }

                })
        }

        binding.llFacebook.setOnClickListener {
            facebookSignIn()
        }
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
                    requireContext(), Manifest.permission.CAMERA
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
        val filePart = getFileMultiPart(
            requireContext(), requireContext().contentResolver, imageUri, "file"
        )
        filePart?.let {
            registerUserViewModel.uploadFileApi(filePart)
        }
    }


    private fun createImageUri(): Uri {
        val image = File(
            requireContext().applicationContext.getExternalFilesDir(null),
            "${getString(R.string.app_name)}${System.currentTimeMillis()}.jpg"
        )
        return FileProvider.getUriForFile(
            requireContext(), "com.qurtas.b2b.fileprovider", image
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

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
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

    private fun observeSocialResponse() {
        registerUserViewModel.socialSignupResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message.toString())
                    SharedPreference.get(requireContext()).accessToken = it.data.data?.accessToken
                    SharedPreference.get(requireContext()).profileStatus =
                        it.data.data?.isUserVerified
                    SharedPreference.get(requireContext()).userName = it.data.data?.name
                    SharedPreference.get(requireContext()).userProfile = it.data.data?.profileImage
                    startActivity(Intent(requireContext(), MainActivity::class.java))
                    requireActivity().finish()

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils().showProgress(requireContext(), false)
                }
            }
        }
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

//                uploadedDocumentData.isNullOrEmpty() -> {
//                    showToast(getString(R.string.please_upload_business_documents))
//                    false
//                }

                else -> true
            }
        }
    }

    /*
        private fun setupFacebookLogin() {
            LoginManager.getInstance()
                .registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                    override fun onSuccess(result: LoginResult) {
                        Log.d("FB_LOGIN", "Login successful")
                        fetchFacebookUserProfile()
                    }

                    override fun onCancel() {
                        Log.d("FB_LOGIN", "Login cancelled by user")
                    }

                    override fun onError(error: FacebookException) {
                        Log.e("FB_LOGIN", "Login error: ${error.localizedMessage}", error)
                    }
                })
        }

        private fun fetchFacebookUserProfile() {
            val accessToken = AccessToken.getCurrentAccessToken()

            if (accessToken == null || accessToken.isExpired) {
                Log.e("FB_PROFILE", "Access token is missing or expired")
                return
            }

            val request = GraphRequest.newMeRequest(accessToken) { jsonObject, response ->
                if (response?.error != null) {
                    Log.e("FB_PROFILE", "Graph API error: ${response.error!!.errorMessage}")
                    return@newMeRequest
                }

                try {
                    val name = jsonObject?.optString("name", "Unknown") ?: "Unknown"
                    val email = jsonObject?.optString("email", "No email available") ?: "No email"
                    val id = jsonObject?.getString("id") ?: ""
                    val profilePictureUrl = "https://graph.facebook.com/$id/picture?type=large"

                    context?.getLatLong { lat, long ->
                        if (lat != null && long != null) {
                            registerUserViewModel.socialSignUp(
                                socialSignUpRequest = SocialSignUpRequest(
                                    deviceToken = "m-laptop",
                                    deviceType = "1",
                                    email = email,
                                    name = name,
                                    profileImage = profilePictureUrl,
                                    socialType = 1,
                                    uniqueId = id,
                                    latitude = lat,
                                    longitude = long
                                )
                            )
                        }
                    }


                } catch (e: Exception) {
                    Log.e("FB_PROFILE", "Failed to parse profile", e)
                }
            }

            val parameters = Bundle().apply {
                putString("fields", "id,name,email,picture")
            }
            request.parameters = parameters
            request.executeAsync()
        }*/


    private fun facebookSignIn() {
        LoginManager.getInstance()
            .logInWithReadPermissions(this, listOf("email", "public_profile", "user_friends"))
    }


    /*...........callBack in .........facebookSignIn............................*/
    private fun requestUserProfile(loginResult: LoginResult) {
        val graphRequest = GraphRequest.newMeRequest(
            loginResult.accessToken
        ) { me, response ->
            var socialname = me?.getString("first_name")
            socialname += " " + me?.getString("last_name")
            var socialEmail = me?.optString("email")
            var socialImage = me?.getString("profileImage")
            if (socialEmail != null) {
                showToast(socialEmail)
            }
            val socialId = me?.getString("id")
            /*............Api   hit social login .facebook......................*/


            context?.getLatLong { lat, long ->
                if (lat != null && long != null) {
                    registerUserViewModel.socialSignUp(
                        socialSignUpRequest = SocialSignUpRequest(
                            deviceToken = "m-laptop",
                            deviceType = "1",
                            email = socialEmail.toString(),
                            name = socialname.toString() + socialname.toString(),
                            profileImage = socialImage.toString(),
                            socialType = 1,
                            uniqueId = id.toString(),
                            latitude = lat,
                            longitude = long
                        )
                    )
                }
            }

            Log.e("Facebook", socialId!!)
            Log.e("SocialEmail", response.toString())
        }
        val bundle = Bundle()
        bundle.putString("fields", "picture.type(large),id, first_name,email,last_name, gender")
        graphRequest.parameters = bundle
        graphRequest.executeAsync()
    }


}
