package com.google.android.turboadapter;

import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import java.util.function.Consumer;


public final /* synthetic */ class GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0 implements Consumer {
    public final /* synthetic */ PowerDataResult.Builder f$0;

    public /* synthetic */ GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0(PowerDataResult.Builder builder) {
        this.f$0 = builder;
    }

    @Override // java.util.function.Consumer
    public final void accept(Object obj) {
        this.f$0.mergeFrom((PowerDataResult) obj);
    }
}
