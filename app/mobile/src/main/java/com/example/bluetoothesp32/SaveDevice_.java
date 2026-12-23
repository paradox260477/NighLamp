package com.example.bluetoothesp32;

import io.objectbox.EntityInfo;
import io.objectbox.Property;
import io.objectbox.internal.CursorFactory;
import io.objectbox.internal.IdGetter;

public final class SaveDevice_ implements EntityInfo<SaveDevice> {
    public static final Property<SaveDevice>[] __ALL_PROPERTIES;
    public static final String __DB_NAME = "SaveDevice";
    public static final int __ENTITY_ID = 1;
    public static final String __ENTITY_NAME = "SaveDevice";
    public static final Property<SaveDevice> __ID_PROPERTY;
    public static final SaveDevice_ __INSTANCE;
    public static final Property<SaveDevice> id;
    public static final Property<SaveDevice> macDevice;
    public static final Property<SaveDevice> nameDevice;
    public static final Class<SaveDevice> __ENTITY_CLASS = SaveDevice.class;
    public static final CursorFactory<SaveDevice> __CURSOR_FACTORY = new SaveDeviceCursor.Factory();
    static final SaveDeviceIdGetter __ID_GETTER = new SaveDeviceIdGetter();

    static {
        SaveDevice_ saveDevice_ = new SaveDevice_();
        __INSTANCE = saveDevice_;
        Property<SaveDevice> property = new Property<>(saveDevice_, 0, 1, Long.TYPE, "id", true, "id");
        id = property;
        Property<SaveDevice> property2 = new Property<>(saveDevice_, 1, 2, String.class, "nameDevice");
        nameDevice = property2;
        Property<SaveDevice> property3 = new Property<>(saveDevice_, 2, 3, String.class, "macDevice");
        macDevice = property3;
        __ALL_PROPERTIES = new Property[]{property, property2, property3};
        __ID_PROPERTY = property;
    }

    @Override
    public String getEntityName() {
        return "SaveDevice";
    }

    @Override
    public int getEntityId() {
        return 1;
    }

    @Override
    public Class<SaveDevice> getEntityClass() {
        return __ENTITY_CLASS;
    }

    @Override
    public String getDbName() {
        return "SaveDevice";
    }

    @Override
    public Property<SaveDevice>[] getAllProperties() {
        return __ALL_PROPERTIES;
    }

    @Override
    public Property<SaveDevice> getIdProperty() {
        return __ID_PROPERTY;
    }

    @Override
    public IdGetter<SaveDevice> getIdGetter() {
        return __ID_GETTER;
    }

    @Override
    public CursorFactory<SaveDevice> getCursorFactory() {
        return __CURSOR_FACTORY;
    }

    static final class SaveDeviceIdGetter implements IdGetter<SaveDevice> {
        SaveDeviceIdGetter() {
        }

        @Override
        public long getId(SaveDevice object) {
            return object.getId();
        }
    }
}
