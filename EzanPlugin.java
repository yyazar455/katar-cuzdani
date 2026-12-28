package com.orjinaladam.katarcuzdani;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONArray;

@CapacitorPlugin(name = "Ezan")
public class EzanPlugin extends Plugin {

    @PluginMethod
    public void scheduleAll(PluginCall call) {
        try {
            JSONArray items = call.getData().optJSONArray("items");
            EzanScheduler.schedule(getContext(), items == null ? "[]" : items.toString());
            JSObject ret = new JSObject();
            ret.put("exact", EzanScheduler.canExact(getContext()));
            call.resolve(ret);
        } catch (Exception e) {
            call.reject("scheduleAll: " + e.getMessage());
        }
    }

    @PluginMethod
    public void cancelAll(PluginCall call) {
        EzanScheduler.cancelAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void testAlarm(PluginCall call) {
        long delay = call.getData().optLong("delay", 3000L);
        boolean sh = call.getData().optBoolean("short", false);
        EzanScheduler.testAlarm(getContext(), delay, sh);
        JSObject ret = new JSObject();
        ret.put("exact", EzanScheduler.canExact(getContext()));
        call.resolve(ret);
    }

    @PluginMethod
    public void play(PluginCall call) {
        try {
            Context c = getContext();
            Intent i = new Intent(c, EzanService.class);
            i.putExtra("title", call.getData().optString("title", "Ezan"));
            i.putExtra("body", call.getData().optString("body", ""));
            i.putExtra("short", call.getData().optBoolean("short", false));
            if (Build.VERSION.SDK_INT >= 26) {
                c.startForegroundService(i);
            } else {
                c.startService(i);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("play: " + e.getMessage());
        }
    }

    @PluginMethod
    public void stop(PluginCall call) {
        Context c = getContext();
        c.stopService(new Intent(c, EzanService.class));
        call.resolve();
    }

    @PluginMethod
    public void isPlaying(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("playing", EzanService.playing);
        call.resolve(ret);
    }
}
