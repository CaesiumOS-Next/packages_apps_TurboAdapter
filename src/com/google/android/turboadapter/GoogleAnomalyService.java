package com.google.android.turboadapter;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;


public class GoogleAnomalyService extends Service {
    static final int VERSION = 1;
    private GoogleAnomalyServiceBinder mBinder;
    GooglePowerDataCollector mPowerDataCollector;
    GoogleReactionDriver mReactionDriver;

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mPowerDataCollector = new GooglePowerDataCollector(this);
        this.mReactionDriver = new GoogleReactionDriver();
        Log.i("GoogleAnomalyService", "Created...");
        Log.i("GoogleAnomalyService", "Version: 1");
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        if (Log.isLoggable("GoogleAnomalyService", 3)) {
            Log.d("GoogleAnomalyService", "Binded...");
        }
        if (this.mBinder == null) {
            this.mBinder = new GoogleAnomalyServiceBinder();
        }
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        if (Log.isLoggable("GoogleAnomalyService", 3)) {
            Log.d("GoogleAnomalyService", "Unbinded...");
        }
        this.mBinder = null;
        return false;
    }

    @Override // android.app.Service
    public void onDestroy() {
        Log.i("GoogleAnomalyService", "Destroyed...");
        super.onDestroy();
    }

    boolean isCallerAllowed() {
        if (Log.isLoggable("GoogleAnomalyService", 3)) {
            Log.d("GoogleAnomalyService", "isCallerAllowed");
        }
        return TurboAdapterAccessChecker.isCallerAllowed(getApplicationContext(), Binder.getCallingUid());
    }

    class GoogleAnomalyServiceBinder extends IGoogleAnomalyService.Stub {
        @Override // com.google.android.turboadapter.IGoogleAnomalyService
        public int getTurboAdapterVersion() {
            return 1;
        }

        private GoogleAnomalyServiceBinder() {
        }

        @Override // com.google.android.turboadapter.IGoogleAnomalyService
        public byte[] collectPowerData(int[] iArr) {
            if (!GoogleAnomalyService.this.isCallerAllowed()) {
                throw new SecurityException("Access denied.");
            }
            return GoogleAnomalyService.this.mPowerDataCollector.collectPowerData(iArr);
        }

        @Override // com.google.android.turboadapter.IGoogleAnomalyService
        public boolean triggerReaction(String str, String str2) {
            if (Log.isLoggable("GoogleAnomalyService", 3)) {
                Log.d("GoogleAnomalyService", "Triggering reaction " + str + " with the parameter " + str2 + ".");
            }
            if (!GoogleAnomalyService.this.isCallerAllowed()) {
                throw new SecurityException("Access denied.");
            }
            return GoogleAnomalyService.this.mReactionDriver.triggerReaction(str, str2);
        }
    }
}
