package it.vware.vtimer;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicBoolean;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import it.vware.vlibplaylist.PlaylistsActivity;
import it.vware.vtimer.item.TimerItem;
import it.vware.vtimer.lib.Media;
import it.vware.vtimer.lib.Permission;

public class TimerActivity extends AppCompatActivity {

  //--- Layout Widgets
  TextView tvTotalTime, tvName;
  SwitchCompat swEnhanced;
  TextView tvT0Time, tvT1Time, tvT2Time, tvl2PauseTime, tvFadingTime;
  TextView tvL1Loops, tvL2Loops;
  TextView tvT1Sound, tvL1Sound, tvL2Sound, tvEndSound;
  TextView tvPlaylistLabel, tvPlaylist, tvShuffleLabel;
  CheckBox cbShuffle;
  RadioButton rbMCR, rbMCC, rbMCI;
  LinearLayout llT0, llT1, llT1Sound, llT2;
  LinearLayout ll1Loops, ll1Sound, ll2Loops, ll2Sound, ll2Pause, llEndSound;
  LinearLayout llMusicChange, llFading;
  //--- Local STATIC variables
  static TimerItem receivedTimerItem, timerItem;
  //--- Other local variables
  Context myContext;
  //--- Other local variables
  final SQLiteHelper db = new SQLiteHelper(this);
  final AtomicBoolean somethingChanged = new AtomicBoolean(Boolean.FALSE);
  Boolean showOptAll = false;
  int totalTime;

