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

public class NumberPickerDialog extends Dialog implements View.OnClickListener {

  final int NUMBER_MAX = 180;

  final Context myContext;
  TextView textView;
  NumberPicker npNumber;
  Button bCancel, bOk;
  TimerItem timerItem;
  AtomicBoolean somethingChanged;
  int fieldId;
  TextView tvTitle;

  public NumberPickerDialog(@NonNull Context context) {
    super(context);
    this.myContext = context;
  }

  public void setParameters(TextView textView, TimerItem timerItem, int fieldId, AtomicBoolean somethingChanged) {
    this.textView = textView;
    this.timerItem = timerItem;
    this.fieldId = fieldId;
    this.somethingChanged = somethingChanged;
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    int oldNumber = 0;
    super.onCreate(savedInstanceState);
    setContentView(R.layout.dialog_number);
    npNumber = findViewById(R.id.dialog_number_np);
    npNumber.setMinValue(0);
    npNumber.setMaxValue(NUMBER_MAX);
    npNumber.setWrapSelectorWheel(false);

    bCancel = findViewById(R.id.dialog_number_bCancel);
    bCancel.setOnClickListener(this);

    bOk = findViewById(R.id.dialog_number_bOk);
    bOk.setOnClickListener(this);

    tvTitle = findViewById(R.id.dialog_number_tvTitle);
    switch (fieldId) {
      case TimerItem.NUMBER_LOOP1:
        tvTitle.setText(myContext.getString(R.string.timer_L1Label));
        oldNumber = timerItem.getL1Loops();
        break;
      case TimerItem.NUMBER_LOOP2:
        tvTitle.setText(myContext.getString(R.string.timer_L2Label));
        oldNumber = timerItem.getL2Loops();
        break;
      case TimerItem.NUMBER_FADING:
        tvTitle.setText(myContext.getString(R.string.timer_Fading));
        oldNumber = timerItem.getFadingTime();
        npNumber.setMaxValue(4);
        break;
    }
    npNumber.setValue(oldNumber);
  }

  @Override
  public void onClick(View v) {
    if (v.getId() == R.id.dialog_number_bCancel) {
      dismiss();
    } else if (v.getId() == R.id.dialog_number_bOk) {
      int newNumber = npNumber.getValue();
      switch (fieldId) {
        case TimerItem.NUMBER_LOOP1:
          if (newNumber != timerItem.getL1Loops()) {
            somethingChanged.set(true);
            timerItem.setL1Loops(newNumber);
          }
          break;
        case TimerItem.NUMBER_LOOP2:
          if (newNumber != timerItem.getL2Loops()) {
            somethingChanged.set(true);
            timerItem.setL2Loops(newNumber);
          }
          break;
        case TimerItem.NUMBER_FADING:
          if (newNumber >= (timerItem.getT1Sec() + timerItem.getT2Sec())) {
            Toast.makeText(myContext, R.string.timer_Fading_too_long, Toast.LENGTH_SHORT).show();
            break;
          }
          if (newNumber != timerItem.getFadingTime()) {
            somethingChanged.set(true);
            timerItem.setFadingTime(newNumber);
          }
          break;
      }
      if (somethingChanged.get()) {
        textView.setText(String.valueOf(newNumber));
        int totalTime = timerItem.getTotalTime();
        ((TimerActivity) myContext).tvTotalTime.setText(VApp.getTimeString(totalTime));
      }
      dismiss();
    }
  }

}