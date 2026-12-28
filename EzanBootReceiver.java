package com.orjinaladam.katarcuzdani;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class EzanBootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent in) {
        try {
            EzanScheduler.reschedule(c);
        } catch (Exception e) {
        }
    }
}
