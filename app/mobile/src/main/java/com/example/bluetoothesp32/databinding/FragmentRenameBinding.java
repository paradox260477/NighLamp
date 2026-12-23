package com.example.bluetoothesp32.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.bluetoothesp32.R;

public final class FragmentRenameBinding implements ViewBinding {
    public final Button buttonCancel;
    public final Button buttonOk;
    public final EditText editTextRenameDevice;
    private final ConstraintLayout rootView;
    public final TextView textViewTitle;

    private FragmentRenameBinding(ConstraintLayout rootView, Button buttonCancel, Button buttonOk, EditText editTextRenameDevice, TextView textViewTitle) {
        this.rootView = rootView;
        this.buttonCancel = buttonCancel;
        this.buttonOk = buttonOk;
        this.editTextRenameDevice = editTextRenameDevice;
        this.textViewTitle = textViewTitle;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    public static FragmentRenameBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FragmentRenameBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.fragment_rename, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static FragmentRenameBinding bind(View rootView) {
        int id = R.id.buttonCancel;
        Button buttonCancel = (Button) ViewBindings.findChildViewById(rootView, id);
        if (buttonCancel != null) {
            id = R.id.buttonOk;
            Button buttonOk = (Button) ViewBindings.findChildViewById(rootView, id);
            if (buttonOk != null) {
                id = R.id.editTextRenameDevice;
                EditText editTextRenameDevice = (EditText) ViewBindings.findChildViewById(rootView, id);
                if (editTextRenameDevice != null) {
                    id = R.id.textViewTitle;
                    TextView textViewTitle = (TextView) ViewBindings.findChildViewById(rootView, id);
                    if (textViewTitle != null) {
                        return new FragmentRenameBinding((ConstraintLayout) rootView, buttonCancel, buttonOk, editTextRenameDevice, textViewTitle);
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
