package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentRecyclerDeviceBinding implements ViewBinding {
    public final RecyclerView recyclerView;
    private final ConstraintLayout rootView;
    public final TextView textViewDialog2;

    private FragmentRecyclerDeviceBinding(ConstraintLayout rootView, RecyclerView recyclerView, TextView textViewDialog2) {
        this.rootView = rootView;
        this.recyclerView = recyclerView;
        this.textViewDialog2 = textViewDialog2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentRecyclerDeviceBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentRecyclerDeviceBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_recycler_device, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentRecyclerDeviceBinding bind(View rootView) {
        int id = R.id.recyclerView;
        RecyclerView recyclerView = (RecyclerView) ViewBindings.findChildViewById(rootView, id);
        if (recyclerView != null) {
            id = R.id.textViewDialog2;
            TextView textViewDialog2 = (TextView) ViewBindings.findChildViewById(rootView, id);
            if (textViewDialog2 != null) {
                return new FragmentRecyclerDeviceBinding((ConstraintLayout) rootView, recyclerView, textViewDialog2);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
