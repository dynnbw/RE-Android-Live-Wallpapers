package com.reandroid.wallpaper.settings;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/* loaded from: classes.dex */
public class SettingsPagerAdapter extends FragmentStateAdapter {
    public SettingsPagerAdapter(FragmentActivity activity) {
        super(activity);
    }

    @Override // androidx.viewpager2.adapter.FragmentStateAdapter
    public Fragment createFragment(int position) {
        if (position == 0) {
            return new FallSettingsFragment();
        }
        return new GrassSettingsFragment();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return 2;
    }
}
