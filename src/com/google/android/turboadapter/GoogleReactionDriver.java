package com.google.android.turboadapter;

import android.app.ActivityManager;
import android.os.Build;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


class GoogleReactionDriver {
    private static final String TAG = "GoogleReactionDriver";
    Map mReactions;

    GoogleReactionDriver() {
        HashMap map = new HashMap();
        this.mReactions = map;
        map.put("generatePasBugReport", new Function() { // from class: com.google.android.turboadapter.GoogleReactionDriver$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Boolean.valueOf(this.f$0.generatePasBugReport((String) obj));
            }
        });
    }

    public boolean triggerReaction(String str, String str2) {
        if (str == null || str2 == null) {
            Log.e(TAG, "Unable to trigger reaction ( " + str + " ) due to incomplete parameters.");
            return false;
        }
        Function function = (Function) this.mReactions.get(str);
        if (function == null) {
            String str3 = TAG;
            if (Log.isLoggable(str3, 3)) {
                Log.d(str3, "Unsupported reaction '" + str + "' was skipped.");
            }
            return false;
        }
        return ((Boolean) function.apply(str2)).booleanValue();
    }

    
    public boolean generatePasBugReport(String str) {
        return generatePasBugReport(str, "Potential power anomaly; tap to share bugreport");
    }

    private boolean generatePasBugReport(String str, String str2) {
        String str3 = Build.TYPE;
        if (!"eng".equals(str3) && !"userdebug".equals(str3)) {
            Log.e(TAG, "We should never generate a bugreport on a not debug build. (build type: " + str3 + ").");
            return false;
        }
        if (str == null || str2 == null) {
            Log.e(TAG, "Unable to trigger bugreport due to incomplete parameters.");
            return false;
        }
        if (TextUtils.isEmpty(str) || TextUtils.isEmpty(str2)) {
            Log.e(TAG, "Unable to trigger bugreport due to empty Title or shareDescription.");
            return false;
        }
        if (str.length() > 50) {
            Log.e(TAG, "BugTitle should be less than 50 characters.");
            return false;
        }
        if (str2.length() > 150) {
            Log.e(TAG, "ShareDescription should be less than 150 characters");
            return false;
        }
        try {
            ActivityManager.getService().requestInteractiveBugReportWithDescription(str, str2);
            String str4 = TAG;
            if (!Log.isLoggable(str4, 3)) {
                return true;
            }
            Log.d(str4, "GeneratePasBugReport done");
            return true;
        } catch (RemoteException | IllegalArgumentException e) {
            Log.e(TAG, "RequestInteractiveBugReportWithDescription failed.", e);
            return false;
        }
    }
}
