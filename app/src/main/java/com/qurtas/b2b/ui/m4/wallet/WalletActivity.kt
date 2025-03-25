package com.qurtas.b2b.ui.m4.wallet

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.WalletHistoryAdapter
import com.qurtas.b2b.databinding.ActivityWalletBinding
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.downloadPdf
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWalletBinding
    private lateinit var sharedPreference: SharedPreference
    private val viewModel by viewModels<WalletViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        sharedPreference = SharedPreference.get(this)

        initView()
        initControll()
        observe()
    }

    private fun initView() {


        //API Hit
        viewModel.walletTransaction("Bearer " + sharedPreference.accessToken.toString())
        binding.tvWalletBalance.text = if (SharedPreference.get(this).amount == "") "0 د.ع" else SharedPreference.get(this).amount + " د.ع"


    }

    private fun initControll() {

        binding.apply {
            backBtn.setOnClickListener {
                finish()
            }
            btnAddMoney.setOnClickListener {
                startActivity(Intent(this@WalletActivity, AddMoneyActivity::class.java))
            }
            icDownload.setOnClickListener {
                viewModel.generatePdf("Bearer ${sharedPreference.accessToken}")
            }
        }


    }


    private fun observe() {


        viewModel.generatePdfResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    downloadPdf(it.data.data.Path, "Wallet History", progressBar = ProgressBar(this))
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



        viewModel.walletTransactionResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
//                    showToast(it.data.message)
                    binding.tvWalletBalance.text = it.data.data.WalletAmount.toString() + " د.ع"
                    sharedPreference.amount = it.data.data.WalletAmount.toString()
                    binding.rvWalletHistory.adapter =
                        WalletHistoryAdapter(it.data.data.all_transaction)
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

    override fun onResume() {
        viewModel.walletTransaction("Bearer " + sharedPreference.accessToken.toString())
        super.onResume()
    }


    /*private fun downloadPdf(pdfUrl: String) {
        val request = DownloadManager.Request(Uri.parse(pdfUrl))
        request.setTitle("Qurtas Wallet History")
        request.setDescription("Downloading PDF file")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            "Qurtas_Wallet_transaction${System.currentTimeMillis()}.pdf"
        )

        val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)
        val downloadReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val action = intent?.action
                if (DownloadManager.ACTION_DOWNLOAD_COMPLETE == action) {
                    showToast("Download Successful!")
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            registerReceiver(
                downloadReceiver,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                RECEIVER_NOT_EXPORTED
            )
        }

    }*/

}