package com.example.bluetoothesp32;

import io.objectbox.BoxStoreBuilder;
import io.objectbox.ModelBuilder;

public class MyObjectBox {
    public static BoxStoreBuilder builder() {
        BoxStoreBuilder builder = new BoxStoreBuilder(getModel());
        builder.entity(SaveDevice_.__INSTANCE);
        return builder;
    }

    private static byte[] getModel() {
        ModelBuilder modelBuilder = new ModelBuilder();
        modelBuilder.lastEntityId(1, 452499203815368549L);
        modelBuilder.lastIndexId(0, 0L);
        modelBuilder.lastRelationId(0, 0L);
        buildEntitySaveDevice(modelBuilder);
        return modelBuilder.build();
    }

    private static void buildEntitySaveDevice(ModelBuilder modelBuilder) {
        ModelBuilder.EntityBuilder entityBuilder = modelBuilder.entity("SaveDevice");
        entityBuilder.id(1, 452499203815368549L).lastPropertyId(3, 8781950144962628887L);
        entityBuilder.property("id", 6).id(1, 7607273998905103384L).flags(1);
        entityBuilder.property("nameDevice", 9).id(2, 8269261123339089217L);
        entityBuilder.property("macDevice", 9).id(3, 8781950144962628887L);
        entityBuilder.entityDone();
    }
}
