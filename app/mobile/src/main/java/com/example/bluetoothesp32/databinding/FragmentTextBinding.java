package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentTextBinding implements ViewBinding {
    public final Button buttonOk;
    private final ConstraintLayout rootView;
    public final TextView textView;
    public final TextView textViewTitle;

    private FragmentTextBinding(ConstraintLayout rootView, Button buttonOk, TextView textView, TextView textViewTitle) {
        this.rootView = rootView;
        this.buttonOk = buttonOk;
        this.textView = textView;
        this.textViewTitle = textViewTitle;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentTextBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentTextBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_text, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentTextBinding bind(View rootView) {
        int id = R.id.buttonOk;
        Button buttonOk = (Button) ViewBindings.findChildViewById(rootView, id);
        if (buttonOk != null) {
            id = R.id.textView;
            TextView textView = (TextView) ViewBindings.findChildViewById(rootView, id);
            if (textView != null) {
                id = R.id.textViewTitle;
                TextView textViewTitle = (TextView) ViewBindings.findChildViewById(rootView, id);
                if (textViewTitle != null) {
                    return new FragmentTextBinding((ConstraintLayout) rootView, buttonOk, textView, textViewTitle);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
