package it.vware.vtimer;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceManager;

import it.vware.vtimer.item.MusicItem;
import it.vware.vtimer.item.TimerItem;
import it.vware.vtimer.lib.Media;
import it.vware.vtimer.lib.Permission;

public class MainActivity extends AppCompatActivity {

  private static final int STATE_WAIT = 0;
  private static final int STATE_TIMING = 1;
  private static final int STATE_PAUSE = 2;

  private static int state = STATE_WAIT;
  private static TimerService timerService;
  private static boolean isBound = false;
  private static PowerManager.WakeLock wakeLock;
  private static TimerItem askedTI, workTI;

  private Context mainContext;
  private AudioManager audioManager;
  private int musicVolume;
  private boolean fading = false;
  private ImageView ivMCR, ivMCC, ivMCI, ivMusicVolume;
  private SeekBar sbMusicVolume;
  private ImageButton btnStart;
  private LinearLayout llCommands;
  private ProgressBar progressBarLoad;
  private Menu mainMenu;
  private ImageView ivBkgrnd, ivSplash;
  private TextView tvActiveTimer, tvT1Label, tvT1Value, tvL1Value, tvL2Value, tvTimeToEnd, tvMusicPlaying;
  private boolean setting_screenOn, setting_flightMode;
  private static boolean splashRemove = true;

  private final Handler myHandler = new Handler();
  private static Timer myTimer;

  private static String logData = "";

  //------------------------------------------------------
  // --- INTERNAL ROUTINES
  //------------------------------------------------------

  public static void writeLog(String tag, String msg) {
    logData += tag + ": " + msg + "\r\n";
    Log.e(tag, msg);
  }

  public static String getLog() {
    return logData;
  }

  private void writeLog(String msg) {
    writeLog("MainActivity", msg);
  }

