package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentPalettesBinding implements ViewBinding {
    public final RecyclerView recyclerViewPalette;
    private final ConstraintLayout rootView;

    private FragmentPalettesBinding(ConstraintLayout rootView, RecyclerView recyclerViewPalette) {
        this.rootView = rootView;
        this.recyclerViewPalette = recyclerViewPalette;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentPalettesBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentPalettesBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_palettes, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentPalettesBinding bind(View rootView) {
        int id = R.id.recyclerViewPalette;
        RecyclerView recyclerViewPalette = (RecyclerView) ViewBindings.findChildViewById(rootView, id);
        if (recyclerViewPalette != null) {
            return new FragmentPalettesBinding((ConstraintLayout) rootView, recyclerViewPalette);
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
