package com.example.bluetoothesp32;

import kotlin.jvm.internal.Intrinsics;

public final class SaveDevice {
    private long id;
    private String macDevice;
    private String nameDevice;

    public SaveDevice() {
    }

    public SaveDevice(long id, String nameDevice, String macDevice) {
        this.id = id;
        this.nameDevice = nameDevice;
        this.macDevice = macDevice;
    }

    public SaveDevice copy(long id, String nameDevice, String macDevice) {
        return new SaveDevice(id, nameDevice, macDevice);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SaveDevice)) {
            return false;
        }
        SaveDevice saveDevice = (SaveDevice) other;
        return this.id == saveDevice.id && Intrinsics.areEqual(this.nameDevice, saveDevice.nameDevice) && Intrinsics.areEqual(this.macDevice, saveDevice.macDevice);
    }

    @Override
    public int hashCode() {
        int hashCode = Long.hashCode(this.id) * 31;
        String str = this.nameDevice;
        int hashCode2 = (hashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.macDevice;
        return hashCode2 + (str2 != null ? str2.hashCode() : 0);
    }

    @Override
    public String toString() {
        return "SaveDevice(id=" + this.id + ", nameDevice=" + this.nameDevice + ", macDevice=" + this.macDevice + ')';
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNameDevice() {
        return this.nameDevice;
    }

    public void setNameDevice(String nameDevice) {
        this.nameDevice = nameDevice;
    }

    public String getMacDevice() {
        return this.macDevice;
    }

    public void setMacDevice(String macDevice) {
        this.macDevice = macDevice;
    }
}
