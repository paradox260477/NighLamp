package com.example.bluetoothesp32;

import android.graphics.Color;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.bluetoothesp32.databinding.FragmentMainBinding;
import com.google.android.material.card.MaterialCardView;
import java.util.List;
import kotlin.collections.CollectionsKt;

public final class ColorFragment extends Fragment implements View.OnLongClickListener, View.OnClickListener {
    private List<String> colors = CollectionsKt.emptyList();
    private LinearLayout.LayoutParams layoutParams;
    private LinearLayout linearLayout1;
    private LinearLayout linearLayout2;

    private DataViewModel getDataViewModel() {
        return new ViewModelProvider(requireActivity()).get(DataViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FragmentMainBinding binding = FragmentMainBinding.inflate(inflater);
        this.linearLayout1 = binding.linearLayout1;
        this.linearLayout2 = binding.linearLayout2;
        this.linearLayout1.setGravity(17);
        this.linearLayout2.setGravity(17);

        DisplayMetrics metrics = getResources().getDisplayMetrics();
        Log.d("MyTag", metrics.heightPixels + "   " + metrics.widthPixels + "   " + metrics.density + "   " + metrics.densityDpi + ' ');
        int size;
        int margin;
        if (metrics.densityDpi <= 320) {
            size = 92;
            margin = 5;
        } else if (metrics.densityDpi < 560) {
            size = 152;
            margin = 10;
        } else {
            size = 196;
            margin = 10;
        }
        this.layoutParams = new LinearLayout.LayoutParams(size, size);
        this.layoutParams.leftMargin = margin;
        this.layoutParams.rightMargin = margin;

        getDataViewModel().getGetJson().observe(getViewLifecycleOwner(), getJson -> {
            this.colors = getJson.getListColorArray();
            setView();
        });
        return binding.getRoot();
    }

    private void setView() {
        this.linearLayout1.removeAllViews();
        this.linearLayout2.removeAllViews();
        int size = this.colors.size();
        for (int i = 0; i < size; i++) {
            MaterialCardView card = new MaterialCardView(getActivity());
            card.setStrokeColor(ViewCompat.MEASURED_STATE_MASK);
            card.setStrokeWidth(3);
            card.setRadius(20.0f);
            card.setLayoutParams(this.layoutParams);
            card.setOnClickListener(this);
            card.setOnLongClickListener(this);
            card.setId(i);
            card.setCardBackgroundColor(Color.parseColor(this.colors.get(i)));
            if (i <= (size / 2) - 1) {
                this.linearLayout1.addView(card);
            } else {
                this.linearLayout2.addView(card);
            }
        }
    }

    @Override
    public boolean onLongClick(View v) {
        int colorId = v.getId();
        String color = this.colors.get(colorId);
        DialogFragment dialog = new DialogFragment();
        getDataViewModel().getDialog().setValue(new Event.Dialog("setSelectColor", null, getDataViewModel()));
        getDataViewModel().getCustomColor().setValue(new Event.CustomColor(colorId, color, 0));
        dialog.show(requireActivity().getSupportFragmentManager(), "dialog");
        return true;
    }

    @Override
    public void onClick(View v) {
        int colorId = v.getId();
        String color = this.colors.get(colorId);
        getDataViewModel().getCustomColor().setValue(new Event.CustomColor(colorId, color, 1));
    }
}
