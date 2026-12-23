package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;
import com.google.android.material.card.MaterialCardView;

public final class FragmentTimePickerDialogBinding implements ViewBinding {
    public final Button buttonCancel;
    public final Button buttonOk;
    public final MaterialCardView cardView;
    public final NumberPicker numberPickerHour;
    public final NumberPicker numberPickerMinute;
    private final ConstraintLayout rootView;
    public final TextView textView;
    public final TextView textView2;
    public final TextView textViewDialog;

    private FragmentTimePickerDialogBinding(ConstraintLayout rootView, Button buttonCancel, Button buttonOk, MaterialCardView cardView, NumberPicker numberPickerHour, NumberPicker numberPickerMinute, TextView textView, TextView textView2, TextView textViewDialog) {
        this.rootView = rootView;
        this.buttonCancel = buttonCancel;
        this.buttonOk = buttonOk;
        this.cardView = cardView;
        this.numberPickerHour = numberPickerHour;
        this.numberPickerMinute = numberPickerMinute;
        this.textView = textView;
        this.textView2 = textView2;
        this.textViewDialog = textViewDialog;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentTimePickerDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentTimePickerDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_time_picker_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentTimePickerDialogBinding bind(View rootView) {
        int id = R.id.buttonCancel;
        Button buttonCancel = (Button) ViewBindings.findChildViewById(rootView, id);
        if (buttonCancel != null) {
            id = R.id.buttonOk;
            Button buttonOk = (Button) ViewBindings.findChildViewById(rootView, id);
            if (buttonOk != null) {
                id = R.id.cardView;
                MaterialCardView cardView = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
                if (cardView != null) {
                    id = R.id.numberPickerHour;
                    NumberPicker numberPickerHour = (NumberPicker) ViewBindings.findChildViewById(rootView, id);
                    if (numberPickerHour != null) {
                        id = R.id.numberPickerMinute;
                        NumberPicker numberPickerMinute = (NumberPicker) ViewBindings.findChildViewById(rootView, id);
                        if (numberPickerMinute != null) {
                            id = R.id.textView;
                            TextView textView = (TextView) ViewBindings.findChildViewById(rootView, id);
                            if (textView != null) {
                                id = R.id.textView2;
                                TextView textView2 = (TextView) ViewBindings.findChildViewById(rootView, id);
                                if (textView2 != null) {
                                    id = R.id.textViewDialog;
                                    TextView textViewDialog = (TextView) ViewBindings.findChildViewById(rootView, id);
                                    if (textViewDialog != null) {
                                        return new FragmentTimePickerDialogBinding((ConstraintLayout) rootView, buttonCancel, buttonOk, cardView, numberPickerHour, numberPickerMinute, textView, textView2, textViewDialog);
                                    }
                                }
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
