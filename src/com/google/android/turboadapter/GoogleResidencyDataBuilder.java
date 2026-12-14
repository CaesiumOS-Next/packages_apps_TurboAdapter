package com.google.android.turboadapter;

import com.google.android.turboadapter.poweranomalyservice.proto.EntityType;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.Residency;
import java.util.function.LongSupplier;


final class GoogleResidencyDataBuilder extends GoogleKeyedDataBuilder {
    private PowerData.Builder powerDataBuilder;

    private GoogleResidencyDataBuilder(EntityType entityType, String str, LongSupplier longSupplier) {
        super(entityType, str, longSupplier);
        this.powerDataBuilder = PowerData.newBuilder();
    }

    static GoogleResidencyDataBuilder newBuilder(EntityType entityType, String str, LongSupplier longSupplier) {
        return new GoogleResidencyDataBuilder(entityType, str, longSupplier);
    }

    @Override // com.google.android.turboadapter.GoogleKeyedDataBuilder
    PowerData.Builder createPowerData() {
        return this.powerDataBuilder;
    }

    GoogleResidencyDataBuilder addResidencyData(String str, Long l, Long l2) {
        this.powerDataBuilder.addResidency(Residency.newBuilder().setStateName(str).setDuration(l.longValue()).setCount(l2.longValue()));
        return this;
    }
}
