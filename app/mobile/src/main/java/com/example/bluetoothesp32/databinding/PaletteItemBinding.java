package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;
import com.google.android.material.card.MaterialCardView;

public final class PaletteItemBinding implements ViewBinding {
    public final MaterialCardView cardViewPalette;
    public final ImageView imageViewPalette;
    private final ConstraintLayout rootView;

    private PaletteItemBinding(ConstraintLayout rootView, MaterialCardView cardViewPalette, ImageView imageViewPalette) {
        this.rootView = rootView;
        this.cardViewPalette = cardViewPalette;
        this.imageViewPalette = imageViewPalette;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static PaletteItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static PaletteItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.palette_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static PaletteItemBinding bind(View rootView) {
        int id = R.id.cardViewPalette;
        MaterialCardView cardViewPalette = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
        if (cardViewPalette != null) {
            id = R.id.imageViewPalette;
            ImageView imageViewPalette = (ImageView) ViewBindings.findChildViewById(rootView, id);
            if (imageViewPalette != null) {
                return new PaletteItemBinding((ConstraintLayout) rootView, cardViewPalette, imageViewPalette);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
