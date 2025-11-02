package it.vware.vtimer;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicBoolean;

import androidx.annotation.NonNull;

import it.vware.vtimer.item.TimerItem;

public class DurationPickerDialog extends Dialog implements android.view.View.OnClickListener {

  final int MINUTES_MAX = 180;

  private final Context myContext;
  private final TextView textView;
  private NumberPicker npMinutes, npSeconds;
  private final TimerItem timerItem;
  private final AtomicBoolean somethingChanged;
  private final int fieldId;

  public DurationPickerDialog(@NonNull Context context, TextView textView, TimerItem timerItem, int fieldId, AtomicBoolean somethingChanged) {
    super(context);
    this.myContext = context;
    this.textView = textView;
    this.timerItem = timerItem;
    this.fieldId = fieldId;
    this.somethingChanged = somethingChanged;
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    int minutes, seconds = 0;
    super.onCreate(savedInstanceState);
    setContentView(R.layout.dialog_time);
    TextView tvTitle = findViewById(R.id.dialog_time_tvTitle);
    String sTitle;
    switch (fieldId) {
      case TimerItem.TIME_T0:
        tvTitle.setText(myContext.getString(R.string.timer_T0Label));
        seconds = timerItem.getT0Sec();
        break;
      case TimerItem.TIME_T1:
        tvTitle.setText(myContext.getString(R.string.timer_T1Label));
        seconds = timerItem.getT1Sec();
        break;
      case TimerItem.TIME_T2:
        sTitle = myContext.getString(R.string.timer_T1Label) + " B";
        tvTitle.setText(sTitle);
        seconds = timerItem.getT2Sec();
        break;
      case TimerItem.TIME_L2_WAIT:
        tvTitle.setText(myContext.getString(R.string.timer_L2Pause));
        seconds = timerItem.getL2Pause();
        break;
    }
    minutes = seconds / 60;
    seconds = seconds - minutes * 60;

    npMinutes = findViewById(R.id.dialog_time_npMinutes);
    npMinutes.setMinValue(0);
    npMinutes.setMaxValue(MINUTES_MAX);
    npMinutes.setWrapSelectorWheel(false);
    npMinutes.setValue(minutes);
    npMinutes.setContentDescription(myContext.getString(R.string.app_minDescription));

    npSeconds = findViewById(R.id.dialog_time_npSeconds);
    npSeconds.setMinValue(0);
    npSeconds.setMaxValue(60);
    npSeconds.setWrapSelectorWheel(false);
    npSeconds.setValue(seconds);
    npSeconds.setContentDescription(myContext.getString(R.string.app_secDescription));

    Button bCancel = findViewById(R.id.dialog_time_bCancel);
    bCancel.setOnClickListener(v -> dismiss());

    Button bOk = findViewById(R.id.dialog_time_bOk);
    bOk.setOnClickListener(this);
  }

  @Override
  public void onClick(View v) {
    int seconds = npMinutes.getValue() * 60 + npSeconds.getValue();
    switch (fieldId) {
      case TimerItem.TIME_T0:
        if (seconds != timerItem.getT0Sec()) {
          somethingChanged.set(true);
          timerItem.setT0Sec(seconds);
        }
        break;
      case TimerItem.TIME_T1:
        if ((seconds + timerItem.getT2Sec() <= timerItem.getFadingTime())) {
          textView.setText(VApp.getTimeString(timerItem.getT1Sec()));
          Toast.makeText(myContext, R.string.timer_Fading_too_long, Toast.LENGTH_SHORT).show();
          break;
        }
        if (seconds != timerItem.getT1Sec()) {
          somethingChanged.set(true);
          timerItem.setT1Sec(seconds);
        }
        break;
      case TimerItem.TIME_T2:
        if ((timerItem.getT1Sec() + seconds <= timerItem.getFadingTime())) {
          textView.setText(VApp.getTimeString(timerItem.getT2Sec()));
          Toast.makeText(myContext, R.string.timer_Fading_too_long, Toast.LENGTH_SHORT).show();
          break;
        }
        if (seconds != timerItem.getT2Sec()) {
          somethingChanged.set(true);
          timerItem.setT2Sec(seconds);
        }
        break;
      case TimerItem.TIME_L2_WAIT:
        if (seconds != timerItem.getL2Pause()) {
          somethingChanged.set(true);
          timerItem.setL2Pause(seconds);
        }
        break;
    }
    if (somethingChanged.get()) {
      textView.setText(VApp.getTimeString(seconds));
      int totalTime = timerItem.getTotalTime();
      ((TimerActivity) myContext).tvTotalTime.setText(VApp.getTimeString(totalTime));
    }
    dismiss();
  }

}