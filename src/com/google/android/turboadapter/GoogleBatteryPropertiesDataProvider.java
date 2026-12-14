package com.google.android.turboadapter;

import android.os.BatteryProperty;
import android.os.IBatteryPropertiesRegistrar;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.util.Log;
import com.google.android.turboadapter.poweranomalyservice.proto.EntityType;
import com.google.android.turboadapter.poweranomalyservice.proto.Id;
import com.google.android.turboadapter.poweranomalyservice.proto.KeyedPowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerData;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import com.google.android.turboadapter.poweranomalyservice.proto.Scalar;
import java.util.Optional;


class GoogleBatteryPropertiesDataProvider extends GooglePowerDataProvider {
    GoogleBatteryPropertiesDataProvider() {
        super("GoogleBatteryPropertiesDataProvider");
    }

    @Override // com.google.android.turboadapter.GooglePowerDataProvider
    public Optional getData() {
        try {
            IBatteryPropertiesRegistrar iBatteryPropertiesRegistrarAsInterface = IBatteryPropertiesRegistrar.Stub.asInterface(ServiceManager.waitForService("batteryproperties"));
            if (iBatteryPropertiesRegistrarAsInterface == null) {
                Log.e("GoogleBatteryPropertiesDataProvider", "IBatteryPropertiesRegistrar is not supported!");
                return Optional.empty();
            }
            BatteryProperty batteryProperty = new BatteryProperty();
            if (iBatteryPropertiesRegistrarAsInterface.getProperty(1, batteryProperty) != 0) {
                Log.e("GoogleBatteryPropertiesDataProvider", "Failed to read ChargeCounter from BatteryProperties.");
                return Optional.empty();
            }
            long j = batteryProperty.getLong();
            return Optional.of((PowerDataResult) PowerDataResult.newBuilder().addPowerData(KeyedPowerData.newBuilder().setId(Id.newBuilder().setEntityType(EntityType.PWR_ENT_COULOMB_COUNTER).setEntityName(GooglePowerDataProvider.EntityName.COULOMB_COUNT_UAH.toString()).setTimestamp(SystemClock.elapsedRealtime())).setData(PowerData.newBuilder().setScalar(Scalar.newBuilder().setValue(j)))).build());
        } catch (RemoteException e) {
            Log.e("GoogleBatteryPropertiesDataProvider", "Failed to read data from BatteryPropertiesRegistrar:", e);
            return Optional.empty();
        }
    }
}
