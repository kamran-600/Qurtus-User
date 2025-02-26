package com.qurtas.b2b

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.databinding.ActivityAddToCardBinding
import com.qurtas.b2b.utils.statusBarTransparent

class AddToCardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddToCardBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddToCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()


    }

    private fun initView() {}
    private fun initControl() {}
    private fun observer() {}

}