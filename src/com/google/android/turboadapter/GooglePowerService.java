package com.google.android.turboadapter;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;
import google.hardware.power.extension.pixel.IPowerExt;
import java.util.Arrays;


public class GooglePowerService extends Service {
    private GooglePowerBinder mBinder;

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        if (this.mBinder == null) {
            this.mBinder = new GooglePowerBinder();
        }
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        this.mBinder = null;
        return false;
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
    }

    boolean isCallerAllowed() {
        return TurboAdapterAccessChecker.isCallerAllowed(getApplicationContext(), Binder.getCallingUid());
    }

    IBinder getPowerServiceBinder() {
        return ServiceManager.waitForDeclaredService("android.hardware.power.IPower/default");
    }

    
    public IPowerExt getPowerExt() throws RemoteException {
        IBinder powerServiceBinder = getPowerServiceBinder();
        if (powerServiceBinder == null) {
            throw new RemoteException("Unable to find the Power service.");
        }
        IPowerExt iPowerExtAsInterface = IPowerExt.Stub.asInterface(powerServiceBinder.getExtension());
        if (iPowerExtAsInterface != null) {
            return iPowerExtAsInterface;
        }
        throw new RemoteException("Unable to get the Power extension.");
    }

    class GooglePowerBinder extends IGooglePower.Stub {
        private GooglePowerBinder() {
        }

        @Override // com.google.android.turboadapter.IGooglePower
        public void setPowerHints(String[] strArr, int i) throws RemoteException {
            Log.i("GooglePowerService", String.format("setPowerHints(%s, %d)", Arrays.toString(strArr), Integer.valueOf(i)));
            if (!GooglePowerService.this.isCallerAllowed()) {
                throw new SecurityException("Access denied.");
            }
            if (i > 14400000 || i == 0) {
                i = 14400000;
            }
            IPowerExt powerExt = GooglePowerService.this.getPowerExt();
            for (String str : strArr) {
                try {
                    powerExt.setBoost(str, i);
                } catch (RuntimeException e) {
                    Log.e("GooglePowerService", "setPowerHints: failed to set hints", e);
                    throw new RemoteException("Unable to set hints.");
                }
            }
        }

        @Override // com.google.android.turboadapter.IGooglePower
        public void setAdaptiveCpuConfig(boolean z, Bundle bundle) {
            Log.w("GooglePowerService", "setAdaptiveCpuConfig deprecated");
        }
    }
}
