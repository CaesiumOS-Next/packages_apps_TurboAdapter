package com.google.android.turboadapter;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ResultReceiver;
import java.util.List;


public interface IGoogleBatteryService extends IInterface {
    void getChargingStageAndDeadline(ResultReceiver resultReceiver);

    void getProperty(int i, int i2, ResultReceiver resultReceiver);

    List getRelaxationData(long j);

    String getStringProperty(int i, int i2);

    String getVersion();

    boolean isAdaptiveChargingEnabled();

    boolean setChargingDeadline(int i);

    boolean setProperty(int i, int i2, int i3);

    boolean setStringProperty(int i, int i2, String str);

    public abstract class Stub extends Binder implements IGoogleBatteryService {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "com.google.android.turboadapter.IGoogleBatteryService");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("com.google.android.turboadapter.IGoogleBatteryService");
            }
            switch (i) {
                case 1:
                    int i3 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    boolean chargingDeadline = setChargingDeadline(i3);
                    parcel2.writeNoException();
                    parcel2.writeBoolean(chargingDeadline);
                    return true;
                case 2:
                    ResultReceiver resultReceiver = (ResultReceiver) parcel.readTypedObject(ResultReceiver.CREATOR);
                    parcel.enforceNoDataAvail();
                    getChargingStageAndDeadline(resultReceiver);
                    parcel2.writeNoException();
                    return true;
                case 3:
                    boolean zIsAdaptiveChargingEnabled = isAdaptiveChargingEnabled();
                    parcel2.writeNoException();
                    parcel2.writeBoolean(zIsAdaptiveChargingEnabled);
                    return true;
                case 4:
                    String version = getVersion();
                    parcel2.writeNoException();
                    parcel2.writeString(version);
                    return true;
                case 5:
                    int i4 = parcel.readInt();
                    int i5 = parcel.readInt();
                    int i6 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    boolean property = setProperty(i4, i5, i6);
                    parcel2.writeNoException();
                    parcel2.writeBoolean(property);
                    return true;
                case 6:
                    int i7 = parcel.readInt();
                    int i8 = parcel.readInt();
                    ResultReceiver resultReceiver2 = (ResultReceiver) parcel.readTypedObject(ResultReceiver.CREATOR);
                    parcel.enforceNoDataAvail();
                    getProperty(i7, i8, resultReceiver2);
                    parcel2.writeNoException();
                    return true;
                case 7:
                    int i9 = parcel.readInt();
                    int i10 = parcel.readInt();
                    String string = parcel.readString();
                    parcel.enforceNoDataAvail();
                    boolean stringProperty = setStringProperty(i9, i10, string);
                    parcel2.writeNoException();
                    parcel2.writeBoolean(stringProperty);
                    return true;
                case 8:
                    int i11 = parcel.readInt();
                    int i12 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    String stringProperty2 = getStringProperty(i11, i12);
                    parcel2.writeNoException();
                    parcel2.writeString(stringProperty2);
                    return true;
                case 9:
                    long j = parcel.readLong();
                    parcel.enforceNoDataAvail();
                    List<String> relaxationData = getRelaxationData(j);
                    parcel2.writeNoException();
                    parcel2.writeStringList(relaxationData);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }
}
