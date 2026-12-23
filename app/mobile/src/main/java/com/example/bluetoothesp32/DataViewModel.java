package com.example.bluetoothesp32;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class DataViewModel extends ViewModel {
    private final MutableLiveData<Event.DeviceList> deviceList = new MutableLiveData<>();
    private final MutableLiveData<Event.Dialog> dialog = new MutableLiveData<>();
    private final MutableLiveData<Event.CustomColor> customColor = new MutableLiveData<>();
    private final MutableLiveData<Event.SelectEffect> effect = new MutableLiveData<>();
    private final MutableLiveData<Event.SelectPalette> palette = new MutableLiveData<>();
    private final MutableLiveData<Event.Setting> setting = new MutableLiveData<>();
    private final MutableLiveData<Event.Theme> theme = new MutableLiveData<>();
    private final MutableLiveData<Event.GetJson> getJson = new MutableLiveData<>();

    public MutableLiveData<Event.DeviceList> getDeviceList() {
        return this.deviceList;
    }

    public MutableLiveData<Event.Dialog> getDialog() {
        return this.dialog;
    }

    public MutableLiveData<Event.CustomColor> getCustomColor() {
        return this.customColor;
    }

    public MutableLiveData<Event.SelectEffect> getEffect() {
        return this.effect;
    }

    public MutableLiveData<Event.SelectPalette> getPalette() {
        return this.palette;
    }

    public MutableLiveData<Event.Setting> getSetting() {
        return this.setting;
    }

    public MutableLiveData<Event.Theme> getTheme() {
        return this.theme;
    }

    public MutableLiveData<Event.GetJson> getGetJson() {
        return this.getJson;
    }

    public void getJsons(String json) {
        try {
            JSONObject jsonObj = new JSONObject(json);
            JSONArray colorArray = jsonObj.getJSONArray("colorArray");
            ArrayList<String> listColorArray = new ArrayList<>();
            for (int i = 0; i < colorArray.length(); i++) {
                listColorArray.add(colorArray.getString(i));
            }
            int power = jsonObj.getInt("p");
            int modeEffect = jsonObj.getInt("me");
            int modePalette = jsonObj.getInt("mp");
            int idEffect = jsonObj.getInt("ie");
            int idPalette = jsonObj.getInt("ip");
            int timeEffect = jsonObj.getInt("te");
            int timePalette = jsonObj.getInt("tp");
            int numberLed = jsonObj.getInt("nl");
            int timerOffValue = jsonObj.getInt("to");
            int switchTimerOnOff = jsonObj.getInt("sw");
            int brightness = jsonObj.getInt("b");
            int speedEffect = jsonObj.getInt("s");
            int scheduleEnabled = jsonObj.optInt("sch", 0);
            int scheduleOnValue = jsonObj.optInt("onm", 1080);
            int scheduleOffValue = jsonObj.optInt("offm", 1380);
            int imageViewToolbarPower = power == 1 ? R.drawable.button_on : R.drawable.button_off;
            int imageViewRepeatEffect = modeEffect == 1 ? R.drawable.repeat_on : R.drawable.repeat_off;
            int imageViewShuffleEffect = modeEffect == 2 ? R.drawable.shuffle_on : R.drawable.shuffle_off;
            int imageViewRepeatPalette = modePalette == 1 ? R.drawable.repeat_on : R.drawable.repeat_off;
            int imageViewShufflePalette = modePalette == 2 ? R.drawable.shuffle_on : R.drawable.shuffle_off;
            this.getJson.setValue(new Event.GetJson(listColorArray, modeEffect, modePalette, imageViewRepeatEffect, imageViewShuffleEffect, imageViewRepeatPalette, imageViewShufflePalette, imageViewToolbarPower, idEffect, idPalette, timeEffect, timePalette, numberLed, switchTimerOnOff, timerOffValue, brightness, speedEffect, power, scheduleEnabled, scheduleOnValue, scheduleOffValue));
            this.setting.setValue(new Event.Setting(0, timeEffect, timePalette, numberLed, timerOffValue, switchTimerOnOff, scheduleEnabled, scheduleOnValue, scheduleOffValue));
        } catch (JSONException e) {
            // A read can contain two merged state packets or a truncated one; drop it
            // instead of crashing the UI thread. The next state packet refreshes the UI.
            android.util.Log.e("MyTag", "Bad state json: " + e + " " + json);
        }
    }
}
