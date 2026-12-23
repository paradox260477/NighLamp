package com.example.bluetoothesp32;

import android.content.Context;
import io.objectbox.BoxStore;

public final class ObjectBox {
    public static final ObjectBox INSTANCE = new ObjectBox();
    private static BoxStore boxStore;

    private ObjectBox() {
    }

    public void init(Context context) {
        boxStore = MyObjectBox.builder().androidContext(context.getApplicationContext()).build();
    }

    public BoxStore get() {
        return boxStore;
    }
}
