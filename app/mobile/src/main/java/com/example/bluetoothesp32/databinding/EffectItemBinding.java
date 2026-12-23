package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;
import com.google.android.material.card.MaterialCardView;

public final class EffectItemBinding implements ViewBinding {
    public final MaterialCardView cardView;
    private final ConstraintLayout rootView;
    public final TextView textViewEffect;

    private EffectItemBinding(ConstraintLayout rootView, MaterialCardView cardView, TextView textViewEffect) {
        this.rootView = rootView;
        this.cardView = cardView;
        this.textViewEffect = textViewEffect;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static EffectItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static EffectItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.effect_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static EffectItemBinding bind(View rootView) {
        int id = R.id.cardView;
        MaterialCardView cardView = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
        if (cardView != null) {
            id = R.id.textViewEffect;
            TextView textViewEffect = (TextView) ViewBindings.findChildViewById(rootView, id);
            if (textViewEffect != null) {
                return new EffectItemBinding((ConstraintLayout) rootView, cardView, textViewEffect);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
