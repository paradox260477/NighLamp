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
import com.google.android.material.switchmaterial.SwitchMaterial;

public final class FragmentSettingBinding implements ViewBinding {
    public final MaterialCardView Timer;
    public final MaterialCardView cardChangeTime;
    public final MaterialCardView cardOtherSetting;
    private final ConstraintLayout rootView;
    public final SwitchMaterial switchDayNight;
    public final SwitchMaterial switcherTimerOff;
    public final TextView textView3;
    public final TextView textViewNumberLed;
    public final TextView textViewTimeEffect;
    public final TextView textViewTimePalette;
    public final TextView textViewTimerOff;
    public final TextView textViewTitleChange;
    public final TextView textViewTitleOtherSetting;
    public final TextView textViewTitleTimer;
    public final View view;

    private FragmentSettingBinding(ConstraintLayout rootView, MaterialCardView Timer, MaterialCardView cardChangeTime, MaterialCardView cardOtherSetting, SwitchMaterial switchDayNight, SwitchMaterial switcherTimerOff, TextView textView3, TextView textViewNumberLed, TextView textViewTimeEffect, TextView textViewTimePalette, TextView textViewTimerOff, TextView textViewTitleChange, TextView textViewTitleOtherSetting, TextView textViewTitleTimer, View view) {
        this.rootView = rootView;
        this.Timer = Timer;
        this.cardChangeTime = cardChangeTime;
        this.cardOtherSetting = cardOtherSetting;
        this.switchDayNight = switchDayNight;
        this.switcherTimerOff = switcherTimerOff;
        this.textView3 = textView3;
        this.textViewNumberLed = textViewNumberLed;
        this.textViewTimeEffect = textViewTimeEffect;
        this.textViewTimePalette = textViewTimePalette;
        this.textViewTimerOff = textViewTimerOff;
        this.textViewTitleChange = textViewTitleChange;
        this.textViewTitleOtherSetting = textViewTitleOtherSetting;
        this.textViewTitleTimer = textViewTitleTimer;
        this.view = view;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentSettingBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentSettingBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_setting, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentSettingBinding bind(View rootView) {
        View view;
        int id = R.id.Timer;
        MaterialCardView Timer = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
        if (Timer != null) {
            id = R.id.cardChangeTime;
            MaterialCardView cardChangeTime = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
            if (cardChangeTime != null) {
                id = R.id.cardOtherSetting;
                MaterialCardView cardOtherSetting = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
                if (cardOtherSetting != null) {
                    id = R.id.switchDayNight;
                    SwitchMaterial switchDayNight = (SwitchMaterial) ViewBindings.findChildViewById(rootView, id);
                    if (switchDayNight != null) {
                        id = R.id.switcherTimerOff;
                        SwitchMaterial switcherTimerOff = (SwitchMaterial) ViewBindings.findChildViewById(rootView, id);
                        if (switcherTimerOff != null) {
                            id = R.id.textView3;
                            TextView textView3 = (TextView) ViewBindings.findChildViewById(rootView, id);
                            if (textView3 != null) {
                                id = R.id.textViewNumberLed;
                                TextView textViewNumberLed = (TextView) ViewBindings.findChildViewById(rootView, id);
                                if (textViewNumberLed != null) {
                                    id = R.id.textViewTimeEffect;
                                    TextView textViewTimeEffect = (TextView) ViewBindings.findChildViewById(rootView, id);
                                    if (textViewTimeEffect != null) {
                                        id = R.id.textViewTimePalette;
                                        TextView textViewTimePalette = (TextView) ViewBindings.findChildViewById(rootView, id);
                                        if (textViewTimePalette != null) {
                                            id = R.id.textViewTimerOff;
                                            TextView textViewTimerOff = (TextView) ViewBindings.findChildViewById(rootView, id);
                                            if (textViewTimerOff != null) {
                                                id = R.id.textViewTitleChange;
                                                TextView textViewTitleChange = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                if (textViewTitleChange != null) {
                                                    id = R.id.textViewTitleOtherSetting;
                                                    TextView textViewTitleOtherSetting = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                    if (textViewTitleOtherSetting != null) {
                                                        id = R.id.textViewTitleTimer;
                                                        TextView textViewTitleTimer = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                        if (textViewTitleTimer != null && (view = ViewBindings.findChildViewById(rootView, (id = R.id.view))) != null) {
                                                            return new FragmentSettingBinding((ConstraintLayout) rootView, Timer, cardChangeTime, cardOtherSetting, switchDayNight, switcherTimerOff, textView3, textViewNumberLed, textViewTimeEffect, textViewTimePalette, textViewTimerOff, textViewTitleChange, textViewTitleOtherSetting, textViewTitleTimer, view);
                                                        }
                                                    }
                                                }
                                            }
                                        }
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
