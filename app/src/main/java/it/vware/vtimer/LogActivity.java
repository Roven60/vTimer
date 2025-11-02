package it.vware.vtimer;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class LogActivity extends AppCompatActivity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_log);
    Toolbar toolbar = findViewById(R.id.log_toolbar);
    setSupportActionBar(toolbar);
    ActionBar actionBar = getSupportActionBar();
    if (actionBar != null) {
      actionBar.setDisplayHomeAsUpEnabled(true);
      actionBar.setDisplayShowHomeEnabled(true);
    }
    String myLog = MainActivity.getLog();
    TextView tvLog = findViewById(R.id.tvLog);
    tvLog.setMovementMethod(new ScrollingMovementMethod());
    tvLog.setText(myLog);
  }

  public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.menu_log, menu);
    return true;
  }

  public boolean onOptionsItemSelected(MenuItem item) {
    Intent intent;
    if (item.getItemId() == R.id.log_menu_copy) {
      ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
      ClipData clip = ClipData.newPlainText("LaBeL", MainActivity.getLog());
      clipboard.setPrimaryClip(clip);
      Toast.makeText(this, this.getString(R.string.log_copied), Toast.LENGTH_SHORT).show();
    }
    return super.onOptionsItemSelected(item);
  }

}
