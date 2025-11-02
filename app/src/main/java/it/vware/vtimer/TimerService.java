package it.vware.vtimer;

import static java.util.concurrent.TimeUnit.SECONDS;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.core.app.NotificationCompat;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import it.vware.vtimer.item.MusicItem;
import it.vware.vtimer.item.TimerItem;

public class TimerService extends Service {
  private static final String TAG = TimerService.class.getSimpleName();

  public static final String CHANNEL_ID = "ForegroundServiceChannel";
  private static final int SERVICE_ID = 1337;

  private static TimerItem askedTI, workTI;
  private static int secondsTotal = 5;
  private static Ringtone ringtoneT1, ringtoneL1, ringtoneL2, ringtoneEnd;
  private static MediaPlayer mpMusic;
  private ArrayList<MusicItem> trackList;
  private static int trackListIdx = 0;
  private long startMillis = 0;
  private int secondsElapsed = 0;
  private final IBinder iBinder = new LocalBinder();
  private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
  private ScheduledFuture<?> scheduledFuture;

  public TimerService() {
  }

  private final Runnable myRunnable = new Runnable() {
    public void run() {
      Thread soundThread;
      secondsElapsed++;
      long millisDelta = (System.currentTimeMillis() - startMillis) - secondsElapsed * 1000L;
      //MainActivity.writeLog(TAG,"| elapsed / total: " + secondsElapsed + "/" +  secondsTotal +" d: " + millisDelta );
      if (millisDelta > 500) {
        MainActivity.writeLog(TAG, "Service myRunnable DELTA = " + millisDelta);
      }
      if (secondsElapsed >= secondsTotal) {
        scheduledFuture.cancel(true);
        MainActivity.writeLog(TAG, VApp.getTimeString(secondsElapsed) + " sec. elapsed: cancelled");
        return;
      }
      //timing management
      switch (workTI.getPhase()) {
        case TimerItem.PHASE_T0:  // starting delay
          if (workTI.decAndGetT0Sec() > 0) return;
          if (ringtoneL2 != null) {
            soundThread = new Thread(() -> ringtoneL2.play());
            soundThread.start();
            MainActivity.writeLog(TAG, VApp.getTimeString(secondsElapsed) + " RingtoneL2 played for T0 elapsed");
          }
          workTI.setPhase(TimerItem.PHASE_T1);
          playNextMusic();
          break;
        case TimerItem.PHASE_T1:  //Base count
          if (workTI.decAndGetT1Sec() > 0) return;
          if (workTI.getT2Sec() > 0) {
            if (ringtoneT1 != null) {
              soundThread = new Thread(() -> ringtoneT1.play());
              soundThread.start();
              MainActivity.writeLog(TAG, VApp.getTimeString(secondsElapsed) + " RingtoneT1 played");
            }
            workTI.setPhase(TimerItem.PHASE_T2);
            return;
          } else {
            if (workTI.decAndGetL1Loops() > 0) {
              workTI.setT1Sec(askedTI.getT1Sec());
              if (ringtoneL1 != null) {
                soundThread = new Thread(() -> ringtoneL1.play());
                soundThread.start();
                MainActivity.writeLog(TAG, VApp.getTimeString(secondsElapsed) + " RingtoneL1 played");
                if (workTI.getMusicChange() == TimerItem.CHANGE_ON_REPETITION) {
                  playNextMusic();
                }
              }
              return;
            } //else
            decLoop2();
          }
          break;
        case TimerItem.PHASE_T2:
          if (workTI.decAndGetT2Sec() > 0) return;
          if (workTI.decAndGetL1Loops() > 0) {
            workTI.setT1Sec(askedTI.getT1Sec());
            workTI.setT2Sec(askedTI.getT2Sec());
            workTI.setPhase(TimerItem.PHASE_T1);
            if (ringtoneL1 != null) {
              soundThread = new Thread(() -> ringtoneL1.play());
              soundThread.start();
              if (workTI.getMusicChange() == TimerItem.CHANGE_ON_REPETITION) {
                playNextMusic();
              }
            }
            return;
          }
          //writeLog("Service myRunnable PHASE_T2 ending L1=" +workTI.getL1Loops() + " L2=" +workTI.getL2Loops());
          decLoop2();
          break;
        case TimerItem.PHASE_L2PAUSE:
          if (workTI.decAndGetL2Pause() > 0) return;
          decLoop2();
          break;
      } //switch
    }
  };

