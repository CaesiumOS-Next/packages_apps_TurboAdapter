package com.google.android.turboadapter;

// Method order sets the transaction codes. Do not reorder.
interface IGoogleAnomalyService {
    byte[] collectPowerData(in int[] types);
    boolean triggerReaction(String reaction, String parameter);
    int getTurboAdapterVersion();
}
