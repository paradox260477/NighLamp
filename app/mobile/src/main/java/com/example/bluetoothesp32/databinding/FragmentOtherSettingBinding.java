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
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public final class FragmentOtherSettingBinding implements ViewBinding {
    public final Button buttonCancel;
    public final Button buttonOk;
    public final MaterialCardView cardView;
    public final TextInputEditText inputTextNumberLed;
    private final ConstraintLayout rootView;
    public final TextInputLayout textInputLayout;
    public final TextView textViewDialog;

    private FragmentOtherSettingBinding(ConstraintLayout rootView, Button buttonCancel, Button buttonOk, MaterialCardView cardView, TextInputEditText inputTextNumberLed, TextInputLayout textInputLayout, TextView textViewDialog) {
        this.rootView = rootView;
        this.buttonCancel = buttonCancel;
        this.buttonOk = buttonOk;
        this.cardView = cardView;
        this.inputTextNumberLed = inputTextNumberLed;
        this.textInputLayout = textInputLayout;
        this.textViewDialog = textViewDialog;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentOtherSettingBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentOtherSettingBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_other_setting, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentOtherSettingBinding bind(View rootView) {
        int id = R.id.buttonCancel;
        Button buttonCancel = (Button) ViewBindings.findChildViewById(rootView, id);
        if (buttonCancel != null) {
            id = R.id.buttonOk;
            Button buttonOk = (Button) ViewBindings.findChildViewById(rootView, id);
            if (buttonOk != null) {
                id = R.id.cardView;
                MaterialCardView cardView = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
                if (cardView != null) {
                    id = R.id.inputTextNumberLed;
                    TextInputEditText inputTextNumberLed = (TextInputEditText) ViewBindings.findChildViewById(rootView, id);
                    if (inputTextNumberLed != null) {
                        id = R.id.textInputLayout;
                        TextInputLayout textInputLayout = (TextInputLayout) ViewBindings.findChildViewById(rootView, id);
                        if (textInputLayout != null) {
                            id = R.id.textViewDialog;
                            TextView textViewDialog = (TextView) ViewBindings.findChildViewById(rootView, id);
                            if (textViewDialog != null) {
                                return new FragmentOtherSettingBinding((ConstraintLayout) rootView, buttonCancel, buttonOk, cardView, inputTextNumberLed, textInputLayout, textViewDialog);
                            }
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
