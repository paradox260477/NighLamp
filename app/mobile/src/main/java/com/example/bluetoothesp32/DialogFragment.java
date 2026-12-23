package com.example.bluetoothesp32;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.skydoves.colorpickerview.ColorEnvelope;
import com.skydoves.colorpickerview.ColorPickerView;
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener;
import com.skydoves.colorpickerview.preference.ColorPickerPreferenceManager;
import com.skydoves.colorpickerview.sliders.BrightnessSlideBar;
import java.util.ArrayList;
import java.util.Locale;

public class DialogFragment extends androidx.fragment.app.DialogFragment implements View.OnClickListener {
    private static final String PREF_THEME = "prefTheme";
    private static final String PREF_SETTING = "prefSetting";

    private BrightnessSlideBar brightnessSlide;
    private Button buttonCancel;
    private Button buttonOk;
    private boolean changeTheme;
    private int colorId;
    private ColorPickerView colorPickerView;
    private ArrayList<Event.Data> deviceList;
    private EditText editTextRenameDevice;
    private SharedPreferences.Editor editor;
    private EditText inputTextNumberLed;
    private String macDevice;
    private String nameDevice;
    private int numberLed;
    private NumberPicker numberPickerHour;
    private NumberPicker numberPickerMinute;
    private Runnable runnable;
    private SharedPreferences sharedPreferences;
    private SwitchMaterial switchDayNight;
    private int switchTimerOnOff;
    private SwitchMaterial switcherTimerOff;
    private SwitchMaterial switcherSchedule;
    private int scheduleEnabled;
    private int scheduleOnValue = 1080;
    private int scheduleOffValue = 1380;
    private TextView textViewScheduleOn;
    private TextView textViewScheduleOff;
    private TextView textViewDialog;
    private TextView textViewNumberLed;
    private TextView textViewTimeEffect;
    private TextView textViewTimePalette;
    private TextView textViewTimerOff;
    private int timeEffect;
    private int timePalette;
    private int timerOffValue;
    private View view;
    private Handler myHandler = new Handler(Looper.getMainLooper());
    private String typeDialog = "";
    private String color = "";