  private final View.OnClickListener nameListener = new View.OnClickListener() {
    @Override
    public void onClick(View v) {
      AlertDialog.Builder builder = new AlertDialog.Builder(myContext);
      builder.setTitle(R.string.timer_nameLabel);
      final EditText input = new EditText(myContext);
      input.setText(tvName.getText());
      input.setInputType(InputType.TYPE_CLASS_TEXT);
      builder.setView(input);
      builder.setPositiveButton(android.R.string.yes, (dialog, which) -> {
        String newName = input.getText().toString();
        if (!newName.isEmpty() && !newName.equals(timerItem.getName())) {
          timerItem.setName(newName);
          somethingChanged.set(true);
          tvName.setText(newName);
        }
      });
      builder.setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.cancel());
      builder.show();
    }
  };

  private void timeOnClick(View v, TimerItem timerItem, int fieldId) {
    final TextView tv = (TextView) v;
    DurationPickerDialog myDialog = new DurationPickerDialog(
        myContext, tv, timerItem, fieldId, somethingChanged);
    myDialog.show();
  }

  private void loopOnClick(View v, TimerItem timerItem, int fieldId) {
    final TextView tv = (TextView) v;
    NumberPickerDialog myDialog = new NumberPickerDialog(myContext);
    myDialog.setParameters(tv, timerItem, fieldId, somethingChanged);
    myDialog.show();
  }

  private final CompoundButton.OnCheckedChangeListener radioButtonListener = new CompoundButton.OnCheckedChangeListener() {
    @Override
    public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
      if (isChecked) {
        if (buttonView.getId() == R.id.timer_rbMCR) {
          if (timerItem.getMusicChange() != TimerItem.CHANGE_ON_REPETITION) {
            somethingChanged.set(true);
            timerItem.setMusicChange(TimerItem.CHANGE_ON_REPETITION);
          }
        } else if (buttonView.getId() == R.id.timer_rbMCC) {
          if (timerItem.getMusicChange() != TimerItem.CHANGE_ON_CYCLE) {
            somethingChanged.set(true);
            timerItem.setMusicChange(TimerItem.CHANGE_ON_CYCLE);
          }
        } else if (buttonView.getId() == R.id.timer_rbMCI) {
          if (timerItem.getMusicChange() != TimerItem.CHANGE_ON_ITEM) {
            somethingChanged.set(true);
            timerItem.setMusicChange(TimerItem.CHANGE_ON_ITEM);
          }
        }
      }
    }
  };

  // Launcher for sound T1 selection
  private final ActivityResultLauncher<Intent> soundT1PickerLauncher = registerForActivityResult(
      new ActivityResultContracts.StartActivityForResult(),
      result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
          return;
        }
        Uri soundUri = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        String soundUriString = (soundUri != null) ? soundUri.toString() : "";
        if (!soundUriString.equals(timerItem.getT1Sound())) {
          somethingChanged.set(true);
          timerItem.setT1Sound(soundUriString);
        }
      }
  );

  // Launcher for sound L1 selection
  private final ActivityResultLauncher<Intent> soundL1PickerLauncher = registerForActivityResult(
      new ActivityResultContracts.StartActivityForResult(),
      result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
          return;
        }
        Uri soundUri = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        String soundUriString = (soundUri != null) ? soundUri.toString() : "";
        if (!soundUriString.equals(timerItem.getL1Sound())) {
          somethingChanged.set(true);
          timerItem.setL1Sound(soundUriString);
        }
      }
  );

  // Launcher for sound L2 selection
  private final ActivityResultLauncher<Intent> soundL2PickerLauncher = registerForActivityResult(
      new ActivityResultContracts.StartActivityForResult(),
      result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
          return;
        }
        Uri soundUri = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        String soundUriString = (soundUri != null) ? soundUri.toString() : "";
        if (!soundUriString.equals(timerItem.getL2Sound())) {
          somethingChanged.set(true);
          timerItem.setL2Sound(soundUriString);
        }
      }
  );

  // Launcher for sound End selection
  private final ActivityResultLauncher<Intent> soundEndPickerLauncher = registerForActivityResult(
      new ActivityResultContracts.StartActivityForResult(),
      result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
          return;
        }
        Uri soundUri = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        String soundUriString = (soundUri != null) ? soundUri.toString() : "";
        if (!soundUriString.equals(timerItem.getEndSound())) {
          somethingChanged.set(true);
          timerItem.setEndSound(soundUriString);
        }
      }
  );

  private void soundPicker(TimerItem timerItem, int fieldId) {
    Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
    intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
    intent.putExtra("fieldId", fieldId);
    switch (fieldId) {
      case TimerItem.SOUND_T1:
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, getString(R.string.timer_T1Label));
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(timerItem.getT1Sound()));
        soundT1PickerLauncher.launch(intent);
        break;
      case TimerItem.SOUND_L1:
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, getString(R.string.timer_L1Label));
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(timerItem.getL1Sound()));
        soundL1PickerLauncher.launch(intent);
        break;
      case TimerItem.SOUND_L2:
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, getString(R.string.timer_L2Label));
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(timerItem.getL2Sound()));
        soundL2PickerLauncher.launch(intent);
        break;
      case TimerItem.SOUND_END:
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, getString(R.string.timer_EndSound));
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(timerItem.getEndSound()));
        soundEndPickerLauncher.launch(intent);
        break;
    }
  }

  // Launcher for playlist selection
  private final ActivityResultLauncher<Intent> playlistLauncher = registerForActivityResult(
      new ActivityResultContracts.StartActivityForResult(),
      result -> {
        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
          int playlistId = result.getData().getIntExtra(TimerItem.PLAYLIST_ID, TimerItem.PLAYLIST_NONE);
          if (playlistId != timerItem.getPlayListId()) {
            somethingChanged.set(true);
            timerItem.setPlayListId(playlistId);
            paintIt(); // Aggiorna la UI dopo la modifica
          }
        }
      });

  private final View.OnClickListener playlistListener = new View.OnClickListener() {
    @Override
    public void onClick(View v) {
      if (myContext.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
        Intent intent = new Intent(myContext, PlaylistsActivity.class);
        intent.putExtra(TimerItem.PLAYLIST_ID, Integer.valueOf(timerItem.getPlayListId()));
        playlistLauncher.launch(intent);
      } else {
        AlertDialog.Builder builder = new AlertDialog.Builder(myContext);
        builder.setTitle(R.string.app_memoryReadAsk_title);
        builder.setMessage(R.string.app_memoryReadAsk_text);
        builder.setPositiveButton(android.R.string.ok, null);
        builder.setOnDismissListener(dialog -> requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
            VApp.PERMISSION_REQUEST_EXTERNAL_STORAGE));
        builder.show();
      }
    }
  };

  private void showHideEnhanced() {
    if (showOptAll) {
      llT0.setVisibility(View.VISIBLE);
      llT1Sound.setVisibility(View.VISIBLE);
      llT2.setVisibility(View.VISIBLE);
      ll2Pause.setVisibility(View.VISIBLE);
    } else {
      llT0.setVisibility(View.GONE);
      llT1Sound.setVisibility(View.GONE);
      llT2.setVisibility(View.GONE);
      ll2Pause.setVisibility(View.GONE);
    }
    totalTime = timerItem.getTotalTime();
    tvTotalTime.setText(VApp.getTimeString(totalTime));
  }

  private void paintIt() {
    if (!timerItem.getName().isEmpty()) {
      tvName.setText(timerItem.getName());
    }
    showHideEnhanced();
    tvTotalTime.setText(VApp.getTimeString(totalTime));
    tvT0Time.setText(VApp.getTimeString(timerItem.getT0Sec()));
    tvT1Time.setText(VApp.getTimeString(timerItem.getT1Sec()));
    tvT2Time.setText(VApp.getTimeString(timerItem.getT2Sec()));

    tvL1Loops.setText(String.valueOf(timerItem.getL1Loops()));
    tvL2Loops.setText(String.valueOf(timerItem.getL2Loops()));
    tvl2PauseTime.setText(VApp.getTimeString(timerItem.getL2Pause()));
    tvFadingTime.setText(String.valueOf(timerItem.getFadingTime()));
    if (timerItem.getT1Sound() != null && !timerItem.getT1Sound().isEmpty()) {
      tvT1Sound.setText(RingtoneManager.getRingtone(myContext, Uri.parse(timerItem.getT1Sound())).getTitle(myContext));
    } else {
      tvT1Sound.setText("");
    }
    if (timerItem.getL1Sound() != null && !timerItem.getL1Sound().isEmpty()) {
      tvL1Sound.setText(RingtoneManager.getRingtone(myContext, Uri.parse(timerItem.getL1Sound())).getTitle(myContext));
    } else {
      tvL1Sound.setText("");
    }
    if (timerItem.getL2Sound() != null && !timerItem.getL2Sound().isEmpty()) {
      tvL2Sound.setText(RingtoneManager.getRingtone(myContext, Uri.parse(timerItem.getL2Sound())).getTitle(myContext));
    } else {
      tvL2Sound.setText("");
    }
    if (timerItem.getEndSound() != null && !timerItem.getEndSound().isEmpty()) {
      tvEndSound.setText(RingtoneManager.getRingtone(myContext, Uri.parse(timerItem.getEndSound())).getTitle(myContext));
    } else {
      tvEndSound.setText("");
    }
    tvPlaylist.setText(Media.getPlaylistName(myContext, timerItem.getPlayListId()));
    cbShuffle.setChecked(timerItem.isMusicShuffle());
    if (timerItem.getPlayListId() == TimerItem.PLAYLIST_NONE) {
      tvShuffleLabel.setVisibility(View.INVISIBLE);
      cbShuffle.setVisibility(View.INVISIBLE);
      llMusicChange.setVisibility(View.GONE);
      llFading.setVisibility(View.GONE);
    } else {
      tvShuffleLabel.setVisibility(View.VISIBLE);
      cbShuffle.setVisibility(View.VISIBLE);
      llMusicChange.setVisibility(View.VISIBLE);
      llFading.setVisibility(View.VISIBLE);
      cbShuffle.setChecked(timerItem.isMusicShuffle());
      switch (timerItem.getMusicChange()) {
        case TimerItem.CHANGE_ON_ITEM:
          rbMCI.setChecked(true);
          break;
        case TimerItem.CHANGE_ON_REPETITION:
          rbMCR.setChecked(true);
          break;
        case TimerItem.CHANGE_ON_CYCLE:
          rbMCC.setChecked(true);
          break;
      }
    }
  }

  private void test4somethingChanged() {
    if (somethingChanged.get()) {
      new AlertDialog.Builder(myContext)
          .setTitle(R.string.timer_ask4exit_title)
          .setMessage(R.string.timer_ask4exit_text)
          .setIcon(android.R.drawable.ic_dialog_alert)
          .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> finish())
          .setNegativeButton(android.R.string.no, null)
          .show();
    } else {
      finish();
    }
  }

  //------------------------------------------------------
  // --- METHODS OVERRIDES
  //------------------------------------------------------
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    myContext = this;
    setContentView(R.layout.activity_timer);
    Toolbar toolbar = findViewById(R.id.timer_toolbar);
    setSupportActionBar(toolbar);
    ActionBar actionBar = getSupportActionBar();
    if (actionBar != null) {
      actionBar.setDisplayHomeAsUpEnabled(true);
      actionBar.setDisplayShowHomeEnabled(true);
    }
    tvTotalTime = findViewById(R.id.timer_tvTotalTime);
    tvName = findViewById(R.id.timer_tvName);
    tvName.setOnClickListener(nameListener);
    swEnhanced = findViewById(R.id.timer_swEnhanced);
    swEnhanced.setOnCheckedChangeListener((buttonView, isChecked) -> {
      showOptAll = isChecked;
      showHideEnhanced();
    });
    tvT0Time = findViewById(R.id.timer_tvT0Time);
    tvT1Time = findViewById(R.id.timer_tvT1Time);
    tvT2Time = findViewById(R.id.timer_tvT2Time);
    tvl2PauseTime = findViewById(R.id.timer_tvL2Pause);
    tvFadingTime = findViewById(R.id.timer_tvFading);
    tvL1Loops = findViewById(R.id.timer_tvL1Loops);
    tvL2Loops = findViewById(R.id.timer_tvL2Loops);
    tvT1Sound = findViewById(R.id.timer_tvT1Sound);
    tvL1Sound = findViewById(R.id.timer_tvL1Sound);
    tvL2Sound = findViewById(R.id.timer_tvL2Sound);
    tvEndSound = findViewById(R.id.timer_tvEndSound);
    llT0 = this.findViewById(R.id.timer_llT0);
    llT0.setOnClickListener(v -> timeOnClick(tvT0Time, timerItem, TimerItem.TIME_T0));
    llT1 = this.findViewById(R.id.timer_llT1);
    llT1.setOnClickListener(v -> timeOnClick(tvT1Time, timerItem, TimerItem.TIME_T1));
    llT1Sound = this.findViewById(R.id.timer_llT1Sound);
    llT1Sound.setOnClickListener(v -> soundPicker(timerItem, TimerItem.SOUND_T1));
    llT2 = this.findViewById(R.id.timer_llT2);
    llT2.setOnClickListener(v -> timeOnClick(tvT2Time, timerItem, TimerItem.TIME_T2));
    ll1Loops = this.findViewById(R.id.timer_llL1Loops);
    ll1Loops.setOnClickListener(v -> loopOnClick(tvL1Loops, timerItem, TimerItem.NUMBER_LOOP1));
    ll1Sound = this.findViewById(R.id.timer_llL1Sound);
    ll1Sound.setOnClickListener(v -> soundPicker(timerItem, TimerItem.SOUND_L1));
    ll2Loops = this.findViewById(R.id.timer_llL2Loops);
    ll2Loops.setOnClickListener(v -> loopOnClick(tvL2Loops, timerItem, TimerItem.NUMBER_LOOP2));
    ll2Sound = this.findViewById(R.id.timer_llL2Sound);
    ll2Sound.setOnClickListener(v -> soundPicker(timerItem, TimerItem.SOUND_L2));
    tvPlaylistLabel = findViewById(R.id.timer_tvMusicLabel);
    tvPlaylistLabel.setOnClickListener(playlistListener);
    tvPlaylist = findViewById(R.id.timer_tvMusic);
    tvPlaylist.setOnClickListener(playlistListener);
    tvShuffleLabel = this.findViewById(R.id.timer_tvShuffleLabel);
    cbShuffle = this.findViewById(R.id.timer_cbShuffle);
    cbShuffle.setOnClickListener(v -> {
      if (cbShuffle.isChecked() && !timerItem.isMusicShuffle()
          || !cbShuffle.isChecked() && timerItem.isMusicShuffle()) {
        somethingChanged.set(true);
        timerItem.setMusicShuffle(cbShuffle.isChecked());
      }
    });
    rbMCR = this.findViewById(R.id.timer_rbMCR);
    rbMCR.setOnCheckedChangeListener(radioButtonListener);
    rbMCC = this.findViewById(R.id.timer_rbMCC);
    rbMCC.setOnCheckedChangeListener(radioButtonListener);
    rbMCI = this.findViewById(R.id.timer_rbMCI);
    rbMCI.setOnCheckedChangeListener(radioButtonListener);
    ll2Pause = this.findViewById(R.id.timer_llL2Pause);
    ll2Pause.setOnClickListener(v -> timeOnClick(tvl2PauseTime, timerItem, TimerItem.TIME_L2_WAIT));
    llEndSound = this.findViewById(R.id.timer_llEndSound);
    llEndSound.setOnClickListener(v -> soundPicker(timerItem, TimerItem.SOUND_END));
    llMusicChange = this.findViewById(R.id.timer_llMusicChange);
    llFading = this.findViewById(R.id.timer_llFading);
    llFading.setOnClickListener(v -> loopOnClick(tvFadingTime, timerItem, TimerItem.NUMBER_FADING));
    //--- Passed values? ---
    Bundle extras = getIntent().getExtras();
    if (extras != null) {
      timerItem = (TimerItem) extras.getSerializable(TimerItem.TIMER_ITEM);
      getIntent().removeExtra(TimerItem.TIMER_ITEM);
    }
    if (timerItem == null) {
      int timerNewId = db.timerGetNewId();
      timerItem = new TimerItem(timerNewId);
    }
    receivedTimerItem = new TimerItem(timerItem);
    showOptAll = timerItem.getT0Sec() > 0 || timerItem.getT2Sec() > 0 || timerItem.getL2Pause() > 0;
    swEnhanced.setChecked(showOptAll);
    //--- onBackPressed() ---//
    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
      @Override
      public void handleOnBackPressed() {
        test4somethingChanged();
      }
    });
  }

  @Override
  protected void onDestroy() {
    super.onDestroy();
    db.close();
  }

  @Override
  protected void onResume() {
    super.onResume();
    paintIt();
  }

  //------------------------------------------------------
  //--- MENU HANDLERS
  //------------------------------------------------------

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    // Inflate the menu; this adds items to the action bar if it is present.
    getMenuInflater().inflate(R.menu.menu_timer, menu);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    Intent intent;
    if (item.getItemId() == android.R.id.home) {
      test4somethingChanged();
      return true;
    } else if (item.getItemId() == R.id.timer_menu_save) {
      //if not enhanced, clean unused parameters
      if (!showOptAll) {
        timerItem.setT0Sec(0);
        timerItem.setT2Sec(0);
        timerItem.setL2Pause(0);
        timerItem.setT1Sound("");
      }
      String tName = timerItem.getName();
      if (tName.isEmpty()) {
        Toast.makeText(myContext, R.string.timer_noNameAlert, Toast.LENGTH_SHORT).show();
        return true;
      }
      String oldName = receivedTimerItem.getName();
      if (oldName == null || oldName.isEmpty()) {
        if (db.timerRead(tName) != null) {
          Toast.makeText(myContext, R.string.timer_duplicateAlert, Toast.LENGTH_SHORT).show();
          return true;
        }
        if (timerItem.getT1Sec() < 1) {
          Toast.makeText(myContext, R.string.timer_t1Zero, Toast.LENGTH_SHORT).show();
          return true;
        }
        db.timerInsert(timerItem);
      } else {
        long updatedRow = db.timerUpdate(timerItem);
        if (updatedRow != 1)
          Toast.makeText(myContext, R.string.timer_notUpdated, Toast.LENGTH_SHORT).show();
      }
      //--- Return to caller ---
      intent = new Intent();
      intent.putExtra(TimerItem.TIMER_ITEM, timerItem); //For MainActivity
      setResult(RESULT_OK, intent); //Useful?
      finish();
    }
    return super.onOptionsItemSelected(item);
  }

  //------------------------------------------------------
  //--- EVENTS HANDLERS
  //------------------------------------------------------
  @Override
  public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == VApp.PERMISSION_REQUEST_EXTERNAL_STORAGE) {
      Permission.onMemoryReadPermissionsResult(myContext, grantResults);
    }
  }

}

