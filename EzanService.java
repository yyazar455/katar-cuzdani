package com.orjinaladam.katarcuzdani;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

public class EzanService extends Service {
    static final String ACTION_STOP = "com.orjinaladam.katarcuzdani.EZAN_STOP";
    static final String CH = "ezan_play";
    static volatile boolean playing = false;
    private MediaPlayer mp;
    private PowerManager.WakeLock wl;

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public int onStartCommand(Intent in, int flags, int startId) {
        if (in != null && ACTION_STOP.equals(in.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        String title = in != null ? in.getStringExtra("title") : null;
        String body = in != null ? in.getStringExtra("body") : null;
        boolean sh = in != null && in.getBooleanExtra("short", false);
        if (title == null) title = "Ezan vakti";
        if (body == null) body = "";
        try {
            startAsForeground(title, body);
        } catch (Exception e) {
        }
        play(sh);
        return START_NOT_STICKY;
    }

    private void startAsForeground(String title, String body) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CH, "Ezan \u00e7alarken", NotificationManager.IMPORTANCE_LOW);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
        int icon = getResources().getIdentifier("ic_stat_vakit", "drawable", getPackageName());
        if (icon == 0) icon = android.R.drawable.ic_lock_silent_mode_off;
        Intent stop = new Intent(this, EzanService.class);
        stop.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stop, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent openPi = null;
        if (open != null) {
            openPi = PendingIntent.getActivity(this, 2, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(this, CH);
        } else {
            b = new Notification.Builder(this);
        }
        b.setSmallIcon(icon);
        b.setContentTitle(title);
        b.setContentText(body.length() > 0 ? body : "Ezan \u00e7al\u0131yor");
        b.setOngoing(true);
        b.addAction(icon, "Durdur", stopPi);
        if (openPi != null) b.setContentIntent(openPi);
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(77, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(77, n);
        }
    }

    private void play(boolean sh) {
        releasePlayer();
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "katar:ezan");
                wl.acquire(60000L);
            }
            int res = getResources().getIdentifier(sh ? "ezan_kisa" : "ezan_sesi", "raw", getPackageName());
            if (res == 0) {
                stopSelf();
                return;
            }
            AssetFileDescriptor afd = getResources().openRawResourceFd(res);
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer m) {
                    stopSelf();
                }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer m, int what, int extra) {
                    stopSelf();
                    return true;
                }
            });
            mp.prepare();
            mp.start();
            playing = true;
        } catch (Exception e) {
            stopSelf();
        }
    }

    private void releasePlayer() {
        try {
            if (mp != null) {
                try {
                    mp.stop();
                } catch (Exception e) {
                }
                mp.release();
            }
        } catch (Exception e) {
        }
        mp = null;
        try {
            if (wl != null && wl.isHeld()) wl.release();
        } catch (Exception e) {
        }
        wl = null;
        playing = false;
    }

    @Override
    public void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }
}
