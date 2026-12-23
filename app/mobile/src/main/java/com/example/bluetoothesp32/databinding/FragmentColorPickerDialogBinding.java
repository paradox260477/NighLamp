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
import com.skydoves.colorpickerview.ColorPickerView;
import com.skydoves.colorpickerview.sliders.BrightnessSlideBar;

public final class FragmentColorPickerDialogBinding implements ViewBinding {
    public final BrightnessSlideBar brightnessSlide;
    public final Button buttonCancel;
    public final Button buttonOk;
    public final MaterialCardView cardView;
    public final ColorPickerView colorPickerView;
    private final ConstraintLayout rootView;
    public final TextView textViewDialog;

    private FragmentColorPickerDialogBinding(ConstraintLayout rootView, BrightnessSlideBar brightnessSlide, Button buttonCancel, Button buttonOk, MaterialCardView cardView, ColorPickerView colorPickerView, TextView textViewDialog) {
        this.rootView = rootView;
        this.brightnessSlide = brightnessSlide;
        this.buttonCancel = buttonCancel;
        this.buttonOk = buttonOk;
        this.cardView = cardView;
        this.colorPickerView = colorPickerView;
        this.textViewDialog = textViewDialog;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentColorPickerDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentColorPickerDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_color_picker_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentColorPickerDialogBinding bind(View rootView) {
        int id = R.id.brightnessSlide;
        BrightnessSlideBar brightnessSlide = (BrightnessSlideBar) ViewBindings.findChildViewById(rootView, id);
        if (brightnessSlide != null) {
            id = R.id.buttonCancel;
            Button buttonCancel = (Button) ViewBindings.findChildViewById(rootView, id);
            if (buttonCancel != null) {
                id = R.id.buttonOk;
                Button buttonOk = (Button) ViewBindings.findChildViewById(rootView, id);
                if (buttonOk != null) {
                    id = R.id.cardView;
                    MaterialCardView cardView = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
                    if (cardView != null) {
                        id = R.id.colorPickerView;
                        ColorPickerView colorPickerView = (ColorPickerView) ViewBindings.findChildViewById(rootView, id);
                        if (colorPickerView != null) {
                            id = R.id.textViewDialog;
                            TextView textViewDialog = (TextView) ViewBindings.findChildViewById(rootView, id);
                            if (textViewDialog != null) {
                                return new FragmentColorPickerDialogBinding((ConstraintLayout) rootView, brightnessSlide, buttonCancel, buttonOk, cardView, colorPickerView, textViewDialog);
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
