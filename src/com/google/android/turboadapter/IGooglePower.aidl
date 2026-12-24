package com.google.android.turboadapter;

// Method order sets the transaction codes. Do not reorder.
interface IGooglePower {
    void setPowerHints(in String[] hints, int value);
    void setAdaptiveCpuConfig(boolean enabled, in Bundle config);
}
