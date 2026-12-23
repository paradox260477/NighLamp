package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentEffectsBinding implements ViewBinding {
    public final RecyclerView recyclerViewPalette;
    private final ConstraintLayout rootView;

    private FragmentEffectsBinding(ConstraintLayout rootView, RecyclerView recyclerViewPalette) {
        this.rootView = rootView;
        this.recyclerViewPalette = recyclerViewPalette;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentEffectsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentEffectsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_effects, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentEffectsBinding bind(View rootView) {
        int id = R.id.recyclerViewPalette;
        RecyclerView recyclerViewPalette = (RecyclerView) ViewBindings.findChildViewById(rootView, id);
        if (recyclerViewPalette != null) {
            return new FragmentEffectsBinding((ConstraintLayout) rootView, recyclerViewPalette);
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
