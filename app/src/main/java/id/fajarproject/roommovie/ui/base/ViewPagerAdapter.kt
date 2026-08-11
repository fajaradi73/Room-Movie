package id.fajarproject.roommovie.ui.base

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter


/**
 * Create by Fajar Adi Prasetyo on 20/07/2020.
 */

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    private var mFragmentList : MutableList<Fragment> = arrayListOf()
    private val mFragmentTitleList: MutableList<String> = arrayListOf()

    override fun getItemCount(): Int = mFragmentList.size

    override fun createFragment(position: Int): Fragment {
        return mFragmentList[position]
    }

    fun addFrag(fragment: Fragment, title: String){
        mFragmentList.add(fragment)
        mFragmentTitleList.add(title)
    }

    fun getPageTitle(position: Int): String = mFragmentTitleList[position]

    fun getItem(position: Int): Fragment = mFragmentList[position]
}