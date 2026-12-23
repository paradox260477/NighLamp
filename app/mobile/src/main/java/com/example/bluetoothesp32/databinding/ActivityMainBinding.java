package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import androidx.viewpager2.widget.ViewPager2;
import com.example.bluetoothesp32.R;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.tabs.TabLayout;

public final class ActivityMainBinding implements ViewBinding {
    public final MaterialCardView cardView2;
    public final MaterialCardView cardView3;
    public final ImageView imageViewRepeatEffect;
    public final ImageView imageViewRepeatPalette;
    public final ImageView imageViewShuffleEffect;
    public final ImageView imageViewShufflePalette;
    public final ImageView imageViewToolbarPower;
    private final ConstraintLayout rootView;
    public final SeekBar seekBarBrightness;
    public final SeekBar seekBarSpeed;
    public final TabLayout tabLayout;
    public final TextView textView1;
    public final TextView textView2;
    public final TextView textViewDevice;
    public final TextView textViewEffects;
    public final TextView textViewPalettes;
    public final Toolbar toolbar;
    public final ViewPager2 viewPager;

    private ActivityMainBinding(ConstraintLayout rootView, MaterialCardView cardView2, MaterialCardView cardView3, ImageView imageViewRepeatEffect, ImageView imageViewRepeatPalette, ImageView imageViewShuffleEffect, ImageView imageViewShufflePalette, ImageView imageViewToolbarPower, SeekBar seekBarBrightness, SeekBar seekBarSpeed, TabLayout tabLayout, TextView textView1, TextView textView2, TextView textViewDevice, TextView textViewEffects, TextView textViewPalettes, Toolbar toolbar, ViewPager2 viewPager) {
        this.rootView = rootView;
        this.cardView2 = cardView2;
        this.cardView3 = cardView3;
        this.imageViewRepeatEffect = imageViewRepeatEffect;
        this.imageViewRepeatPalette = imageViewRepeatPalette;
        this.imageViewShuffleEffect = imageViewShuffleEffect;
        this.imageViewShufflePalette = imageViewShufflePalette;
        this.imageViewToolbarPower = imageViewToolbarPower;
        this.seekBarBrightness = seekBarBrightness;
        this.seekBarSpeed = seekBarSpeed;
        this.tabLayout = tabLayout;
        this.textView1 = textView1;
        this.textView2 = textView2;
        this.textViewDevice = textViewDevice;
        this.textViewEffects = textViewEffects;
        this.textViewPalettes = textViewPalettes;
        this.toolbar = toolbar;
        this.viewPager = viewPager;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static ActivityMainBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ActivityMainBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.activity_main, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ActivityMainBinding bind(View rootView) {
        int id = R.id.cardView2;
        MaterialCardView cardView2 = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
        if (cardView2 != null) {
            id = R.id.cardView3;
            MaterialCardView cardView3 = (MaterialCardView) ViewBindings.findChildViewById(rootView, id);
            if (cardView3 != null) {
                id = R.id.imageViewRepeatEffect;
                ImageView imageViewRepeatEffect = (ImageView) ViewBindings.findChildViewById(rootView, id);
                if (imageViewRepeatEffect != null) {
                    id = R.id.imageViewRepeatPalette;
                    ImageView imageViewRepeatPalette = (ImageView) ViewBindings.findChildViewById(rootView, id);
                    if (imageViewRepeatPalette != null) {
                        id = R.id.imageViewShuffleEffect;
                        ImageView imageViewShuffleEffect = (ImageView) ViewBindings.findChildViewById(rootView, id);
                        if (imageViewShuffleEffect != null) {
                            id = R.id.imageViewShufflePalette;
                            ImageView imageViewShufflePalette = (ImageView) ViewBindings.findChildViewById(rootView, id);
                            if (imageViewShufflePalette != null) {
                                id = R.id.imageViewToolbarPower;
                                ImageView imageViewToolbarPower = (ImageView) ViewBindings.findChildViewById(rootView, id);
                                if (imageViewToolbarPower != null) {
                                    id = R.id.seekBarBrightness;
                                    SeekBar seekBarBrightness = (SeekBar) ViewBindings.findChildViewById(rootView, id);
                                    if (seekBarBrightness != null) {
                                        id = R.id.seekBarSpeed;
                                        SeekBar seekBarSpeed = (SeekBar) ViewBindings.findChildViewById(rootView, id);
                                        if (seekBarSpeed != null) {
                                            id = R.id.tabLayout;
                                            TabLayout tabLayout = (TabLayout) ViewBindings.findChildViewById(rootView, id);
                                            if (tabLayout != null) {
                                                id = R.id.textView1;
                                                TextView textView1 = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                if (textView1 != null) {
                                                    id = R.id.textView2;
                                                    TextView textView2 = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                    if (textView2 != null) {
                                                        id = R.id.textViewDevice;
                                                        TextView textViewDevice = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                        if (textViewDevice != null) {
                                                            id = R.id.textViewEffects;
                                                            TextView textViewEffects = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                            if (textViewEffects != null) {
                                                                id = R.id.textViewPalettes;
                                                                TextView textViewPalettes = (TextView) ViewBindings.findChildViewById(rootView, id);
                                                                if (textViewPalettes != null) {
                                                                    id = R.id.toolbar;
                                                                    Toolbar toolbar = (Toolbar) ViewBindings.findChildViewById(rootView, id);
                                                                    if (toolbar != null) {
                                                                        id = R.id.viewPager;
                                                                        ViewPager2 viewPager = (ViewPager2) ViewBindings.findChildViewById(rootView, id);
                                                                        if (viewPager != null) {
                                                                            return new ActivityMainBinding((ConstraintLayout) rootView, cardView2, cardView3, imageViewRepeatEffect, imageViewRepeatPalette, imageViewShuffleEffect, imageViewShufflePalette, imageViewToolbarPower, seekBarBrightness, seekBarSpeed, tabLayout, textView1, textView2, textViewDevice, textViewEffects, textViewPalettes, toolbar, viewPager);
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
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
