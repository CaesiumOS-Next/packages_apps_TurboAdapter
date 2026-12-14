package com.google.android.turboadapter;

import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.sysprop.SuspendProperties;
import android.system.suspend.internal.ISuspendControlServiceInternal;
import android.system.suspend.internal.SuspendInfo;
import android.system.suspend.internal.WakeLockInfo;
import android.system.suspend.internal.WakeupInfo;
import android.util.Log;
import com.google.android.turboadapter.poweranomalyservice.proto.EntityType;
import com.google.android.turboadapter.poweranomalyservice.proto.Id;
import com.google.android.turboadapter.poweranomalyservice.proto.KeyedPowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import com.google.android.turboadapter.poweranomalyservice.proto.Residency;
import com.google.android.turboadapter.poweranomalyservice.proto.ResourceHolder;
import com.google.android.turboadapter.poweranomalyservice.proto.Scalar;
import java.util.Objects;
import java.util.Optional;


class GoogleSuspendControlServiceDataProvider extends GooglePowerDataProvider {
    private static final Integer DEFAULT_SHORT_SUSPEND_THRESHOLD_MILLIS = 0;

    public GoogleSuspendControlServiceDataProvider() {
        super("GoogleSuspendControlServiceDataProvider");
    }

    @Override // com.google.android.turboadapter.GooglePowerDataProvider
    public Optional getData() {
        Optional suspendControlInternal = getSuspendControlInternal();
        if (!suspendControlInternal.isPresent()) {
            return Optional.empty();
        }
        PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
        Optional wakeLockData = getWakeLockData((ISuspendControlServiceInternal) suspendControlInternal.get());
        Objects.requireNonNull(builderNewBuilder);
        wakeLockData.ifPresent(new GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0(builderNewBuilder));
        getWakeupReasonData((ISuspendControlServiceInternal) suspendControlInternal.get()).ifPresent(new GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0(builderNewBuilder));
        getSuspendData((ISuspendControlServiceInternal) suspendControlInternal.get()).ifPresent(new GoogleBatteryStatsDataProvider$$ExternalSyntheticLambda0(builderNewBuilder));
        PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
        return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
    }

    Optional getSuspendControlInternal() {
        if (Log.isLoggable("GoogleSuspendControlServiceDataProvider", 3)) {
            Log.d("GoogleSuspendControlServiceDataProvider", "Attempt to get service...");
        }
        try {
            return Optional.of(ISuspendControlServiceInternal.Stub.asInterface(ServiceManager.waitForService("suspend_control_internal")));
        } catch (Exception e) {
            Log.e("GoogleSuspendControlServiceDataProvider", "Failed to access suspend control service; unable to get data.", e);
            return Optional.empty();
        }
    }

