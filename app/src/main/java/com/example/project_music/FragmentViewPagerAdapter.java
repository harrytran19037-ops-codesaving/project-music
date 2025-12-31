package com.example.project_music;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class FragmentViewPagerAdapter extends FragmentStateAdapter {

    // Cập nhật lên 3 tabs (Home, Library, Account)
    private static final int NUM_TABS = 3;

    public FragmentViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        //
        switch (position) {
            case 0:
                return new HomeFragment();
            case 1:
                return new LibraryFragment();
            case 2:
                // Trả về AccountFragment cho vị trí thứ ba (index 2)
                return new AccountFragment();
            default:
                return new HomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return NUM_TABS;
    }
}