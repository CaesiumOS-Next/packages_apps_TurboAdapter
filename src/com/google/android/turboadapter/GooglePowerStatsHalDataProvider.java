package com.google.android.turboadapter;

import android.util.Log;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import com.google.protobuf.InvalidProtocolBufferException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;


class GooglePowerStatsHalDataProvider extends GooglePowerDataProvider {
    static boolean sIsJniLoaded = false;
    Map mMethodMap;

    
    public static native byte[] getRailEnergyNative();

    
    public static native byte[] getResidenciesNative();

    static {
        try {
            System.loadLibrary("powerstatshaldataprovider");
            sIsJniLoaded = true;
        } catch (UnsatisfiedLinkError e) {
            Log.e("GooglePowerStatsHalDataProvider", "Failed to load powerstatshaldataprovider library: " + e.getMessage());
        }
    }

    public GooglePowerStatsHalDataProvider() {
        super("GooglePowerStatsHalDataProvider");
        HashMap map = new HashMap();
        this.mMethodMap = map;
        map.put("getResidencies", new Supplier() { // from class: com.google.android.turboadapter.GooglePowerStatsHalDataProvider$$ExternalSyntheticLambda0
            @Override // java.util.function.Supplier
            public final Object get() {
                return GooglePowerStatsHalDataProvider.getResidenciesNative();
            }
        });
        this.mMethodMap.put("getRailEnergy", new Supplier() { // from class: com.google.android.turboadapter.GooglePowerStatsHalDataProvider$$ExternalSyntheticLambda1
            @Override // java.util.function.Supplier
            public final Object get() {
                return GooglePowerStatsHalDataProvider.getRailEnergyNative();
            }
        });
    }

    @Override // com.google.android.turboadapter.GooglePowerDataProvider
    public Optional getData() {
        if (!sIsJniLoaded) {
            return Optional.empty();
        }
        PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
        try {
            for (Map.Entry entry : this.mMethodMap.entrySet()) {
                byte[] bArr = (byte[]) ((Supplier) entry.getValue()).get();
                if (bArr == null) {
                    Log.e("GooglePowerStatsHalDataProvider", "Error getting data via native call: " + ((String) entry.getKey()));
                } else {
                    builderNewBuilder.mergeFrom(bArr);
                }
            }
            PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
            return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
        } catch (InvalidProtocolBufferException e) {
            Log.e("GooglePowerStatsHalDataProvider", "Failed to parse protobuf", e);
            return Optional.empty();
        }
    }
}