    private DataViewModel getDataViewModel() {
        return new ViewModelProvider(requireActivity()).get(DataViewModel.class);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.sharedPreferences = requireActivity().getSharedPreferences(PREF_SETTING, 0);
        this.editor = this.sharedPreferences.edit();
        getDataViewModel().getDialog().observe(requireActivity(), dialog -> {
            this.deviceList = dialog.getDeviceList();
            this.typeDialog = dialog.getTypePage();
        });
        getDataViewModel().getDeviceList().observe(requireActivity(), deviceList -> {
            this.nameDevice = deviceList.getNameDevice();
            this.macDevice = deviceList.getMacDevice();
        });
        getDataViewModel().getCustomColor().observe(requireActivity(), customColor -> {
            this.color = customColor.getColorEvent();
            this.colorId = customColor.getColorID();
        });
        // A freshly created dialog has no state of its own: seed the fields from the
        // last known device state so that e.g. changing one value does not put zeros
        // into the Setting event for all the others.
        Event.Setting latest = getDataViewModel().getSetting().getValue();
        if (latest != null) {
            this.timeEffect = latest.getTimeEffect();
            this.timePalette = latest.getTimePalette();
            this.numberLed = latest.getNumberLed();
            this.timerOffValue = latest.getTimerOffValue();
            this.switchTimerOnOff = latest.getSwitchTimerOnOff();
            this.scheduleEnabled = latest.getScheduleEnabled();
            this.scheduleOnValue = latest.getScheduleOnValue();
            this.scheduleOffValue = latest.getScheduleOffValue();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        switch (this.typeDialog) {
            case "device": {
                View view = inflater.inflate(R.layout.fragment_recycler_device, container, false);
                this.view = view;
                RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
                recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false));
                RecyclerViewAdapter adapter = new RecyclerViewAdapter();
                recyclerView.setAdapter(adapter);
                adapter.addItems(this.typeDialog, this.deviceList, null, getDataViewModel());
                break;
            }
            case "setNumberLed":
                this.view = inflater.inflate(R.layout.fragment_other_setting, container, false);
                getDataViewModel().getSetting().observe(this, setting -> {
                    this.numberLed = setting.getNumberLed();
                    setView(this.view, getString(R.string.numLeds), -1);
                });
                break;
            case "splash": {
                View view = inflater.inflate(R.layout.fragment_splash, container, false);
                this.view = view;
                ImageView imageView = view.findViewById(R.id.imageView);
                TextView textView = view.findViewById(R.id.textView);
                Glide.with(this).asGif().load(R.drawable.splash).into(imageView);
                this.myHandler.postDelayed(() -> textView.setText("Подключаемся"), 300L);
                this.runnable = () -> textView.setText("Ошибка подключения! Проверьте устройство или выберите другое.");
                this.myHandler.postDelayed(this.runnable, 11000L);
                closeDialog(this.typeDialog);
                break;
            }
            case "changeVersion": {
                View view = inflater.inflate(R.layout.fragment_text, container, false);
                this.view = view;
                this.buttonOk = view.findViewById(R.id.buttonOk);
                TextView textView = view.findViewById(R.id.textView);
                TextView textViewTitle = view.findViewById(R.id.textViewTitle);
                this.buttonOk.setOnClickListener(this);
                textViewTitle.setText(getString(R.string.textChangeVersion));
                textView.setText(getString(R.string.startText));
                closeDialog(this.typeDialog);
                break;
            }
            case "renameDevice":
                this.view = inflater.inflate(R.layout.fragment_rename, container, false);
                this.buttonCancel = this.view.findViewById(R.id.buttonCancel);
                this.buttonOk = this.view.findViewById(R.id.buttonOk);
                this.editTextRenameDevice = this.view.findViewById(R.id.editTextRenameDevice);
                this.editTextRenameDevice.setText(this.nameDevice);
                this.buttonCancel.setOnClickListener(this);
                this.buttonOk.setOnClickListener(this);
                break;
            case "setTimerOff":
                this.view = inflater.inflate(R.layout.fragment_time_picker_dialog, container, false);
                getDataViewModel().getSetting().observe(this, setting -> setView(this.view, getString(R.string.timeOff), setting.getTimerOffValue()));
                break;
            case "about": {
                View view = inflater.inflate(R.layout.fragment_text, container, false);
                this.view = view;
                TextView textView = view.findViewById(R.id.textView);
                TextView textViewTitle = view.findViewById(R.id.textViewTitle);
                this.buttonOk = view.findViewById(R.id.buttonOk);
                textViewTitle.setText("О программе");
                this.buttonOk.setOnClickListener(this);
                if (textView != null) {
                    textView.setText(getString(R.string.about));
                }
                break;
            }
            case "setTimeEffect":
                this.view = inflater.inflate(R.layout.fragment_time_picker_dialog, container, false);
                getDataViewModel().getSetting().observe(this, setting -> setView(this.view, getString(R.string.timeChangeEffect), setting.getTimeEffect()));
                break;
            case "setTimePalette":
                this.view = inflater.inflate(R.layout.fragment_time_picker_dialog, container, false);
                getDataViewModel().getSetting().observe(this, setting -> setView(this.view, getString(R.string.timeChangePalette), setting.getTimePalette()));
                break;
            case "setScheduleOn":
                this.view = inflater.inflate(R.layout.fragment_time_picker_dialog, container, false);
                getDataViewModel().getSetting().observe(this, setting -> setView(this.view, "Включение по времени", setting.getScheduleOnValue(), true));
                break;
            case "setScheduleOff":
                this.view = inflater.inflate(R.layout.fragment_time_picker_dialog, container, false);
                getDataViewModel().getSetting().observe(this, setting -> setView(this.view, "Выключение по времени", setting.getScheduleOffValue(), true));
                break;
            case "setting":
                this.view = inflater.inflate(R.layout.fragment_setting, container, false);
                this.textViewNumberLed = this.view.findViewById(R.id.textViewNumberLed);
                this.textViewTimeEffect = this.view.findViewById(R.id.textViewTimeEffect);
                this.textViewTimePalette = this.view.findViewById(R.id.textViewTimePalette);
                this.textViewTimerOff = this.view.findViewById(R.id.textViewTimerOff);
                this.switcherTimerOff = this.view.findViewById(R.id.switcherTimerOff);
                this.switchDayNight = this.view.findViewById(R.id.switchDayNight);
                this.textViewScheduleOn = this.view.findViewById(R.id.textViewScheduleOn);
                this.textViewScheduleOff = this.view.findViewById(R.id.textViewScheduleOff);
                this.switcherSchedule = this.view.findViewById(R.id.switcherSchedule);
                this.textViewNumberLed.setOnClickListener(this);
                this.textViewTimeEffect.setOnClickListener(this);
                this.textViewTimePalette.setOnClickListener(this);
                this.textViewTimerOff.setOnClickListener(this);
                this.switcherTimerOff.setOnClickListener(this);
                this.textViewScheduleOn.setOnClickListener(this);
                this.textViewScheduleOff.setOnClickListener(this);
                this.switcherSchedule.setOnClickListener(this);
                this.switchDayNight.setOnClickListener(this);
                this.changeTheme = this.sharedPreferences.getBoolean(PREF_THEME, false);
                this.switchDayNight.setChecked(this.changeTheme);
                getDataViewModel().getSetting().observe(getViewLifecycleOwner(), setting -> {
                    this.timeEffect = setting.getTimeEffect();
                    this.timePalette = setting.getTimePalette();
                    this.numberLed = setting.getNumberLed();
                    this.timerOffValue = setting.getTimerOffValue();
                    this.switchTimerOnOff = setting.getSwitchTimerOnOff();
                    this.scheduleEnabled = setting.getScheduleEnabled();
                    this.scheduleOnValue = setting.getScheduleOnValue();
                    this.scheduleOffValue = setting.getScheduleOffValue();
                    this.textViewTimeEffect.setText(getString(R.string.settingTimeChangeEffect) + (this.timeEffect / 60) + "ч " + (this.timeEffect % 60) + "м ");
                    this.textViewTimePalette.setText(getString(R.string.settingTimeChangePalette) + (this.timePalette / 60) + "ч " + (this.timePalette % 60) + 'м');
                    this.textViewNumberLed.setText(getString(R.string.settingNumLeds) + this.numberLed);
                    this.textViewTimerOff.setText(getString(R.string.settingTimeOtt) + (this.timerOffValue / 60) + "ч " + (this.timerOffValue % 60) + 'м');
                    this.switcherTimerOff.setChecked(this.switchTimerOnOff == 1);
                    this.textViewScheduleOn.setText("Включение: " + formatClock(this.scheduleOnValue));
                    this.textViewScheduleOff.setText("Выключение: " + formatClock(this.scheduleOffValue));
                    this.switcherSchedule.setChecked(this.scheduleEnabled == 1);
                });
                break;
            case "setSelectColor":
                this.view = inflater.inflate(R.layout.fragment_color_picker_dialog, container, false);
                setViewPicker(this.view, getString(R.string.selectColor));
                break;
        }
        return this.view;
    }

    private String formatClock(int minutes) {
        int value = Math.max(0, Math.min(1439, minutes));
        return String.format(Locale.ROOT, "%02d:%02d", value / 60, value % 60);
    }

    private void setView(View view, String text, int time) {
        setView(view, text, time, false);
    }

    private void setView(View view, String text, int time, boolean clockMode) {
        this.textViewDialog = view.findViewById(R.id.textViewDialog);
        this.buttonOk = view.findViewById(R.id.buttonOk);
        this.buttonCancel = view.findViewById(R.id.buttonCancel);
        this.buttonOk.setOnClickListener(this);
        this.buttonCancel.setOnClickListener(this);
        if (time > -1) {
            this.numberPickerHour = view.findViewById(R.id.numberPickerHour);
            this.numberPickerMinute = view.findViewById(R.id.numberPickerMinute);
            this.numberPickerHour.setMinValue(0);
            this.numberPickerHour.setMaxValue(23);
            this.numberPickerHour.setWrapSelectorWheel(false);
            this.numberPickerMinute.setMinValue(clockMode ? 0 : 1);
            this.numberPickerMinute.setMaxValue(59);
            this.numberPickerMinute.setWrapSelectorWheel(false);
            this.textViewDialog.setText(text);
            int hours = clockMode ? time / 60 : (time >= 59 ? time / 60 : 0);
            int minutes = time % 60;
            this.numberPickerHour.setValue(hours);
            this.numberPickerMinute.setValue(minutes);
        } else {
            this.textViewDialog.setText(text);
            this.inputTextNumberLed = view.findViewById(R.id.inputTextNumberLed);
            this.inputTextNumberLed.setText(String.valueOf(this.numberLed));
            this.inputTextNumberLed.setTransformationMethod(null);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Dialog dialog = getDialog();
        if (dialog == null) {
            return;
        }
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = -1;
        params.height = -2;
        window.setAttributes(params);
        window.setBackgroundDrawableResource(android.R.color.transparent);
    }

    private void setViewPicker(View v, String text) {
        TextView textView = v.findViewById(R.id.textViewDialog);
        this.textViewDialog = textView;
        if (textView != null) {
            textView.setText(text);
        }
        this.colorPickerView = v.findViewById(R.id.colorPickerView);
        this.brightnessSlide = v.findViewById(R.id.brightnessSlide);
        this.colorPickerView.attachBrightnessSlider(this.brightnessSlide);
        this.colorPickerView.setPreferenceName("MyColorPicker");
        ColorPickerPreferenceManager manager = ColorPickerPreferenceManager.getInstance(getActivity());
        // The library restores its saved colour only when the preference name is set
        // during inflation, so start the picker explicitly from the colour of the card
        // being edited. Without this, pressing OK without moving would overwrite the
        // card with the picker's centre colour.
        final int initialColor = Color.parseColor(this.color);
        manager.setColor("MyColorPicker", initialColor);
        this.colorPickerView.post(() -> {
            try {
                this.colorPickerView.selectByHsvColor(initialColor);
            } catch (Exception e) {
                Log.d("MyTag", "selectByHsvColor: " + e);
            }
        });
        this.buttonOk = v.findViewById(R.id.buttonOk);
        this.buttonCancel = v.findViewById(R.id.buttonCancel);
        this.buttonOk.setOnClickListener(this);
        this.buttonCancel.setOnClickListener(this);
        this.colorPickerView.setColorListener(new ColorEnvelopeListener() {
            @Override
            public void onColorSelected(ColorEnvelope envelope, boolean fromUser) {
                DialogFragment.this.color = '#' + envelope.getHexCode();
                manager.setColor("MyColorPicker", Color.parseColor(DialogFragment.this.color));
                getDataViewModel().getCustomColor().setValue(new Event.CustomColor(DialogFragment.this.colorId, DialogFragment.this.color, 2));
            }
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.textViewNumberLed) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("numberLed", null, getDataViewModel()));
            return;
        }
        if (id == R.id.textViewTimeEffect) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("timeEffect", null, getDataViewModel()));
            return;
        }
        if (id == R.id.textViewTimePalette) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("timePalette", null, getDataViewModel()));
            return;
        }
        if (id == R.id.textViewTimerOff) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("timerOff", null, getDataViewModel()));
            return;
        }
        if (id == R.id.textViewScheduleOn) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("scheduleOn", null, getDataViewModel()));
            return;
        }
        if (id == R.id.textViewScheduleOff) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("scheduleOff", null, getDataViewModel()));
            return;
        }
        if (id == R.id.switcherTimerOff) {
            this.switchTimerOnOff = this.switcherTimerOff.isChecked() ? 1 : 0;
            getDataViewModel().getSetting().setValue(new Event.Setting(5, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
            return;
        }
        if (id == R.id.switcherSchedule) {
            this.scheduleEnabled = this.switcherSchedule.isChecked() ? 1 : 0;
            getDataViewModel().getSetting().setValue(new Event.Setting(8, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
            return;
        }
        if (id == R.id.switchDayNight) {
            this.switchDayNight.setChecked(this.changeTheme);
            this.changeTheme = !this.changeTheme;
            this.editor.putBoolean(PREF_THEME, this.changeTheme).apply();
            getDataViewModel().getTheme().setValue(new Event.Theme(this.changeTheme));
            return;
        }
        if (id == R.id.buttonCancel) {
            dismiss();
            return;
        }
        if (id != R.id.buttonOk) {
            return;
        }
        switch (this.typeDialog) {
            case "setNumberLed": {
                int value = Integer.parseInt(this.inputTextNumberLed.getText().toString());
                this.numberLed = value;
                if (value < 1 || value > 512) {
                    Toast.makeText(getContext(), "Ошибка! Введите число от 1 до 512", Toast.LENGTH_SHORT).show();
                } else {
                    getDataViewModel().getSetting().setValue(new Event.Setting(3, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
                }
                break;
            }
            case "changeVersion":
                getDataViewModel().getDialog().setValue(new Event.Dialog("okChange", null, getDataViewModel()));
                break;
            case "renameDevice": {
                String name = this.editTextRenameDevice.getText().toString();
                getDataViewModel().getDeviceList().setValue(new Event.DeviceList("renameDeviceComplete", this.macDevice, name, this.deviceList));
                break;
            }
            case "setTimerOff":
                this.timerOffValue = this.numberPickerHour.getValue() * 60 + this.numberPickerMinute.getValue();
                getDataViewModel().getSetting().setValue(new Event.Setting(4, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
                break;
            case "setScheduleOn":
                this.scheduleOnValue = this.numberPickerHour.getValue() * 60 + this.numberPickerMinute.getValue();
                getDataViewModel().getSetting().setValue(new Event.Setting(6, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
                break;
            case "setScheduleOff":
                this.scheduleOffValue = this.numberPickerHour.getValue() * 60 + this.numberPickerMinute.getValue();
                getDataViewModel().getSetting().setValue(new Event.Setting(7, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
                break;
            case "about":
                break;
            case "setTimeEffect":
                this.timeEffect = this.numberPickerHour.getValue() * 60 + this.numberPickerMinute.getValue();
                Log.d("MyTag", String.valueOf(this.timeEffect));
                getDataViewModel().getSetting().setValue(new Event.Setting(1, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
                break;
            case "setTimePalette":
                this.timePalette = this.numberPickerHour.getValue() * 60 + this.numberPickerMinute.getValue();
                getDataViewModel().getSetting().setValue(new Event.Setting(2, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
                break;
            case "setSelectColor":
                getDataViewModel().getCustomColor().setValue(new Event.CustomColor(this.colorId, this.color, 3));
                break;
        }
        dismiss();
    }

    private void closeDialog(final String typeDialog) {
        View view = this.view;
        if (view != null) {
            view.setFocusableInTouchMode(true);
            view.requestFocus();
            view.setOnKeyListener((v, keyCode, event) -> {
                if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_BACK) {
                    if ("changeVersion".equals(typeDialog)) {
                        getDataViewModel().getDialog().setValue(new Event.Dialog("okChange", null, getDataViewModel()));
                    }
                    dismiss();
                    return true;
                }
                return false;
            });
        }
    }
}
