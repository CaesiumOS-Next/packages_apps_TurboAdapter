package vendor.google.google_battery;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;


public class ChargingStage implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: vendor.google.google_battery.ChargingStage.1
        @Override // android.os.Parcelable.Creator
        public ChargingStage createFromParcel(Parcel parcel) {
            ChargingStage chargingStage = new ChargingStage();
            chargingStage.readFromParcel(parcel);
            return chargingStage;
        }

        @Override // android.os.Parcelable.Creator
        public ChargingStage[] newArray(int i) {
            return new ChargingStage[i];
        }
    };
    public int deadlineSecs = 0;
    public String stage;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeString(this.stage);
        parcel.writeInt(this.deadlineSecs);
        int iDataPosition2 = parcel.dataPosition();
        parcel.setDataPosition(iDataPosition);
        parcel.writeInt(iDataPosition2 - iDataPosition);
        parcel.setDataPosition(iDataPosition2);
    }

    public final void readFromParcel(Parcel parcel) {
        int iDataPosition = parcel.dataPosition();
        int i = parcel.readInt();
        try {
            if (i < 4) {
                throw new BadParcelableException("Parcelable too small");
            }
            if (parcel.dataPosition() - iDataPosition < i) {
                this.stage = parcel.readString();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.deadlineSecs = parcel.readInt();
                    if (iDataPosition > Integer.MAX_VALUE - i) {
                        throw new BadParcelableException("Overflow in the size of parcelable");
                    }
                } else if (iDataPosition > Integer.MAX_VALUE - i) {
                    throw new BadParcelableException("Overflow in the size of parcelable");
                }
            } else if (iDataPosition > Integer.MAX_VALUE - i) {
                throw new BadParcelableException("Overflow in the size of parcelable");
            }
            parcel.setDataPosition(iDataPosition + i);
        } catch (Throwable th) {
            if (iDataPosition > Integer.MAX_VALUE - i) {
                throw new BadParcelableException("Overflow in the size of parcelable");
            }
            parcel.setDataPosition(iDataPosition + i);
            throw th;
        }
    }
}
