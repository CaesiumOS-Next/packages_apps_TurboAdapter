package com.google.android.turboadapter;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.SystemClock;
import com.android.internal.os.KernelCpuUidTimeReader;
import com.google.android.turboadapter.poweranomalyservice.proto.EntityType;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import java.util.Optional;
import java.util.function.LongSupplier;


class GoogleCpuTimeProvider extends GooglePowerDataProvider {
    private final Context mContext;
    private final Object mCpuTimePerUidLock;
    KernelCpuUidTimeReader.KernelCpuUidUserSysTimeReader mCpuUidUserSysTimeReader;
    private PackageManager mPackageManager;

    GoogleCpuTimeProvider(Context context) {
        super("GoogleCpuTimeProvider");
        Object obj = new Object();
        this.mCpuTimePerUidLock = obj;
        synchronized (obj) {
            try {
                this.mContext = context;
                if (context != null) {
                    this.mPackageManager = context.getPackageManager();
                }
                this.mCpuUidUserSysTimeReader = new KernelCpuUidTimeReader.KernelCpuUidUserSysTimeReader(true);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.google.android.turboadapter.GooglePowerDataProvider
    public Optional getData() {
        final PowerDataResult.Builder builderNewBuilder = PowerDataResult.newBuilder();
        synchronized (this.mCpuTimePerUidLock) {
            this.mCpuUidUserSysTimeReader.readAbsolute(new KernelCpuUidTimeReader.Callback() { // from class: com.google.android.turboadapter.GoogleCpuTimeProvider$$ExternalSyntheticLambda0
                public final void onUidCpuTime(int i, Object obj) {
                    this.f$0.lambda$getData$0(builderNewBuilder, i, (long[]) obj);
                }
            });
        }
        PowerDataResult powerDataResult = (PowerDataResult) builderNewBuilder.build();
        return powerDataResult.getPowerDataCount() == 0 ? Optional.empty() : Optional.of(powerDataResult);
    }

    
    public /* synthetic */ void lambda$getData$0(PowerDataResult.Builder builder, int i, long[] jArr) {
        long j = jArr[0] / 1000;
        long j2 = jArr[1] / 1000;
        PackageManager packageManager = this.mPackageManager;
        String nameForUid = packageManager != null ? packageManager.getNameForUid(i) : null;
        if (nameForUid == null) {
            nameForUid = GooglePowerDataProvider.createUidName(i);
        }
        builder.addPowerData(GoogleResidencyDataBuilder.newBuilder(EntityType.PWR_ENT_CPU_TIME, nameForUid, new LongSupplier() { // from class: com.google.android.turboadapter.GoogleCpuTimeProvider$$ExternalSyntheticLambda1
            @Override // java.util.function.LongSupplier
            public final long getAsLong() {
                return SystemClock.elapsedRealtime();
            }
        }).addResidencyData(GooglePowerDataProvider.StateName.USER_TIME.toString(), Long.valueOf(j), 0L).addResidencyData(GooglePowerDataProvider.StateName.SYSTEM_TIME.toString(), Long.valueOf(j2), 0L).addResidencyData(GooglePowerDataProvider.StateName.TOTAL_TIME.toString(), Long.valueOf(j + j2), 0L).build());
    }
}
