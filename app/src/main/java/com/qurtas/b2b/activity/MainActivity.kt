package com.qurtas.b2b.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityMainBinding
import com.qurtas.b2b.fragments.category.CategoryFragment
import com.qurtas.b2b.fragments.home.HomeFragment
import com.qurtas.b2b.fragments.myorder.MyOrderFragment
import com.qurtas.b2b.fragments.myprofile.MyProfileFragment
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreference: SharedPreference


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sharedPreference = SharedPreference.get(this)
        statusBarTransparent()

        sharedPreference.isLongedIn = "1"

        initView()


        /*  binding.apply {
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
          }*/
    }

    /*    private fun replaceFragment(fragment: Fragment) {
            val fragmentManager: FragmentManager = supportFragmentManager
            val transaction: FragmentTransaction = fragmentManager.beginTransaction()
            transaction.replace(R.id.fragment_container_main, fragment)
            transaction.addToBackStack(null).commit()
        }

        private fun updateSelection(selectedView: View) {
            binding.apply {
                ivHome.setImageResource(R.drawable.home_unselected)
                ivCategory.setImageResource(R.drawable.category_unselected)
                ivMyOrder.setImageResource(R.drawable.my_order_unselected)
                ivProfile.setImageResource(R.drawable.profile_unselected)

                when (selectedView) {
                    ivHome -> ivHome.setImageResource(R.drawable.home_selected)
                    ivCategory -> ivCategory.setImageResource(R.drawable.category_selected)
                    ivMyOrder -> ivMyOrder.setImageResource(R.drawable.my_order_selected)
                    ivProfile -> ivProfile.setImageResource(R.drawable.my_profile_selected)
                }
            }
        }*/

    private fun initView() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as? NavHostFragment
        navHostFragment?.let { navController ->
            binding.bottomNav.setupWithNavController(navController.navController)
        }

    }
}