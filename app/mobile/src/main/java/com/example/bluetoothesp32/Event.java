package com.example.bluetoothesp32;

import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import kotlin.jvm.internal.Intrinsics;

public final class Event {

    public static final class Data {
        private final String macAddressDevice;
        private final String nameDevice;

        public Data(String nameDevice, String macAddressDevice) {
            Intrinsics.checkNotNullParameter(nameDevice, "nameDevice");
            Intrinsics.checkNotNullParameter(macAddressDevice, "macAddressDevice");
            this.nameDevice = nameDevice;
            this.macAddressDevice = macAddressDevice;
        }

        public final String getNameDevice() {
            return this.nameDevice;
        }

        public final String getMacAddressDevice() {
            return this.macAddressDevice;
        }
    }

    public static final class DeviceList {
        private String commands;
        private ArrayList<Data> deviceList;
        private String macDevice;
        private String nameDevice;

        public DeviceList(String commands, String macDevice, String nameDevice, ArrayList<Data> deviceList) {
            Intrinsics.checkNotNullParameter(commands, "commands");
            Intrinsics.checkNotNullParameter(macDevice, "macDevice");
            Intrinsics.checkNotNullParameter(nameDevice, "nameDevice");
            Intrinsics.checkNotNullParameter(deviceList, "deviceList");
            this.commands = commands;
            this.macDevice = macDevice;
            this.nameDevice = nameDevice;
            this.deviceList = deviceList;
        }

        public final String getCommands() {
            return this.commands;
        }

        public final void setCommands(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.commands = str;
        }

        public final String getMacDevice() {
            return this.macDevice;
        }

        public final void setMacDevice(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.macDevice = str;
        }

        public final String getNameDevice() {
            return this.nameDevice;
        }

        public final void setNameDevice(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.nameDevice = str;
        }

        public final ArrayList<Data> getDeviceList() {
            return this.deviceList;
        }

        public final void setDeviceList(ArrayList<Data> arrayList) {
            Intrinsics.checkNotNullParameter(arrayList, "<set-?>");
            this.deviceList = arrayList;
        }
    }

    public static final class Dialog {
        private ViewModel dataViewModel;
        private ArrayList<Data> deviceList;
        private String typePage;

        public Dialog(String typePage, ArrayList<Data> arrayList, ViewModel dataViewModel) {
            Intrinsics.checkNotNullParameter(typePage, "typePage");
            Intrinsics.checkNotNullParameter(dataViewModel, "dataViewModel");
            this.typePage = typePage;
            this.deviceList = arrayList;
            this.dataViewModel = dataViewModel;
        }

        public final String getTypePage() {
            return this.typePage;
        }

        public final void setTypePage(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.typePage = str;
        }

        public final ArrayList<Data> getDeviceList() {
            return this.deviceList;
        }

        public final void setDeviceList(ArrayList<Data> arrayList) {
            this.deviceList = arrayList;
        }

        public final ViewModel getDataViewModel() {
            return this.dataViewModel;
        }

        public final void setDataViewModel(ViewModel viewModel) {
            Intrinsics.checkNotNullParameter(viewModel, "<set-?>");
            this.dataViewModel = viewModel;
        }
    }

    public static final class Setting {
        private int flagTime;
        private int numberLed;
        private int scheduleEnabled;
        private int scheduleOffValue;
        private int scheduleOnValue;
        private int switchTimerOnOff;
        private int timeEffect;
        private int timePalette;
        private int timerOffValue;

        public Setting(int flagTime, int timeEffect, int timePalette, int numberLed, int timerOffValue, int switchTimerOnOff) {
            this(flagTime, timeEffect, timePalette, numberLed, timerOffValue, switchTimerOnOff, 0, 1080, 1380);
        }

        public Setting(int flagTime, int timeEffect, int timePalette, int numberLed, int timerOffValue, int switchTimerOnOff, int scheduleEnabled, int scheduleOnValue, int scheduleOffValue) {
            this.flagTime = flagTime;
            this.timeEffect = timeEffect;
            this.timePalette = timePalette;
            this.numberLed = numberLed;
            this.timerOffValue = timerOffValue;
            this.switchTimerOnOff = switchTimerOnOff;
            this.scheduleEnabled = scheduleEnabled;
            this.scheduleOnValue = scheduleOnValue;
            this.scheduleOffValue = scheduleOffValue;
        }

        public final int getScheduleEnabled() {
            return this.scheduleEnabled;
        }

        public final void setScheduleEnabled(int i) {
            this.scheduleEnabled = i;
        }

