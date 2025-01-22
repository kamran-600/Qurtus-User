package com.qurtas.b2b.activity

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityMainBinding
import com.qurtas.b2b.fragments.category.CategoryFragment
import com.qurtas.b2b.fragments.home.HomeFragment
import com.qurtas.b2b.fragments.myorder.MyOrderFragment
import com.qurtas.b2b.fragments.myprofile.MyProfileFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.apply {
            // Make it default selected
            updateSelection(ivHome)
            replaceFragment(HomeFragment())

            ivHome.setOnClickListener { v ->
                updateSelection(v)
                replaceFragment(HomeFragment())
            }
            ivProfile.setOnClickListener { v ->
                updateSelection(v)
                replaceFragment(MyProfileFragment())
            }
            ivCategory.setOnClickListener { v ->
                updateSelection(v)
                replaceFragment(CategoryFragment())
            }
            ivMyOrder.setOnClickListener { v ->
                updateSelection(v)
                replaceFragment(MyOrderFragment())
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager: FragmentManager = supportFragmentManager
        val transaction: FragmentTransaction = fragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_container_main, fragment)
        transaction.addToBackStack(null)
        transaction.commit()
    }

    private fun updateSelection(selectedView: View) {
        binding.ivHome.setImageResource(R.drawable.home_unselected)
        binding.ivCategory.setImageResource(R.drawable.category_unselected)
        binding.ivMyOrder.setImageResource(R.drawable.my_order_unselected)
        binding.ivProfile.setImageResource(R.drawable.profile_unselected)

        when (selectedView) {
            binding.ivHome -> binding.ivHome.setImageResource(R.drawable.home_selected)
            binding.ivCategory -> binding.ivCategory.setImageResource(R.drawable.category_selected)
            binding.ivMyOrder -> binding.ivMyOrder.setImageResource(R.drawable.my_order_selected)
            binding.ivProfile -> binding.ivProfile.setImageResource(R.drawable.my_profile_selected)
        }
    }
}