package com.google.android.turboadapter;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ResultReceiver;
import android.os.ServiceManager;
import android.os.ServiceSpecificException;
import android.util.Log;
import com.google.android.systemui.googlebattery.AdaptiveChargingManager;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import vendor.google.google_battery.ChargingStage;
import vendor.google.google_battery.IGoogleBattery;


public class GoogleBatteryService extends Service {
    private static final boolean DEBUG = Log.isLoggable("GoogleBatteryService", 3);
    private GoogleBatteryProxy mBinder;
    volatile IGoogleBattery mGoogleBattery;
    private final Object mLock = new Object();
    ExecutorService mSingleThreadExecutor = Executors.newSingleThreadExecutor();
    private IBinder.DeathRecipient mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.google.android.turboadapter.GoogleBatteryService.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "binderDied");
            }
            synchronized (GoogleBatteryService.this.mLock) {
                GoogleBatteryService.this.mGoogleBattery = null;
            }
        }
    };

    IBinder bindToGoogleBatteryProxy() {
        if (this.mBinder == null) {
            this.mBinder = new GoogleBatteryProxy();
        }
        return this.mBinder;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        if (DEBUG) {
            Log.d("GoogleBatteryService", "onBind");
        }
        initHalInterface();
        return bindToGoogleBatteryProxy();
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        if (DEBUG) {
            Log.d("GoogleBatteryService", "onUnbind");
        }
        destroyHalInterface();
        this.mBinder = null;
        return false;
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (DEBUG) {
            Log.d("GoogleBatteryService", "onDestroy");
        }
        super.onDestroy();
        this.mSingleThreadExecutor.shutdown();
    }

    
    public void runOnBackgroundThread(Runnable runnable) {
        this.mSingleThreadExecutor.execute(runnable);
    }

    boolean allowToAccessService() {
        if (DEBUG) {
            Log.d("GoogleBatteryService", "allowToAccessService");
        }
        return TurboAdapterAccessChecker.isCallerAllowed(getApplicationContext(), Binder.getCallingUid());
    }

    IGoogleBattery getIGoogleBattery() {
        IGoogleBattery iGoogleBattery;
        if (!allowToAccessService()) {
            return null;
        }
        synchronized (this.mLock) {
            iGoogleBattery = this.mGoogleBattery;
        }
        return iGoogleBattery;
    }

    private IGoogleBattery getGoogleBatteryHAL() {
        try {
            IBinder iBinderAllowBlocking = Binder.allowBlocking(ServiceManager.waitForDeclaredService("vendor.google.google_battery.IGoogleBattery/default"));
            if (iBinderAllowBlocking == null) {
                return null;
            }
            IGoogleBattery iGoogleBatteryAsInterface = IGoogleBattery.Stub.asInterface(iBinderAllowBlocking);
            if (iGoogleBatteryAsInterface == null) {
                return iGoogleBatteryAsInterface;
            }
            iBinderAllowBlocking.linkToDeath(this.mDeathRecipient, 0);
            return iGoogleBatteryAsInterface;
        } catch (RemoteException | NoSuchElementException e) {
            Log.e("GoogleBatteryService", "Failed to get Google Battery HAL: ", e);
            return null;
        }
    }

    private void initHalInterface() {
        if (DEBUG) {
            Log.d("GoogleBatteryService", "initHalInterface");
        }
        synchronized (this.mLock) {
            try {
                if (this.mGoogleBattery == null) {
                    this.mGoogleBattery = getGoogleBatteryHAL();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void destroyHalInterface() {
        IBinder iBinderAsBinder;
        if (DEBUG) {
            Log.d("GoogleBatteryService", "destroyHalInterface");
        }
        synchronized (this.mLock) {
            IGoogleBattery iGoogleBattery = this.mGoogleBattery;
            this.mGoogleBattery = null;
            if (iGoogleBattery != null && (iBinderAsBinder = iGoogleBattery.asBinder()) != null) {
                try {
                    iBinderAsBinder.unlinkToDeath(this.mDeathRecipient, 0);
                } catch (NoSuchElementException e) {
                    Log.w("GoogleBatteryService", "unlinkToDeath called on unlinked binder", e);
                }
            }
        }
    }

    class GoogleBatteryProxy extends IGoogleBatteryService.Stub {
        GoogleBatteryProxy() {
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public boolean isAdaptiveChargingEnabled() {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "isAdaptiveChargingEnabled");
            }
            boolean z = false;
            if (!GoogleBatteryService.this.allowToAccessService()) {
                return false;
            }
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                AdaptiveChargingManager adaptiveChargingManager = new AdaptiveChargingManager(GoogleBatteryService.this.getBaseContext());
                if (adaptiveChargingManager.isAvailable() && adaptiveChargingManager.isEnabled()) {
                    z = true;
                }
                return z;
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public boolean setChargingDeadline(int i) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "setChargingDeadline");
            }
            IGoogleBattery iGoogleBattery = GoogleBatteryService.this.getIGoogleBattery();
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return false;
            }
            try {
                iGoogleBattery.setChargingDeadline(i);
                return true;
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "Setting charging deadline failed", e);
                return false;
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public void getChargingStageAndDeadline(ResultReceiver resultReceiver) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "getChargingStageAndDeadline");
            }
            if (GoogleBatteryService.this.allowToAccessService() && resultReceiver != null) {
                GoogleBatteryService googleBatteryService = GoogleBatteryService.this;
                googleBatteryService.runOnBackgroundThread(googleBatteryService.new GetChargingStageAndDeadlineRunnable(resultReceiver));
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public String getVersion() {
            return "7";
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public boolean setProperty(int i, int i2, int i3) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "setProperty, Feature : " + i + ", Property : " + i2 + ", Value : " + i3);
            }
            IGoogleBattery iGoogleBattery = GoogleBatteryService.this.getIGoogleBattery();
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return false;
            }
            try {
                iGoogleBattery.setProperty(i, i2, i3);
                return true;
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "setting battery property failed", e);
                return false;
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public void getProperty(int i, int i2, ResultReceiver resultReceiver) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "getProperty");
            }
            if (GoogleBatteryService.this.allowToAccessService() && resultReceiver != null) {
                GoogleBatteryService googleBatteryService = GoogleBatteryService.this;
                googleBatteryService.runOnBackgroundThread(googleBatteryService.new GetBatteryPropertyRunnable(i, i2, resultReceiver));
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public boolean setStringProperty(int i, int i2, String str) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "setStringProperty");
            }
            IGoogleBattery iGoogleBattery = GoogleBatteryService.this.getIGoogleBattery();
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return false;
            }
            try {
                iGoogleBattery.setStringProperty(i, i2, str);
                return true;
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "setting battery property failed", e);
                return false;
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public String getStringProperty(int i, int i2) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "getStringProperty, Feature : " + i + ", Property : " + i2);
            }
            IGoogleBattery iGoogleBattery = GoogleBatteryService.this.getIGoogleBattery();
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return null;
            }
            try {
                return iGoogleBattery.getStringProperty(i, i2);
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "getting battery property failed", e);
                return null;
            }
        }

        @Override // com.google.android.turboadapter.IGoogleBatteryService
        public List getRelaxationData(long j) {
            if (GoogleBatteryService.DEBUG) {
                Log.d("GoogleBatteryService", "getRelaxationData");
            }
            IGoogleBattery iGoogleBattery = GoogleBatteryService.this.getIGoogleBattery();
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return null;
            }
            try {
                String[] data = iGoogleBattery.getRelaxationData(j);
		return data == null ? null : java.util.Arrays.asList(data);
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "getting relaxation data failed", e);
                return null;
            }
        }
    }

    final class GetBatteryPropertyRunnable implements Runnable {
        final int mFeature;
        final int mProperty;
        final ResultReceiver mResultReceiver;

        GetBatteryPropertyRunnable(int i, int i2, ResultReceiver resultReceiver) {
            this.mFeature = i;
            this.mProperty = i2;
            this.mResultReceiver = resultReceiver;
        }

        @Override // java.lang.Runnable
        public void run() {
            IGoogleBattery iGoogleBattery;
            synchronized (GoogleBatteryService.this.mLock) {
                iGoogleBattery = GoogleBatteryService.this.mGoogleBattery;
            }
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return;
            }
            try {
                int property = iGoogleBattery.getProperty(this.mFeature, this.mProperty);
                if (GoogleBatteryService.DEBUG) {
                    Log.d("GoogleBatteryService", "getBatteryPropertyCallback value: " + property);
                }
                Bundle bundle = new Bundle();
                bundle.putInt("feature_property", property);
                this.mResultReceiver.send(0, bundle);
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "getProperty failed", e);
            }
        }
    }

    final class GetChargingStageAndDeadlineRunnable implements Runnable {
        final ResultReceiver mResultReceiver;

        GetChargingStageAndDeadlineRunnable(ResultReceiver resultReceiver) {
            this.mResultReceiver = resultReceiver;
        }

        @Override // java.lang.Runnable
        public void run() {
            IGoogleBattery iGoogleBattery;
            String str;
            synchronized (GoogleBatteryService.this.mLock) {
                iGoogleBattery = GoogleBatteryService.this.mGoogleBattery;
            }
            if (iGoogleBattery == null) {
                Log.e("GoogleBatteryService", "Google Battery connection no longer available.");
                return;
            }
            try {
                ChargingStage chargingStageAndDeadline = iGoogleBattery.getChargingStageAndDeadline();
                if (chargingStageAndDeadline != null && (str = chargingStageAndDeadline.stage) != null) {
                    String strTrim = str.trim();
                    int i = chargingStageAndDeadline.deadlineSecs;
                    if (GoogleBatteryService.DEBUG) {
                        Log.d("GoogleBatteryService", "getChargingStageAndDeadline stage: \"" + strTrim + "\", seconds: " + i);
                    }
                    Bundle bundle = new Bundle();
                    bundle.putString("charging_stage", strTrim);
                    bundle.putInt("deadline_seconds", i);
                    this.mResultReceiver.send(0, bundle);
                    return;
                }
                Log.d("GoogleBatteryService", "getChargingStageAndDeadline stage is invalid");
            } catch (ServiceSpecificException | RemoteException | IllegalArgumentException e) {
                Log.e("GoogleBatteryService", "getChargingStageAndDeadline failed", e);
            }
        }
    }
}