        public final int getScheduleOnValue() {
            return this.scheduleOnValue;
        }

        public final void setScheduleOnValue(int i) {
            this.scheduleOnValue = i;
        }

        public final int getScheduleOffValue() {
            return this.scheduleOffValue;
        }

        public final void setScheduleOffValue(int i) {
            this.scheduleOffValue = i;
        }

        public final int getFlagTime() {
            return this.flagTime;
        }

        public final void setFlagTime(int i) {
            this.flagTime = i;
        }

        public final int getTimeEffect() {
            return this.timeEffect;
        }

        public final void setTimeEffect(int i) {
            this.timeEffect = i;
        }

        public final int getTimePalette() {
            return this.timePalette;
        }

        public final void setTimePalette(int i) {
            this.timePalette = i;
        }

        public final int getNumberLed() {
            return this.numberLed;
        }

        public final void setNumberLed(int i) {
            this.numberLed = i;
        }

        public final int getTimerOffValue() {
            return this.timerOffValue;
        }

        public final void setTimerOffValue(int i) {
            this.timerOffValue = i;
        }

        public final int getSwitchTimerOnOff() {
            return this.switchTimerOnOff;
        }

        public final void setSwitchTimerOnOff(int i) {
            this.switchTimerOnOff = i;
        }
    }

    public static final class CustomColor {
        private String colorEvent;
        private int colorID;
        private int flag;

        public CustomColor(int colorID, String colorEvent, int flag) {
            Intrinsics.checkNotNullParameter(colorEvent, "colorEvent");
            this.colorID = colorID;
            this.colorEvent = colorEvent;
            this.flag = flag;
        }

        public final String getColorEvent() {
            return this.colorEvent;
        }

        public final int getColorID() {
            return this.colorID;
        }

        public final int getFlag() {
            return this.flag;
        }

        public final void setColorEvent(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.colorEvent = str;
        }

        public final void setColorID(int i) {
            this.colorID = i;
        }

        public final void setFlag(int i) {
            this.flag = i;
        }
    }

    public static final class SelectEffect {
        private int idEffect;

        public SelectEffect(int idEffect) {
            this.idEffect = idEffect;
        }

        public final int getIdEffect() {
            return this.idEffect;
        }

        public final void setIdEffect(int i) {
            this.idEffect = i;
        }
    }

    public static final class SelectPalette {
        private int idPalette;

        public SelectPalette(int idPalette) {
            this.idPalette = idPalette;
        }

        public final int getIdPalette() {
            return this.idPalette;
        }

        public final void setIdPalette(int i) {
            this.idPalette = i;
        }
    }

    public static final class Theme {
        private boolean changeTheme;

        public Theme(boolean changeTheme) {
            this.changeTheme = changeTheme;
        }

        public final boolean getChangeTheme() {
            return this.changeTheme;
        }

        public final void setChangeTheme(boolean z) {
            this.changeTheme = z;
        }
    }

    public static final class GetJson {
        private int brightness;
        private int idEffect;
        private int idPalette;
        private int imageViewRepeatEffect;
        private int imageViewRepeatPalette;
        private int imageViewShuffleEffect;
        private int imageViewShufflePalette;
        private int imageViewToolbarPower;
        private ArrayList<String> listColorArray;
        private int modeEffect;
        private int modePalette;
        private int numberLed;
        private int power;
        private int scheduleEnabled;
        private int scheduleOffValue;
        private int scheduleOnValue;
        private int speedEffect;
        private int switchTimerOnOff;
        private int timeEffect;
        private int timePalette;
        private int timerOffValue;

        public GetJson(ArrayList<String> listColorArray, int modeEffect, int modePalette, int imageViewRepeatEffect, int imageViewShuffleEffect, int imageViewRepeatPalette, int imageViewShufflePalette, int imageViewToolbarPower, int idEffect, int idPalette, int timeEffect, int timePalette, int numberLed, int switchTimerOnOff, int timerOffValue, int brightness, int speedEffect, int power, int scheduleEnabled, int scheduleOnValue, int scheduleOffValue) {
            Intrinsics.checkNotNullParameter(listColorArray, "listColorArray");
            this.listColorArray = listColorArray;
            this.modeEffect = modeEffect;
            this.modePalette = modePalette;
            this.imageViewRepeatEffect = imageViewRepeatEffect;
            this.imageViewShuffleEffect = imageViewShuffleEffect;
            this.imageViewRepeatPalette = imageViewRepeatPalette;
            this.imageViewShufflePalette = imageViewShufflePalette;
            this.imageViewToolbarPower = imageViewToolbarPower;
            this.idEffect = idEffect;
            this.idPalette = idPalette;
            this.timeEffect = timeEffect;
            this.timePalette = timePalette;
            this.numberLed = numberLed;
            this.switchTimerOnOff = switchTimerOnOff;
            this.timerOffValue = timerOffValue;
            this.brightness = brightness;
            this.speedEffect = speedEffect;
            this.power = power;
            this.scheduleEnabled = scheduleEnabled;
            this.scheduleOnValue = scheduleOnValue;
            this.scheduleOffValue = scheduleOffValue;
        }

