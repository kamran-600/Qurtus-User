package com.qurtas.b2b.utils

import android.app.Dialog
import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.DialogLocationPermissionBinding

object Utils {

    fun getColoredSpannable(
        context: Context,
        fullText: String,
        targetText: String,
        colorResId: Int,
        textSizeMultiplier: Float, // Add a parameter to control size increase
        isUnderline: Boolean,
    ): SpannableString {
        val spannable = SpannableString(fullText)
        val startIndex = fullText.indexOf(targetText)
        if (startIndex != -1) {
            // Set the text color
            spannable.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(context, colorResId)),
                startIndex,
                startIndex + targetText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            // Set the text size
            spannable.setSpan(
                RelativeSizeSpan(textSizeMultiplier),
                startIndex,
                startIndex + targetText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            if (isUnderline)
            // Underline the text
                spannable.setSpan(
                    UnderlineSpan(),
                    startIndex,
                    startIndex + targetText.length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
        }
        return spannable
    }

    fun showPermissionDialog(
        context: Context,
        onPermissionGranted: () -> Unit,
        onPermissionDenied: () -> Unit,
        isNotification: Boolean
    ) {
        val dialogBinding = DialogLocationPermissionBinding.inflate(LayoutInflater.from(context))
        val dialog = Dialog(context)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val btnAllow = dialogBinding.allowButton
        val btnDeny = dialogBinding.cancelButton
        val icon = dialogBinding.ivLocationIcon
        val title = dialogBinding.title
        val description = dialogBinding.description

        if (!isNotification) {
            icon.setImageResource(R.drawable.location_icon)
            title.text = context.getString(R.string.location_permission_required)
            description.text =
                context.getString(R.string.we_will_need_your_location_to_give_you_better_experience)
        } else {
            title.text = context.getString(R.string.notification_permission_required)
            description.text =
                context.getString(R.string.app_would_like_to_access_notification_permission)
            icon.setImageResource(R.drawable.notification_icon)
        }
        btnAllow.setOnClickListener {
            onPermissionGranted()
            dialog.dismiss()
        }
        btnDeny.setOnClickListener {
            onPermissionDenied()
            dialog.dismiss()
        }
        dialog.show()
    }
}