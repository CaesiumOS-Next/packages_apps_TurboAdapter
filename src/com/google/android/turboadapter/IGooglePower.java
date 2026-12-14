package com.google.android.turboadapter;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;


public interface IGooglePower extends IInterface {
    void setAdaptiveCpuConfig(boolean z, Bundle bundle);

    void setPowerHints(String[] strArr, int i);

    public abstract class Stub extends Binder implements IGooglePower {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "com.google.android.turboadapter.IGooglePower");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("com.google.android.turboadapter.IGooglePower");
            }
            if (i == 1) {
                String[] strArrCreateStringArray = parcel.createStringArray();
                int i3 = parcel.readInt();
                parcel.enforceNoDataAvail();
                setPowerHints(strArrCreateStringArray, i3);
                parcel2.writeNoException();
            } else if (i == 2) {
                boolean z = parcel.readBoolean();
                Bundle bundle = (Bundle) parcel.readTypedObject(Bundle.CREATOR);
                parcel.enforceNoDataAvail();
                setAdaptiveCpuConfig(z, bundle);
                parcel2.writeNoException();
            } else {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            return true;
        }
    }
}
