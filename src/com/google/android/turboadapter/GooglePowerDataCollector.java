package com.google.android.turboadapter;

import android.content.Context;
import android.util.Log;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


class GooglePowerDataCollector {
    private static GooglePowerDataProvider mBatteryPropertiesProvider;
    private static GooglePowerDataProvider mCpuTimeProvider;
    private static GooglePowerDataProvider mFrameworkWakelocksProvider;
    private static GooglePowerDataProvider mPowerStatsHalDataProvider;
    private static GooglePowerDataProvider mSuspendControlProvider;
    private final Map mMajorProviders;

    public GooglePowerDataCollector(Context context) {
        HashMap map = new HashMap();
        mPowerStatsHalDataProvider = new GooglePowerStatsHalDataProvider();
        mSuspendControlProvider = new GoogleSuspendControlServiceDataProvider();
        mCpuTimeProvider = new GoogleCpuTimeProvider(context);
        mBatteryPropertiesProvider = new GoogleBatteryPropertiesDataProvider();
        mFrameworkWakelocksProvider = new GoogleBatteryStatsDataProvider();
        map.put(0, mPowerStatsHalDataProvider);
        map.put(1, mSuspendControlProvider);
        map.put(2, mCpuTimeProvider);
        map.put(3, mFrameworkWakelocksProvider);
        map.put(4, mBatteryPropertiesProvider);
        this.mMajorProviders = Collections.unmodifiableMap(map);
    }

    byte[] collectPowerData(int[] iArr) {
        int i;
        PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
        if (iArr == null) {
            Log.e("GooglePowerDataCollector", "The provider ID array was null.");
            i = 1;
        } else {
            int i2 = 0;
            for (Object item : this.mMajorProviders.entrySet()) {
                Map.Entry entry = (Map.Entry) item;
                int iIntValue = ((Integer) entry.getKey()).intValue();
                GooglePowerDataProvider googlePowerDataProvider = (GooglePowerDataProvider) entry.getValue();
                if (googlePowerDataProvider == null) {
                    Log.e("GooglePowerDataCollector", "Uninitialized data provider for id " + iIntValue + ".");
                } else if (contains(iArr, iIntValue)) {
                    Optional optionalRetrieveData = googlePowerDataProvider.retrieveData();
                    if (!optionalRetrieveData.isPresent()) {
                        Log.e("GooglePowerDataCollector", "Got null from data provider (id: " + iIntValue + ").");
                        i2++;
                    } else {
                        builderNewBuilder.mergeFrom((PowerDataResult) optionalRetrieveData.get());
                    }
                }
            }
            i = i2;
        }
        builderNewBuilder.setErrorCount(i);
        return ((PowerDataResult) builderNewBuilder.build()).toByteArray();
    }

    private boolean contains(int[] iArr, int i) {
        for (int i2 : iArr) {
            if (i2 == i) {
                return true;
            }
        }
        return false;
    }
}
