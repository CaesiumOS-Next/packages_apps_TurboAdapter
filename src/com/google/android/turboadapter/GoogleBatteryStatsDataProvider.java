package com.google.android.turboadapter;

import android.os.BluetoothBatteryStats;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.WakeLockStats;
import android.util.Log;
import com.android.internal.app.IBatteryStats;
import com.google.android.turboadapter.poweranomalyservice.proto.EntityType;
import com.google.android.turboadapter.poweranomalyservice.proto.Id;
import com.google.android.turboadapter.poweranomalyservice.proto.KeyedPowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import com.google.android.turboadapter.poweranomalyservice.proto.Residency;
import com.google.android.turboadapter.poweranomalyservice.proto.ResourceHolder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


class GoogleBatteryStatsDataProvider extends GooglePowerDataProvider {
    public GoogleBatteryStatsDataProvider() {
        super("GoogleBatteryStatsDataProvider");
    }

    @Override // com.google.android.turboadapter.GooglePowerDataProvider
    public Optional getData() {
        Optional batteryStatsService = getBatteryStatsService();
        if (!batteryStatsService.isPresent()) {
            return Optional.empty();
        }
        PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
        Optional wakeLockData = getWakeLockData((IBatteryStats) batteryStatsService.get());
        Objects.requireNonNull(builderNewBuilder);
        wakeLockData.ifPresent(new GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0(builderNewBuilder));
        getBluetoothData((IBatteryStats) batteryStatsService.get()).ifPresent(new GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0(builderNewBuilder));
        PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
        return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
    }

    Optional getBatteryStatsService() {
        if (Log.isLoggable("GoogleBatteryStatsDataProvider", 3)) {
            Log.d("GoogleBatteryStatsDataProvider", "Attempt to get service...");
        }
        try {
            return Optional.of(IBatteryStats.Stub.asInterface(ServiceManager.waitForService("batterystats")));
        } catch (Exception e) {
            Log.e("GoogleBatteryStatsDataProvider", "Failed to access battery stats service; unable to get data.", e);
            return Optional.empty();
        }
    }

    private Optional getWakeLockData(IBatteryStats iBatteryStats) {
        try {
            List<WakeLockStats.WakeLock> aggregatedWakeLocks = iBatteryStats.getWakeLockStats().getAggregatedWakeLocks();
            if (Log.isLoggable("GoogleBatteryStatsDataProvider", 3)) {
                Log.d("GoogleBatteryStatsDataProvider", "Obtained stats for " + aggregatedWakeLocks.size() + " aggregated wakelocks.");
            }
            if (aggregatedWakeLocks.size() == 0) {
                return Optional.empty();
            }
            PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
            long currentElapsedRealtimeMillis = getCurrentElapsedRealtimeMillis();
            for (WakeLockStats.WakeLock wakeLock : aggregatedWakeLocks) {
                String str = wakeLock.name;
                if (str == null) {
                    GooglePowerDataProvider.EntityName.NULL.toString();
                } else if (str.isEmpty()) {
                    GooglePowerDataProvider.EntityName.EMPTY.toString();
                }
                builderNewBuilder.addPowerData(KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(EntityType.PWR_ENT_FRAMEWORK_WAKELOCK).setEntityName(GooglePowerDataProvider.createUidName(wakeLock.uid)).setTimestamp(currentElapsedRealtimeMillis)).setData(PowerData.newBuilder().addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.WAKELOCK_ACQUIRED.toString()).setDuration(wakeLock.totalWakeLockData.totalTimeHeldMs).setCount(wakeLock.totalWakeLockData.timesAcquired))).setResourceHolder(ResourceHolder.newBuilder().setId(wakeLock.uid)));
            }
            PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
            return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
        } catch (RemoteException e) {
            Log.e("GoogleBatteryStatsDataProvider", "Failed to obtain wakelock stats from battery stats service.", e);
            return Optional.empty();
        }
    }

    private Optional getBluetoothData(IBatteryStats iBatteryStats) {
        try {
            List<BluetoothBatteryStats.UidStats> uidStats = iBatteryStats.getBluetoothBatteryStats().getUidStats();
            if (Log.isLoggable("GoogleBatteryStatsDataProvider", 3)) {
                Log.d("GoogleBatteryStatsDataProvider", "Obtained bluetooth stats for " + uidStats.size() + " UIDs.");
            }
            if (uidStats.size() == 0) {
                return Optional.empty();
            }
            PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
            long currentElapsedRealtimeMillis = getCurrentElapsedRealtimeMillis();
            for (BluetoothBatteryStats.UidStats uidStats2 : uidStats) {
                builderNewBuilder.addPowerData(KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(EntityType.PWR_ENT_BLUETOOTH).setEntityName(GooglePowerDataProvider.createUidName(uidStats2.uid)).setTimestamp(currentElapsedRealtimeMillis)).setData(PowerData.newBuilder().addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.SCAN_TIME_ALL.toString()).setDuration(uidStats2.scanTimeMs).setCount(0L)).addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.SCAN_TIME_UNFILTERED.toString()).setDuration(uidStats2.unoptimizedScanTimeMs).setCount(0L)).addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.SCAN_RESULT_COUNT.toString()).setDuration(0L).setCount(uidStats2.scanResultCount)).addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.RX_TIME.toString()).setDuration(uidStats2.rxTimeMs).setCount(0L)).addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.TX_TIME.toString()).setDuration(uidStats2.txTimeMs).setCount(0L))).setResourceHolder(ResourceHolder.newBuilder().setId(uidStats2.uid)));
            }
            PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
            return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
        } catch (RemoteException e) {
            Log.e("GoogleBatteryStatsDataProvider", "Failed to obtain bluetooth stats from battery stats service.", e);
            return Optional.empty();
        }
    }

    long getCurrentElapsedRealtimeMillis() {
        return SystemClock.elapsedRealtime();
    }
}
