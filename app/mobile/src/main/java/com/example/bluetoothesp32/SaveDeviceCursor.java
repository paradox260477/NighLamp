package com.example.bluetoothesp32;

import io.objectbox.BoxStore;
import io.objectbox.Cursor;
import io.objectbox.Transaction;
import io.objectbox.internal.CursorFactory;

public final class SaveDeviceCursor extends Cursor<SaveDevice> {
    private static final SaveDevice_.SaveDeviceIdGetter ID_GETTER = SaveDevice_.__ID_GETTER;
    private static final int __ID_nameDevice = SaveDevice_.nameDevice.id;
    private static final int __ID_macDevice = SaveDevice_.macDevice.id;

    static final class Factory implements CursorFactory<SaveDevice> {
        Factory() {
        }

        @Override
        public Cursor<SaveDevice> createCursor(Transaction tx, long cursorHandle, BoxStore boxStoreForEntities) {
            return new SaveDeviceCursor(tx, cursorHandle, boxStoreForEntities);
        }
    }

    public SaveDeviceCursor(Transaction tx, long cursor, BoxStore boxStore) {
        super(tx, cursor, SaveDevice_.__INSTANCE, boxStore);
    }

    @Override
    public long getId(SaveDevice entity) {
        return ID_GETTER.getId(entity);
    }

    @Override
    public long put(SaveDevice entity) {
        String nameDevice = entity.getNameDevice();
        int __id1 = nameDevice != null ? __ID_nameDevice : 0;
        String macDevice = entity.getMacDevice();
        int __id2 = macDevice != null ? __ID_macDevice : 0;
        long __assignedId = collect313311(this.cursor, entity.getId(), 3, __id1, nameDevice, __id2, macDevice, 0, null, 0, null, 0, 0L, 0, 0L, 0, 0L, 0, 0, 0, 0, 0, 0, 0, 0.0f, 0, 0.0d);
        entity.setId(__assignedId);
        return __assignedId;
    }
}
