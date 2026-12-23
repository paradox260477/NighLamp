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

public final class DevicesItemBinding implements ViewBinding {
    public final MaterialCardView materialCardView;
    private final ConstraintLayout rootView;
    public final TextView textViewDevice;
    public final View view2;

    private DevicesItemBinding(ConstraintLayout rootView, MaterialCardView materialCardView, TextView textViewDevice, View view2) {
        this.rootView = rootView;
        this.materialCardView = materialCardView;
        this.textViewDevice = textViewDevice;
        this.view2 = view2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static DevicesItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static DevicesItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.devices_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static DevicesItemBinding bind(View rootView) {
        View view2;
        int id = R.id.materialCardView;
        MaterialCardView materialCardView = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
        if (materialCardView != null) {
            id = R.id.textViewDevice;
            TextView textViewDevice = (TextView) ViewBindings.findChildViewById(rootView, id);
            if (textViewDevice != null && (view2 = ViewBindings.findChildViewById(rootView, (id = R.id.view2))) != null) {
                return new DevicesItemBinding((ConstraintLayout) rootView, materialCardView, textViewDevice, view2);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
