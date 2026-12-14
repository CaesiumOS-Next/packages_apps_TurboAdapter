package com.google.android.turboadapter;

import android.util.Log;
import com.google.android.turboadapter.poweranomalyservice.proto.PowerDataResult;
import java.util.Optional;


abstract class GooglePowerDataProvider {
    private final String tag;

    abstract Optional getData();

    GooglePowerDataProvider(String str) {
        this.tag = str;
    }

    enum StateName {
        WAKELOCK_ACQUIRED("Acquired"),
        SCAN_TIME_ALL("ScanTimeAll"),
        SCAN_TIME_UNFILTERED("ScanTimeUnfiltered"),
        SCAN_RESULT_COUNT("ScanResultCount"),
        RX_TIME("RxTime"),
        TX_TIME("TxTime"),
        USER_TIME("UserTime"),
        SYSTEM_TIME("SystemTime"),
        TOTAL_TIME("TotalTime");

        private final String name;

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        StateName(String str) {
            this.name = str;
        }
    }

    enum EntityName {
        NULL("(null)"),
        EMPTY("(empty)"),
        UID_PREFIX("UID_"),
        COULOMB_COUNT_UAH("ChargeCounter (uAh)"),
        SUSPEND_ATTEMPT_COUNT("SuspendAttemptCount"),
        FAILED_SUSPEND_COUNT("FailedSuspendCount"),
        SHORT_SUSPEND_COUNT("ShortSuspendCount"),
        TOTAL_SUSPEND_TIME("TotalSuspendTimeMillis"),
        GOOD_SUSPEND_TIME("GoodSuspendTimeMillis"),
        SHORT_SUSPEND_TIME("ShortSuspendTimeMillis"),
        SUSPEND_OVERHEAD_TIME("SuspendOverheadTimeMillis"),
        FAILED_SUSPEND_OVERHEAD_TIME("FailedSuspendOverheadTimeMillis"),
        NEW_BACKOFF_COUNT("NewBackoffCount"),
        BACKOFF_CONTINUE_COUNT("BackoffContinueCount"),
        SLEEP_TIME("SleepTimeMillis"),
        SHORT_SUSPEND_THRESHOLD_TIME("ShortSuspendThresholdMillis");

        private final String name;

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        EntityName(String str) {
            this.name = str;
        }
    }

    static String createUidName(int i) {
        return String.format("%s%d", EntityName.UID_PREFIX, Integer.valueOf(i));
    }

    Optional retrieveData() {
        if (Log.isLoggable(this.tag, 3)) {
            Log.d(this.tag, "Retrieving data begin");
        }
        Optional data = getData();
        int powerDataCount = data.isPresent() ? ((PowerDataResult) data.get()).getPowerDataCount() : 0;
        if (Log.isLoggable(this.tag, 3)) {
            Log.d(this.tag, "Retrieving data end: count=" + powerDataCount);
        }
        return data;
    }
}