  private final ServiceConnection serviceConnection = new ServiceConnection() {
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
      TimerService.LocalBinder binder = (TimerService.LocalBinder) service;
      timerService = binder.getService();
      isBound = true;
      if (myTimer != null) {
        myTimer.cancel();
      }
      myTimer = new Timer();
      myTimer.schedule(new TimerTask() {
        @Override
        public void run() {
          myHandler.post(updateGuiRunnable);
        }
      }, 0, 500);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
      isBound = false;
      writeLog("Main onServiceDisconnected");
    }
  };

  final Runnable updateGuiRunnable = new Runnable() {
    public void run() {
      workTI = timerService.getStatus();
      if (workTI.getRemainingTime() == 0) {
        state = STATE_WAIT;
        workTI = new TimerItem(askedTI);
        stopTiming();
      }
      updateGUI();
    }
  };

  private void stopTiming() {
    if (myTimer != null) {
      myTimer.cancel();
      myTimer = null;
    }
    if (isBound) {
      unbindService(serviceConnection);
      isBound = false;
    }
    if (wakeLock != null && wakeLock.isHeld()) {
      wakeLock.release();
    }
    if (setting_screenOn) {
      getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
  }

  private void startTimerService() {
    if (wakeLock == null) {
      PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
      wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "vTimer:start");
    }
    if (wakeLock != null && !wakeLock.isHeld()) {
      wakeLock.acquire(workTI.getTotalTime() * VApp.ONE_SECOND);
    }
    if (setting_screenOn) {
      getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    Intent intent = new Intent(mainContext, TimerService.class);
    intent.putExtra("TimerItem", workTI);
    startForegroundService(intent);
    bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
  }


  private void updateGUI() {
    if (mainMenu != null) {
      mainMenu.findItem(R.id.main_menu_chooser).setVisible(state != STATE_TIMING);
      mainMenu.findItem(R.id.main_menu_edit).setVisible(state != STATE_TIMING && workTI.getId() != 0);
      mainMenu.findItem(R.id.main_menu_about).setVisible(state != STATE_TIMING);
      mainMenu.findItem(R.id.main_menu_settings).setVisible(state != STATE_TIMING);
      mainMenu.findItem(R.id.main_menu_show_log).setVisible(state != STATE_TIMING);
    }
    if (workTI.getId() == 0) {
      ivSplash.setVisibility(View.VISIBLE);
      ivBkgrnd.setVisibility(View.VISIBLE);
      llCommands.setVisibility(View.INVISIBLE);
    } else {
      String msg;
      ivSplash.setVisibility(View.INVISIBLE);
      ivBkgrnd.setVisibility(View.INVISIBLE);
      llCommands.setVisibility(View.VISIBLE);
      tvActiveTimer.setText(workTI.getName());
      switch (workTI.getPhase()) {
        case TimerItem.PHASE_T0:
          tvT1Label.setText(getString(R.string.main_T0Label));
          msg = VApp.getTimeString(workTI.getT0Sec());
          tvT1Value.setText(msg);
          break;
        case TimerItem.PHASE_T1:
          tvT1Label.setText(getString(R.string.main_T1Label));
          msg = VApp.getTimeString(workTI.getT1Sec());
          tvT1Value.setText(msg);
          if (workTI.getT1Sec() == workTI.getFadingTime() && workTI.getT2Sec() == 0) {
            fadingOutTest();
          }
          break;
        case TimerItem.PHASE_T2:
          tvT1Label.setText(getString(R.string.main_T2Label));
          msg = VApp.getTimeString(workTI.getT2Sec());
          tvT1Value.setText(msg);
          if (workTI.getT2Sec() == workTI.getFadingTime()) {
            fadingOutTest();
          }
          break;
        case TimerItem.PHASE_L2PAUSE:
          tvT1Label.setText(getString(R.string.main_L2PauseLabel));
          msg = VApp.getTimeString(workTI.getL2Pause());
          tvT1Value.setText(msg);
          break;
      }
      ivMCR.setVisibility(View.INVISIBLE);
      ivMCC.setVisibility(View.INVISIBLE);
      ivMCI.setVisibility(View.INVISIBLE);
      if (workTI.getPlayListId() != TimerItem.PLAYLIST_NONE) {
        switch (workTI.getMusicChange()) {
          case TimerItem.CHANGE_ON_REPETITION:
            ivMCR.setVisibility(View.VISIBLE);
            break;
          case TimerItem.CHANGE_ON_CYCLE:
            ivMCC.setVisibility(View.VISIBLE);
            break;
          case TimerItem.CHANGE_ON_ITEM:
            ivMCI.setVisibility(View.VISIBLE);
            break;
        }
      }
      tvTimeToEnd.setText(VApp.getTimeString(workTI.getRemainingTime()));
      switch (state) {
        case STATE_WAIT:
          btnStart.setImageResource(android.R.drawable.ic_media_play);
          btnStart.setVisibility(View.VISIBLE);
          tvMusicPlaying.setText("");
          msg = "" + workTI.getL1Loops();
          tvL1Value.setText(msg);
          msg = "" + workTI.getL2Loops();
          tvL2Value.setText(msg);
          msg = "";
          tvMusicPlaying.setText(msg);
          break;
        case STATE_PAUSE:
          btnStart.setImageResource(android.R.drawable.ic_media_play);
          msg = "" + (workTI.getL1Loops() - 1);
          tvL1Value.setText(msg);
          msg = "" + (workTI.getL2Loops() - 1);
          tvL2Value.setText(msg);
          msg = "";
          tvMusicPlaying.setText(msg);
          break;
        case STATE_TIMING:
          btnStart.setImageResource(android.R.drawable.ic_media_pause);
          tvMusicPlaying.setText(workTI.getMusicTitle());
          if (workTI.getL1Loops() > 0)
            msg = "" + (workTI.getL1Loops() - 1);
          else
            msg = "0";  // special for L2pause timing
          tvL1Value.setText(msg);
          msg = "" + (workTI.getL2Loops() - 1);
          tvL2Value.setText(msg);
          tvMusicPlaying.setText(workTI.getMusicTitle());
          break;
      }
    }
  }

  //------------------------------------------------------
  // --- MUSIC FADING ROUTINES
  //------------------------------------------------------

  private void fadingOutTest() { // called if workTI.getFadingTime() > 0
    if (fading || workTI.getFadingTime() == 0 || workTI.getMusicChange() == TimerItem.CHANGE_ON_ITEM) {
      return;
    }
    // we are in fading interval: is the right phase?
    if (workTI.getMusicChange() == TimerItem.CHANGE_ON_REPETITION) {
      fading = true;
    } else if (workTI.getMusicChange() == TimerItem.CHANGE_ON_CYCLE && workTI.getL1Loops() == 1) {  //to be decremented
      fading = true;
    } else {
      return;
    }
    long fadingTime = workTI.getFadingTime();
    //Calculate volume steps for fading out in requested time
    musicVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
    long fadingMsStep = fadingTime * 1000 / (musicVolume - 1);
    //writeLog("--- Fading down from " + musicVolume + " in " + fadingTime + " sec = " + fadingMsStep + "ms steps");
    new CountDownTimer(fadingTime * 1000, fadingMsStep) {
      private int currenMusicVolume = musicVolume;

      public void onTick(long millisUntilFinished) {
        currenMusicVolume--;
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, currenMusicVolume, 0);
        //writeLog("volume: " + currenMusicVolume + " ms: " + System.currentTimeMillis());
      }

      public void onFinish() {
        fading = false;
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, musicVolume, 0);
        writeLog("ended");
      }
    }.start();
  }

  //------------------------------------------------------
  // --- MUSIC ROUTINES
  //------------------------------------------------------

  private void tracksRead() {
    progressBarLoad.setVisibility(View.VISIBLE);
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    ArrayList<MusicItem> trackList = Media.getMusicFromPlaylist(mainContext, askedTI.getPlayListId());
    if (trackList == null || trackList.isEmpty()) {
      getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
      progressBarLoad.setVisibility(View.INVISIBLE);
      Toast.makeText(mainContext, mainContext.getString(R.string.main_no_music_items), Toast.LENGTH_SHORT).show();
      return;
    }
    if (askedTI.isMusicShuffle()) {
      Collections.shuffle(trackList, new Random(System.nanoTime()));
    }
    for (int ii = 0; ii < trackList.size(); ii++) {
      trackList.get(ii).setSelected(true);
    }
    // If music change on repetition / cycle, deselect shorter items
    String msg;
    if (askedTI.getMusicChange() == TimerItem.CHANGE_ON_REPETITION
        || askedTI.getMusicChange() == TimerItem.CHANGE_ON_CYCLE) {
      int selectedItems = getSelectedItems(trackList);
      askedTI.setTrackList(trackList);
      msg = selectedItems + " " + getString(R.string.main_foundItemsLongEnough);
    } else {
      askedTI.setTrackList(trackList);
      msg = trackList.size() + " " + getString(R.string.main_foundItems);
    }
    writeLog(msg);
    Toast.makeText(mainContext, msg, Toast.LENGTH_SHORT).show();
    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    progressBarLoad.setVisibility(View.INVISIBLE);
  }

  private static int getSelectedItems(ArrayList<MusicItem> trackList) {
    int minLength;
    if (askedTI.getMusicChange() == TimerItem.CHANGE_ON_REPETITION) {
      if (askedTI.isEnhanced()) {
        minLength = askedTI.getT1Sec() + askedTI.getT2Sec();
      } else {
        minLength = askedTI.getT1Sec();
      }
    } else {  //change on cycle
      if (askedTI.isEnhanced()) {
        minLength = (askedTI.getT1Sec() + askedTI.getT2Sec()) * askedTI.getL1Loops();
      } else {
        minLength = askedTI.getT1Sec() * askedTI.getL1Loops();
      }
    }
    int selectedItems = 0;
    for (int ii = 0; ii < trackList.size(); ii++) {
      MusicItem mi = trackList.get(ii);
      mi.setSelected(mi.getDuration() >= minLength);
      selectedItems++;
    }
    return selectedItems;
  }

  //------------------------------------------------------
  // --- INTERNAL EVENT ROUTINES
  //------------------------------------------------------

  private final ImageView.OnClickListener imageViewOnClickListener = v -> {
    if (state == STATE_TIMING) {
      timerService.playNextMusic();
    }
  };

  private final View.OnClickListener btnOnClickListener = new View.OnClickListener() {
    @Override
    public void onClick(View v) {
      switch (state) {
        case STATE_WAIT:  // Ready to go
          if (setting_flightMode) {
            new AlertDialog.Builder(mainContext)
                .setTitle(R.string.main_startDialog_title)
                .setMessage(R.string.main_startDialog_message)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.ok, (dialog, whichButton) -> {
                  //--- Start confirmed ---
                  state = STATE_TIMING;
                  btnStart.setImageResource(android.R.drawable.ic_media_pause);
                  startTimerService();
                })
                .setOnCancelListener(dialog -> {
                })
                .show();
          } else {
            state = STATE_TIMING;
            btnStart.setImageResource(android.R.drawable.ic_media_pause);
            startTimerService();
          }
          break;
        case STATE_TIMING:
          new AlertDialog.Builder(mainContext)
              .setTitle(R.string.main_stopDialog_title)
              .setMessage(R.string.main_stopDialog_message)
              .setIcon(android.R.drawable.ic_dialog_alert)
              .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                //--- Stop confirmed ---
                state = STATE_PAUSE;
                btnStart.setImageResource(android.R.drawable.ic_media_play);
                stopTiming();
                updateGUI();
              })
              .setNegativeButton(android.R.string.no, null)
              .show();
          break;
        case STATE_PAUSE:
          state = STATE_TIMING;
          btnStart.setImageResource(android.R.drawable.ic_media_pause);
          startTimerService();
          break;
      }
    }
  };

  private void musicAndRingSetUp() {
    // Set Up Ring Interface
    SeekBar sbSoundVolume = findViewById(R.id.main_sbSoundVolume);
    sbSoundVolume.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_RING));
    sbSoundVolume.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_RING));
    sbSoundVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      @Override
      public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        audioManager.setStreamVolume(AudioManager.STREAM_RING, progress, 0);
      }

      @Override
      public void onStartTrackingTouch(SeekBar seekBar) {

      }

      @Override
      public void onStopTrackingTouch(SeekBar seekBar) {

      }
    });
    // Set Up Music Interface
    sbMusicVolume = findViewById(R.id.main_sbMusicVolume);
    sbMusicVolume.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
    sbMusicVolume.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
    sbMusicVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      @Override
      public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
      }

      @Override
      public void onStartTrackingTouch(SeekBar seekBar) {

      }

      @Override
      public void onStopTrackingTouch(SeekBar seekBar) {

      }
    });
    // Set Up Music Interface
    getApplicationContext().getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI, true, new ContentObserver(null) {
      @Override
      public void onChange(boolean selfChange) {
        super.onChange(selfChange);
        sbSoundVolume.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_RING));
        sbMusicVolume.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
      }
    });
  }

  final Runnable splashRemoverRunnable = new Runnable() {
    public void run() {
      //myTimer.cancel();
      if (splashRemove) {
        splashRemove = false;
        Intent intent;
        intent = new Intent(mainContext, TimersActivity.class);
        activityResultLauncher.launch(intent);
      }
    }
  };


  //------------------------------------------------------
  // --- METHODS OVERRIDES
  //------------------------------------------------------
  private void initGUI() {
    setContentView(R.layout.activity_main);
    Toolbar toolbar = findViewById(R.id.main_toolbar);
    setSupportActionBar(toolbar);
    mainContext = this;
    progressBarLoad = findViewById(R.id.main_progressbar);
    ivBkgrnd = findViewById(R.id.main_ivBackground);
    ivSplash = findViewById(R.id.main_ivSplash);
    llCommands = findViewById(R.id.main_llCommands);
    tvActiveTimer = findViewById(R.id.main_tvTimerName);
    tvT1Label = findViewById(R.id.main_tvT1Label);
    tvT1Value = findViewById(R.id.main_tvT1Value);
    ivMCR = findViewById(R.id.main_ivMCR);
    ivMCR.setOnClickListener(imageViewOnClickListener);
    ivMCC = findViewById(R.id.main_ivMCC);
    ivMCC.setOnClickListener(imageViewOnClickListener);
    ivMCI = findViewById(R.id.main_ivMCI);
    ivMCI.setOnClickListener(imageViewOnClickListener);
    ivMusicVolume = findViewById(R.id.main_ivMusicVolume);
    tvL1Value = findViewById(R.id.main_tvL1Value);
    tvL2Value = findViewById(R.id.main_tvL2Value);
    tvTimeToEnd = findViewById(R.id.main_tvTimeToEnd);
    tvMusicPlaying = findViewById(R.id.main_tvMusicPlaying);
    btnStart = findViewById(R.id.main_btnStart);
    btnStart.setOnClickListener(btnOnClickListener);
    if (workTI == null)
      workTI = new TimerItem(0);
    audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
    musicAndRingSetUp();
    SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
    setting_screenOn = sharedPreferences.getBoolean("ScreenOn", false);
    setting_flightMode = sharedPreferences.getBoolean("FlightMode", true);
    if (splashRemove) {
      myTimer = new Timer();
      myTimer.schedule(new TimerTask() {
        @Override
        public void run() {
          myHandler.post(splashRemoverRunnable);
        }
      }, 2000);
    }
    updateGUI();
  }

  @Override
  public void onConfigurationChanged(@NonNull Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
    initGUI();
    if (askedTI != null && askedTI.getPlayListId() >= 0) {
      sbMusicVolume.setVisibility(View.VISIBLE);
      ivMusicVolume.setVisibility(View.VISIBLE);
    } else {
      sbMusicVolume.setVisibility(View.INVISIBLE);
      ivMusicVolume.setVisibility(View.INVISIBLE);
    }
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    initGUI();
  }

  @Override
  protected void onPause() {
    super.onPause();
    if (setting_screenOn) {
      getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    //writeLog("On Pause");
  }

  @Override
  protected void onResume() {
    super.onResume();
    Permission.askMemoryReadPermission(mainContext);
    if (setting_screenOn) {
      getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    //writeLog("On Resume");
    updateGUI();
  }

  @Override
  public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == VApp.PERMISSION_REQUEST_EXTERNAL_STORAGE) {
      Permission.onMemoryReadPermissionsResult(mainContext, grantResults);
    }
  }

  //------------------------------------------------------
  //--- OPTION MENU HANDLERS
  //------------------------------------------------------

  private final ActivityResultLauncher<Intent> activityResultLauncher
      = registerForActivityResult(
      new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result == null) {
          writeLog("activityResultLauncher result is null");
          return;
        }
        if (result.getResultCode() != RESULT_OK) {
          writeLog("activityResultLauncher resultCode=" + result.getResultCode());
          return;
        }
        Intent data = result.getData();
        if (data == null) {
          writeLog("activityResultLauncher data is null");
          return;
        }
        askedTI = (TimerItem) data.getSerializableExtra(TimerItem.TIMER_ITEM);
        if (askedTI == null) {
          writeLog("activityResultLauncher genObj is null");
          return;
        }
        if (askedTI.getPlayListId() >= 0) {
          tracksRead();
          sbMusicVolume.setVisibility(View.VISIBLE);
          ivMusicVolume.setVisibility(View.VISIBLE);
        } else {
          sbMusicVolume.setVisibility(View.INVISIBLE);
          ivMusicVolume.setVisibility(View.INVISIBLE);
        }
        workTI = new TimerItem(askedTI);
        state = STATE_WAIT;
      }
  );

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    mainMenu = menu;
    // Inflate the menu; this adds items to the action bar if it is present.
    getMenuInflater().inflate(R.menu.menu_main, menu);
    mainMenu.findItem(R.id.main_menu_chooser).setVisible(state != STATE_TIMING);
    mainMenu.findItem(R.id.main_menu_edit).setVisible(state != STATE_TIMING && workTI.getId() != 0);
    mainMenu.findItem(R.id.main_menu_about).setVisible(state != STATE_TIMING);
    mainMenu.findItem(R.id.main_menu_settings).setVisible(state != STATE_TIMING);
    mainMenu.findItem(R.id.main_menu_show_log).setVisible(state != STATE_TIMING);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    splashRemove = false;
    Intent intent;
    if (item.getItemId() == R.id.main_menu_chooser) {
      intent = new Intent(mainContext, TimersActivity.class);
      activityResultLauncher.launch(intent);
    } else if (item.getItemId() == R.id.main_menu_edit) {
      intent = new Intent(mainContext, TimerActivity.class);
      intent.putExtra(TimerItem.TIMER_ITEM, askedTI);
      try {
        activityResultLauncher.launch(intent);
      } catch (java.lang.RuntimeException exc) {
        writeLog(exc.toString());
      }
    } else if (item.getItemId() == R.id.main_menu_about) {
      intent = new Intent(mainContext, HtmlActivity.class);
      intent.putExtra("URL", "About"); //only "A" will be tested
      activityResultLauncher.launch(intent);
    } else if (item.getItemId() == R.id.main_menu_settings) {
      intent = new Intent(mainContext, SettingsActivity.class);
      activityResultLauncher.launch(intent);
    } else if (item.getItemId() == R.id.main_menu_show_log) {
      intent = new Intent(mainContext, LogActivity.class);
      activityResultLauncher.launch(intent);
    }
    return super.onOptionsItemSelected(item);
  }

}