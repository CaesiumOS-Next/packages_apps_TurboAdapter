package com.google.android.turboadapter;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import android.util.Log;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;


public abstract class TurboAdapterAccessChecker {
    static final String TURBO_DEV_KEY_DIGEST = "ad8492cd5a8899a35a9147f9e5d3b005ab8fdcef93b48c3b59df8c2296364784";
    static final String TURBO_PACKAGE_NAME = "com.google.android.apps.turbo";
    static final String TURBO_PROD_KEY_DIGEST = "c91e8c545ff5f8ba6371bd88ba19fc26841d9ba5f4aea47b8f381df2b4d1ea41";

    // TODO: SHA-256 (lowercase hex, no colons) of the certificate that signs your Turbo build.
    // Left empty it matches nothing.
    static final String TURBO_ROM_KEY_DIGEST = "";

    public static boolean isCallerAllowed(Context context, int i) {
        PackageManager packageManager = context.getPackageManager();
        String[] packagesForUid = packageManager.getPackagesForUid(i);
        if (packagesForUid == null || packagesForUid.length == 0) {
            Log.e("TurboAdapterAccessChecker", "No packages found for caller; denying access");
            return false;
        }
        if (!Arrays.asList(packagesForUid).contains(TURBO_PACKAGE_NAME)) {
            Log.e("TurboAdapterAccessChecker", "Denying access to unknown package: " + Arrays.toString(packagesForUid));
            return false;
        }
        try {
            SigningInfo signingInfo = packageManager.getPackageInfo(TURBO_PACKAGE_NAME, 134217728).signingInfo;
            if (signingInfo.hasMultipleSigners()) {
                Log.e("TurboAdapterAccessChecker", "Packages with multiple signers are not supported; denying access");
                return false;
            }
            Signature[] signingCertificateHistory = signingInfo.getSigningCertificateHistory();
            if (signingCertificateHistory == null || signingCertificateHistory.length < 1) {
                Log.e("TurboAdapterAccessChecker", "Unable to get signing certificate history; denying access");
                return false;
            }
            ArrayList arrayList = new ArrayList();
            for (Signature signature : signingCertificateHistory) {
                String strSignatureToSha256 = signatureToSha256(signature);
                if (TURBO_ROM_KEY_DIGEST.equals(strSignatureToSha256)) {
                    return true;
                }
                if (TURBO_PROD_KEY_DIGEST.equals(strSignatureToSha256)) {
                    return true;
                }
                if (allowDevSigned() && TURBO_DEV_KEY_DIGEST.equals(strSignatureToSha256)) {
                    return true;
                }
                arrayList.add(strSignatureToSha256);
            }
            Log.e("TurboAdapterAccessChecker", "Denying access to package with unknown signature(s): " + arrayList);
            return false;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("TurboAdapterAccessChecker", "Unable to find package information for client; denying access", e);
            return false;
        }
    }

    private static String signatureToSha256(Signature signature) {
        byte[] byteArray = signature.toByteArray();
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(byteArray);
            return bytesToHex(messageDigest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static String bytesToHex(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bArr) {
            sb.append("0123456789abcdef".charAt((b & 255) >>> 4));
            sb.append("0123456789abcdef".charAt(b & 15));
        }
        return new String(sb);
    }

    private static boolean allowDevSigned() {
        return ("user".equals(Build.TYPE) && isReleaseKeysBuild()) ? false : true;
    }

    private static boolean isReleaseKeysBuild() {
        for (String str : Build.TAGS.split(",")) {
            if ("release-keys".equals(str.trim())) {
                return true;
            }
        }
        return false;
    }
}