    Optional getWakeLockData(ISuspendControlServiceInternal iSuspendControlServiceInternal) {
        try {
            WakeLockInfo[] wakeLockStats = iSuspendControlServiceInternal.getWakeLockStats();
            PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
            long currentElapsedRealtimeMillis = getCurrentElapsedRealtimeMillis();
            for (WakeLockInfo wakeLockInfo : wakeLockStats) {
                KeyedPowerData.Builder data = KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(wakeLockInfo.isKernelWakelock ? EntityType.PWR_ENT_KERNEL_WAKESOURCE : EntityType.PWR_ENT_NATIVE_WAKELOCK).setEntityName(wakeLockInfo.name.isEmpty() ? GooglePowerDataProvider.EntityName.EMPTY.toString() : wakeLockInfo.name).setTimestamp(currentElapsedRealtimeMillis)).setData(PowerData.newBuilder().addResidency(Residency.newBuilder().setStateName(GooglePowerDataProvider.StateName.WAKELOCK_ACQUIRED.toString()).setDuration(wakeLockInfo.totalTime).setCount(wakeLockInfo.activeCount)));
                if (!wakeLockInfo.isKernelWakelock) {
                    data.setResourceHolder(ResourceHolder.newBuilder().setId(wakeLockInfo.pid));
                }
                builderNewBuilder.addPowerData(data);
            }
            PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
            return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
        } catch (RemoteException e) {
            Log.e("GoogleSuspendControlServiceDataProvider", "Failed to obtain wakelock stats from suspend HAL.", e);
            return Optional.empty();
        }
    }

    Optional getWakeupReasonData(ISuspendControlServiceInternal iSuspendControlServiceInternal) {
        try {
            WakeupInfo[] wakeupStats = iSuspendControlServiceInternal.getWakeupStats();
            PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
            long currentElapsedRealtimeMillis = getCurrentElapsedRealtimeMillis();
            for (WakeupInfo wakeupInfo : wakeupStats) {
                builderNewBuilder.addPowerData(KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(EntityType.PWR_ENT_KERNEL_WAKE_REASON).setEntityName(wakeupInfo.name).setTimestamp(currentElapsedRealtimeMillis)).setData(PowerData.newBuilder().setScalar(Scalar.newBuilder().setValue(wakeupInfo.count))));
            }
            PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
            return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
        } catch (RemoteException e) {
            Log.e("GoogleSuspendControlServiceDataProvider", "Failed to obtain wakeup reason stats from suspend HAL.", e);
            return Optional.empty();
        }
    }

    private void addSuspendPowerData(PowerDataResult.Builder builder, long j, String str, long j2) {
        builder.addPowerData(KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(EntityType.PWR_ENT_KERNEL_SUSPEND).setEntityName(str).setTimestamp(j)).setData(PowerData.newBuilder().setScalar(Scalar.newBuilder().setValue(j2))));
    }

    Optional getSuspendData(ISuspendControlServiceInternal iSuspendControlServiceInternal) {
        try {
            SuspendInfo suspendStats = iSuspendControlServiceInternal.getSuspendStats();
            int shortSuspendThresholdMillis = getShortSuspendThresholdMillis();
            PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
            long currentElapsedRealtimeMillis = getCurrentElapsedRealtimeMillis();
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.SUSPEND_ATTEMPT_COUNT.toString(), suspendStats.suspendAttemptCount);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.FAILED_SUSPEND_COUNT.toString(), suspendStats.failedSuspendCount);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.SHORT_SUSPEND_COUNT.toString(), suspendStats.shortSuspendCount);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.TOTAL_SUSPEND_TIME.toString(), suspendStats.suspendTimeMillis);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.GOOD_SUSPEND_TIME.toString(), suspendStats.suspendTimeMillis - suspendStats.shortSuspendTimeMillis);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.SHORT_SUSPEND_TIME.toString(), suspendStats.shortSuspendTimeMillis);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.SUSPEND_OVERHEAD_TIME.toString(), suspendStats.suspendOverheadTimeMillis);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.FAILED_SUSPEND_OVERHEAD_TIME.toString(), suspendStats.failedSuspendOverheadTimeMillis);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.NEW_BACKOFF_COUNT.toString(), suspendStats.newBackoffCount);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.BACKOFF_CONTINUE_COUNT.toString(), suspendStats.backoffContinueCount);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.SLEEP_TIME.toString(), suspendStats.sleepTimeMillis);
            addSuspendPowerData(builderNewBuilder, currentElapsedRealtimeMillis, GooglePowerDataProvider.EntityName.SHORT_SUSPEND_THRESHOLD_TIME.toString(), shortSuspendThresholdMillis);
            return Optional.of((PowerDataResult) builderNewBuilder.build());
        } catch (RemoteException e) {
            Log.e("GoogleSuspendControlServiceDataProvider", "Failed to obtain suspend stats from suspend HAL.", e);
            return Optional.empty();
        }
    }

    long getCurrentElapsedRealtimeMillis() {
        return SystemClock.elapsedRealtime();
    }

    int getShortSuspendThresholdMillis() {
        return ((Integer) SuspendProperties.short_suspend_threshold_millis().orElse(DEFAULT_SHORT_SUSPEND_THRESHOLD_MILLIS)).intValue();
    }
}