  private void decLoop2() {
    Thread soundThread;
    if (workTI.getL2Pause() > 0) {
      workTI.setPhase(TimerItem.PHASE_L2PAUSE);
      if (ringtoneL2 != null) {
        soundThread = new Thread(() -> ringtoneL2.play());
        soundThread.start();
        //writeLog(VApp.getTimeString(secondsElapsed) + " decLoop2 RingtoneL2 played");
      }
      return;
    }
    workTI.setPhase(TimerItem.PHASE_T1);
    if (workTI.decAndGetL2Loops() > 0) {
      workTI.setT1Sec(askedTI.getT1Sec());
      workTI.setT2Sec(askedTI.getT2Sec());
      workTI.setL1Loops(askedTI.getL1Loops());
      workTI.setL2Pause(askedTI.getL2Pause());
      if (ringtoneL2 != null) {
        soundThread = new Thread(() -> ringtoneL2.play());
        soundThread.start();
        MainActivity.writeLog(TAG, VApp.getTimeString(secondsElapsed) + " RingtoneL2 played");
      }
      if (workTI.getMusicChange() == TimerItem.CHANGE_ON_CYCLE
          || workTI.getMusicChange() == TimerItem.CHANGE_ON_REPETITION) {
        playNextMusic();
      }
      return;
    }
    //if (ringtoneEnd != null)   //never reached: MainActivity stop service
    MainActivity.writeLog(TAG,"Stop from decloop");
    stopTimer();
  }

  public TimerItem getStatus() {
    int rt = askedTI.getTotalTime() - secondsElapsed;
    if (rt == 0) {
      if (ringtoneEnd != null) {  //never reached: MainActivity stop service
        Thread soundThread = new Thread(() -> ringtoneEnd.play());
        soundThread.start();
        MainActivity.writeLog(TAG, VApp.getTimeString(secondsElapsed) + " RingtoneEnd played");
      }
    }
    workTI.setRemainingTime(rt);
    return workTI;
  }

  public void stopTimer() {
    MainActivity.writeLog(TAG, "Service stopped: Total time= " + (System.currentTimeMillis() - startMillis) + " ms");
    scheduledFuture.cancel(true);
    stopSelf();
  }

  //------------------//
  // --- OVERRIDES ---//
  //------------------//

  @Override
  public void onCreate() {
    super.onCreate();
  }