        public final int getScheduleEnabled() {
            return this.scheduleEnabled;
        }

        public final void setScheduleEnabled(int i) {
            this.scheduleEnabled = i;
        }

        public final int getScheduleOnValue() {
            return this.scheduleOnValue;
        }

        public final void setScheduleOnValue(int i) {
            this.scheduleOnValue = i;
        }

        public final int getScheduleOffValue() {
            return this.scheduleOffValue;
        }

        public final void setScheduleOffValue(int i) {
            this.scheduleOffValue = i;
        }

        public final ArrayList<String> getListColorArray() {
            return this.listColorArray;
        }

        public final void setListColorArray(ArrayList<String> arrayList) {
            Intrinsics.checkNotNullParameter(arrayList, "<set-?>");
            this.listColorArray = arrayList;
        }

        public final int getModeEffect() {
            return this.modeEffect;
        }

        public final void setModeEffect(int i) {
            this.modeEffect = i;
        }

        public final int getModePalette() {
            return this.modePalette;
        }

        public final void setModePalette(int i) {
            this.modePalette = i;
        }

        public final int getImageViewRepeatEffect() {
            return this.imageViewRepeatEffect;
        }

        public final void setImageViewRepeatEffect(int i) {
            this.imageViewRepeatEffect = i;
        }

        public final int getImageViewShuffleEffect() {
            return this.imageViewShuffleEffect;
        }

        public final void setImageViewShuffleEffect(int i) {
            this.imageViewShuffleEffect = i;
        }

        public final int getImageViewRepeatPalette() {
            return this.imageViewRepeatPalette;
        }

        public final void setImageViewRepeatPalette(int i) {
            this.imageViewRepeatPalette = i;
        }

        public final int getImageViewShufflePalette() {
            return this.imageViewShufflePalette;
        }

        public final void setImageViewShufflePalette(int i) {
            this.imageViewShufflePalette = i;
        }

        public final int getImageViewToolbarPower() {
            return this.imageViewToolbarPower;
        }

        public final void setImageViewToolbarPower(int i) {
            this.imageViewToolbarPower = i;
        }

        public final int getIdEffect() {
            return this.idEffect;
        }

        public final void setIdEffect(int i) {
            this.idEffect = i;
        }

        public final int getIdPalette() {
            return this.idPalette;
        }

        public final void setIdPalette(int i) {
            this.idPalette = i;
        }

        public final int getTimeEffect() {
            return this.timeEffect;
        }

        public final void setTimeEffect(int i) {
            this.timeEffect = i;
        }

        public final int getTimePalette() {
            return this.timePalette;
        }

        public final void setTimePalette(int i) {
            this.timePalette = i;
        }

        public final int getNumberLed() {
            return this.numberLed;
        }

        public final void setNumberLed(int i) {
            this.numberLed = i;
        }

        public final int getSwitchTimerOnOff() {
            return this.switchTimerOnOff;
        }

        public final void setSwitchTimerOnOff(int i) {
            this.switchTimerOnOff = i;
        }

        public final int getTimerOffValue() {
            return this.timerOffValue;
        }

        public final void setTimerOffValue(int i) {
            this.timerOffValue = i;
        }

        public final int getBrightness() {
            return this.brightness;
        }

        public final void setBrightness(int i) {
            this.brightness = i;
        }

        public final int getSpeedEffect() {
            return this.speedEffect;
        }

        public final void setSpeedEffect(int i) {
            this.speedEffect = i;
        }

        public final int getPower() {
            return this.power;
        }

        public final void setPower(int i) {
            this.power = i;
        }
    }

