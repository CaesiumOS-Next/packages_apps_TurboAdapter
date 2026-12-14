package com.google.android.turboadapter;

import com.google.android.turboadapter.poweranomalyservice.proto.EntityType;
import com.google.android.turboadapter.poweranomalyservice.proto.Id;
import com.google.android.turboadapter.poweranomalyservice.proto.KeyedPowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.ResourceHolder;
import java.util.function.LongSupplier;


abstract class GoogleKeyedDataBuilder {
    private final LongSupplier elapsedTimeMillis;
    private final String entityName;
    private final EntityType entityType;
    private int resourceHolderId = -1;
    private String resourceHolderName = null;

    abstract PowerData.Builder createPowerData();

    GoogleKeyedDataBuilder(EntityType entityType, String str, LongSupplier longSupplier) {
        this.entityType = entityType;
        this.entityName = str;
        this.elapsedTimeMillis = longSupplier;
    }

    final KeyedPowerData.Builder build() {
        KeyedPowerData.Builder data = KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(this.entityType).setEntityName(this.entityName).setTimestamp(this.elapsedTimeMillis.getAsLong())).setData(createPowerData());
        if (this.resourceHolderId >= 0) {
            data.setResourceHolder(ResourceHolder.newBuilder().setId(this.resourceHolderId).setName(this.resourceHolderName));
        }
        return data;
    }
}