  @Override
  public int onStartCommand(Intent intent, int flags, int startId) {
    askedTI = (TimerItem) intent.getSerializableExtra("TimerItem");
    if (askedTI == null) {
      MainActivity.writeLog(TAG, "Service started with no TimerItem");
      return START_NOT_STICKY;
    }
    trackList = askedTI.getTrackList();
    workTI = new TimerItem(askedTI);
    // Ringtones assignment
    if (workTI.getT1Sound() == null || workTI.getT1Sound().isEmpty()) {
      ringtoneT1 = null;
    } else {
      ringtoneT1 = RingtoneManager.getRingtone(this.getBaseContext(), Uri.parse(workTI.getT1Sound()));
    }
    if (workTI.getL1Sound() == null || workTI.getL1Sound().isEmpty()) {
      ringtoneL1 = null;
    } else {
      ringtoneL1 = RingtoneManager.getRingtone(this.getBaseContext(), Uri.parse(workTI.getL1Sound()));
    }
    if (workTI.getL2Sound() == null || workTI.getL2Sound().isEmpty()) {
      ringtoneL2 = null;
    } else {
      ringtoneL2 = RingtoneManager.getRingtone(this.getBaseContext(), Uri.parse(workTI.getL2Sound()));
    }
    if (workTI.getEndSound() == null || workTI.getEndSound().isEmpty()) {
      ringtoneEnd = null;
    } else {
      ringtoneEnd = RingtoneManager.getRingtone(this.getBaseContext(), Uri.parse(workTI.getEndSound()));
    }
    // Music assignment and play
    if (workTI.getT0Sec() == 0) {
      playNextMusic();
    }
    // Timing assignment
    secondsTotal = workTI.getTotalTime();
    if (workTI.getT0Sec() > 0) {
      workTI.setPhase(TimerItem.PHASE_T0);
    } else {
      workTI.setPhase(TimerItem.PHASE_T1);
    }
    MainActivity.writeLog(TAG, "Started for " + secondsTotal + " seconds");
    //buildNotification
    NotificationChannel serviceChannel = new NotificationChannel(CHANNEL_ID, "Foreground Service Channel", NotificationManager.IMPORTANCE_DEFAULT);
    NotificationManager manager = getSystemService(NotificationManager.class);
    manager.createNotificationChannel(serviceChannel);
    Intent notificationIntent = new Intent(getBaseContext(),TimerService.class);  //it should be MainActiuity.class but chrashes app
    PendingIntent pendingIntent = PendingIntent.getActivity(getBaseContext(), 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
    Notification notification = new NotificationCompat.Builder(getBaseContext(), CHANNEL_ID)
        //.setContentTitle(getString(R.string.app_name) + (VApp.appInfo != null ? " " + VApp.appInfo.versionName : ""))
        .setContentText(String.format(getString(R.string.app_notification), askedTI.getName()))
        .setSmallIcon(R.drawable.baseline_hourglass_top_24)
        .setContentIntent(pendingIntent)
        .setSilent(true)
        .build();
    //start foreground service
    startForeground(SERVICE_ID, notification);
    return START_NOT_STICKY;
    //return super.onStartCommand(intent, flags, startId);
  }

  @Override
  public IBinder onBind(Intent intent) {
    //writeLog("Service binded");
    return iBinder;
  }

  @Override
  public boolean onUnbind(Intent intent) {
    MainActivity.writeLog(TAG,"Service: onUnbind");
    stopTimer();
    mpMusicStop();
    if (mpMusic !=null) {
      mpMusic.release();
    }
    mpMusic = null;
    return super.onUnbind(intent);
  }

  public class LocalBinder extends Binder {
    TimerService getService() {
      startMillis = System.currentTimeMillis();
      secondsElapsed = 0;
      scheduledFuture = executor.scheduleAtFixedRate(myRunnable, 1, 1, SECONDS);
      return TimerService.this;
    }
  }

  //------------------------------------------------------
  // --- MUSIC ROUTINES
  //------------------------------------------------------

  private void mpMusicStop() {
    if (mpMusic != null) {
      Thread thread1 = new Thread(() -> {
        try {
          while (mpMusic.isPlaying()) {
            mpMusic.stop();
          }
        } catch (Exception ignored) {
        }
      });
      thread1.start();
    }
  }

  public void playNextMusic() {
    if (trackList == null || trackList.isEmpty()) {
      String msg = "Service trackList is null";
      MainActivity.writeLog(TAG, msg);
      return;
    }
    mpMusicStop();
    for (; trackListIdx <= trackList.size(); trackListIdx++) {
      if (trackListIdx == trackList.size()) {
        trackListIdx = 0;
      }
      MusicItem mi = trackList.get(trackListIdx++);
      if (mi != null && mi.isSelected() && mi.getData() != null) {
        workTI.setMusicTitle(mi.getTitle() + " - " + mi.getArtist());
        mpMusic = new MediaPlayer();
        mpMusic.setLooping(false);
        mpMusic.setWakeMode(this.getBaseContext(), PowerManager.PARTIAL_WAKE_LOCK);
        mpMusic.setOnPreparedListener(mp -> mpMusic.start());
        mpMusic.setOnCompletionListener(mp -> playNextMusic());
        try {
          mpMusic.setDataSource(this.getBaseContext(), Uri.parse(mi.getData()));
          mpMusic.prepareAsync();
          break;
        } catch (Exception e) {
          MainActivity.writeLog(TAG, "playNextMusic exception: " + e.getMessage());
        }
        break;
      }
    }
  }


}