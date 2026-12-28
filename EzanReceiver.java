package com.orjinaladam.katarcuzdani;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class EzanReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent in) {
        try {
            Intent s = new Intent(c, EzanService.class);
            s.putExtra("title", in.getStringExtra("title"));
            s.putExtra("body", in.getStringExtra("body"));
            s.putExtra("short", in.getBooleanExtra("short", false));
            if (Build.VERSION.SDK_INT >= 26) {
                c.startForegroundService(s);
            } else {
                c.startService(s);
            }
        } catch (Exception e) {
        }
    }
}