    public static final class Lists {
        private String[] gradients = {"Sunset_Real_gp", "es_rivendell_15_gp", "es_ocean_breeze_036_gp", "rgi_15_gp", "retro2_16_gp", "Analogous_1_gp", "es_pinksplash_08_gp", "Coral_reef_gp", "gr17_hult", "es_pinksplash_07_gp", "es_vintage_01_gp", "departure_gp", "es_landscape_64_gp", "es_landscape_33_gp", "rainbowsherbet_gp", "gr65_hult_gp", "gr64_hult_gp", "GMT_drywet_gp", "ib_jul01_gp", "es_vintage_57_gp", "ib15_gp", "Fuschia_7_gp", "es_emerald_dragon_08_gp", "lava_gp", "fire_gp", "Colorfull_gp", "Magenta_Evening_gp", "Pink_Purple_gp", "es_autumn_19_gp", "BlacK_Blue_Magenta_White_gp", "BlacK_Magenta_Red_gp", "BlacK_Red_Magenta_Yellow_gp", "Blue_Cyan_Yellow_gp", "jet_gp", "prism_gp", "ramp_gp", "rainbow_gp", "terrain_gp", "Fire_2_gp", "es_pinksplash_05_gp", "ofaurora3_gp", "zurzach_1", "aips0", "i8_gp", "He_Said_IMA_gp"};
        private String[] effects = {"1.Эффект 1", "2.Эффект 2", "3.Эффект 3", "4.Эффект 4", "5.Эффект 5", "6.Эффект 6", "7.Эффект 7", "8.Эффект 8", "9.Эффект 9", "10.Эффект 10", "11.Эффект 11", "12.Эффект 12", "13.Эффект 13", "14.Эффект 14", "15.Эффект 15", "16.Эффект 16", "17.Эффект 17", "18.Эффект 18", "19.Эффект 19", "20.Эффект 20", "21.Эффект 21", "22.Эффект 22", "23.Эффект 23", "24.Эффект 24", "25.Эффект 25", "26.Эффект 26", "27.Эффект 27", "28.Эффект 28", "29.Эффект 29", "30.Эффект 30", "31.Эффект 31", "32.Эффект 32", "33.Эффект 33", "34.Эффект 34", "35.Эффект 35", "36.Эффект 36", "37.Эффект 37", "38.Эффект 38", "39.Эффект 39", "40.Эффект 40", "41.Эффект 41", "42.Эффект 42", "43.Эффект 43", "44.Эффект 44", "45.Эффект 45", "46.Эффект 46", "47.Эффект 47", "48.Эффект 48"};
        private int[] iconsPalette = {R.drawable.sunset_real, R.drawable.es_rivendell_15, R.drawable.es_ocean_breeze_036, R.drawable.rgi_15, R.drawable.retro2_16, R.drawable.analogous, R.drawable.es_pinksplash_08, R.drawable.coral_reef, R.drawable.gr17_hult, R.drawable.es_pinksplash_07, R.drawable.es_vintage_01, R.drawable.departure, R.drawable.es_landscape_64, R.drawable.es_landscape_33, R.drawable.rainbowsherbet, R.drawable.gr65_hult, R.drawable.gr64_hult, R.drawable.gmt_drywet, R.drawable.ib_jul01, R.drawable.es_vintage_57, R.drawable.ib15, R.drawable.fuschia7, R.drawable.es_emerald_dragon_08, R.drawable.lava, R.drawable.fire, R.drawable.colorfull, R.drawable.magenta_evening, R.drawable.pink_purple, R.drawable.es_autumn_19, R.drawable.black_blue_magenta_white, R.drawable.blac_magenta_red, R.drawable.black_red_magenta_yellow, R.drawable.blue_cyan_yellow, R.drawable.jet, R.drawable.prism, R.drawable.ramp, R.drawable.rainbow, R.drawable.terrain, R.drawable.fire2, R.drawable.es_pinksplash_05, R.drawable.ofaurora3, R.drawable.zurzach_1, R.drawable.aips0, R.drawable.i8_gp, R.drawable.he_said_ima_gp};

        public final String[] getGradients() {
            return this.gradients;
        }

        public final void setGradients(String[] strArr) {
            Intrinsics.checkNotNullParameter(strArr, "<set-?>");
            this.gradients = strArr;
        }

        public final String[] getEffects() {
            return this.effects;
        }

        public final void setEffects(String[] strArr) {
            Intrinsics.checkNotNullParameter(strArr, "<set-?>");
            this.effects = strArr;
        }

        public final int[] getIconsPalette() {
            return this.iconsPalette;
        }

        public final void setIconsPalette(int[] iArr) {
            Intrinsics.checkNotNullParameter(iArr, "<set-?>");
            this.iconsPalette = iArr;
        }
    }
}
