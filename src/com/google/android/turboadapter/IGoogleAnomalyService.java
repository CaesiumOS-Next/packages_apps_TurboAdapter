package com.google.android.turboadapter;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;


public interface IGoogleAnomalyService extends IInterface {
    byte[] collectPowerData(int[] iArr);

    int getTurboAdapterVersion();

    boolean triggerReaction(String str, String str2);

    public abstract class Stub extends Binder implements IGoogleAnomalyService {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "com.google.android.turboadapter.IGoogleAnomalyService");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("com.google.android.turboadapter.IGoogleAnomalyService");
            }
            if (i == 1) {
                int[] iArrCreateIntArray = parcel.createIntArray();
                parcel.enforceNoDataAvail();
                byte[] bArrCollectPowerData = collectPowerData(iArrCreateIntArray);
                parcel2.writeNoException();
                parcel2.writeByteArray(bArrCollectPowerData);
            } else if (i == 2) {
                String string = parcel.readString();
                String string2 = parcel.readString();
                parcel.enforceNoDataAvail();
                boolean zTriggerReaction = triggerReaction(string, string2);
                parcel2.writeNoException();
                parcel2.writeBoolean(zTriggerReaction);
            } else if (i == 3) {
                int turboAdapterVersion = getTurboAdapterVersion();
                parcel2.writeNoException();
                parcel2.writeInt(turboAdapterVersion);
            } else {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            return true;
        }
    }
}
