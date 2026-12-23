package com.example.bluetoothesp32;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import java.util.List;

public final class PagerAdapter extends FragmentStateAdapter {
    private final List<? extends Fragment> list;

    public PagerAdapter(FragmentActivity fa, List<? extends Fragment> list) {
        super(fa);
        this.list = list;
    }

    @Override
    public int getItemCount() {
        return this.list.size();
    }

    @Override
    public Fragment createFragment(int position) {
        return this.list.get(position);
    }
}
