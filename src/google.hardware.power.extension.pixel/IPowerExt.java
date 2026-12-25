package google.hardware.power.extension.pixel;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;


public interface IPowerExt extends IInterface {
    public static final String DESCRIPTOR = "google$hardware$power$extension$pixel$IPowerExt".replace('$', '.');

    void setBoost(String str, int i) throws RemoteException;

    public abstract class Stub extends Binder implements IPowerExt {
        public static IPowerExt asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IPowerExt.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IPowerExt)) {
                return (IPowerExt) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        static final class Proxy implements IPowerExt {
            private IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // google.hardware.power.extension.pixel.IPowerExt
            public void setBoost(String str, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IPowerExt.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(3, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }
        }
    }
}
