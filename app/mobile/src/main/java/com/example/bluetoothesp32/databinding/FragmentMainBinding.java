package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentMainBinding implements ViewBinding {
    public final Guideline guideline2;
    public final LinearLayout linearLayout1;
    public final LinearLayout linearLayout2;
    private final ConstraintLayout rootView;

    private FragmentMainBinding(ConstraintLayout rootView, Guideline guideline2, LinearLayout linearLayout1, LinearLayout linearLayout2) {
        this.rootView = rootView;
        this.guideline2 = guideline2;
        this.linearLayout1 = linearLayout1;
        this.linearLayout2 = linearLayout2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentMainBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentMainBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_main, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentMainBinding bind(View rootView) {
        int id = R.id.guideline2;
        Guideline guideline2 = (Guideline) ViewBindings.findChildViewById(rootView, id);
        if (guideline2 != null) {
            id = R.id.linearLayout1;
            LinearLayout linearLayout1 = (LinearLayout) ViewBindings.findChildViewById(rootView, id);
            if (linearLayout1 != null) {
                id = R.id.linearLayout2;
                LinearLayout linearLayout2 = (LinearLayout) ViewBindings.findChildViewById(rootView, id);
                if (linearLayout2 != null) {
                    return new FragmentMainBinding((ConstraintLayout) rootView, guideline2, linearLayout1, linearLayout2);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
