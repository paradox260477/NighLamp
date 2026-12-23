package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentSplashBinding implements ViewBinding {
    public final ImageView imageView;
    private final ConstraintLayout rootView;
    public final TextView textView;

    private FragmentSplashBinding(ConstraintLayout rootView, ImageView imageView, TextView textView) {
        this.rootView = rootView;
        this.imageView = imageView;
        this.textView = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentSplashBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentSplashBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_splash, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentSplashBinding bind(View rootView) {
        int id = R.id.imageView;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(rootView, id);
        if (imageView != null) {
            id = R.id.textView;
            TextView textView = (TextView) ViewBindings.findChildViewById(rootView, id);
            if (textView != null) {
                return new FragmentSplashBinding((ConstraintLayout) rootView, imageView, textView);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
