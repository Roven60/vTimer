package it.vware.vtimer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import it.vware.vlibplaylist.PlaylistsActivity;
import it.vware.vtimer.item.TimerItem;

public class TimersActivity extends AppCompatActivity {
  //private final String TAG = TimersActivity.class.getSimpleName();

  private final int SA4R_TIMER = 10;

  String selectedTimer = null;
  final SQLiteHelper db = new SQLiteHelper(this);
  private Context myContext;
  private List<TimerItem> timerItemList;
  private ListView lvList;


  private void paintIt() {
    ArrayList<String> listRows = new ArrayList<>();
    try {
      timerItemList = db.timerReadAll();
    } catch (Exception ex) {
      timerItemList = null;
    }
    if (timerItemList == null) {
      timerItemList = new ArrayList<>();
      Toast.makeText(myContext, myContext.getString(R.string.timers_noSequence), Toast.LENGTH_SHORT).show();
    } else {
      for (int ii = 0; ii < timerItemList.size(); ii++) {
        TimerItem timerItem = timerItemList.get(ii);
        String sRow = timerItem.getName() +" [" +VApp.getTimeString(timerItem.getTotalTime() )+"]";
        listRows.add(ii, sRow);
      }
    }
    final ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listRows);
    lvList.setAdapter(adapter);
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    if (data != null && data.hasExtra(TimerItem.TIMER_ITEM))
      data.removeExtra(TimerItem.TIMER_ITEM);
    super.onActivityResult(requestCode, resultCode, data);
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_timers);
    Toolbar toolbar = findViewById(R.id.timers_toolbar);
    setSupportActionBar(toolbar);
    ActionBar actionBar = getSupportActionBar();
    if (actionBar!=null) {
      actionBar.setDisplayHomeAsUpEnabled(true);
      actionBar.setDisplayShowHomeEnabled(true);
    }
    myContext = this;
    lvList = findViewById(R.id.timers_listView);
    lvList.setOnItemClickListener(onItemClick);
    registerForContextMenu(lvList);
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
    getMenuInflater().inflate(R.menu.menu_timers, menu);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    Intent intent;
    if (item.getItemId() == R.id.timers_menu_add) {
      int timerNewId = db.timerGetNewId();
      intent = new Intent(myContext, TimerActivity.class);
      intent.putExtra(TimerItem.TIMER_ITEM, new TimerItem(timerNewId));
      startActivityForResult(intent, SA4R_TIMER);
    } else if (item.getItemId() == R.id.timers_menu_playlist) {
      intent = new Intent(myContext, PlaylistsActivity.class);
      startActivity(intent);
    }
    return super.onOptionsItemSelected(item);
  }

  @Override
  public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
    super.onCreateContextMenu(menu, v, menuInfo);
    AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
    selectedTimer = timerItemList.get(info.position).getName();
    menu.setHeaderTitle(selectedTimer);
    getMenuInflater().inflate(R.menu.menu_ctx_timers, menu);
  }

  @Override
  public boolean onContextItemSelected(MenuItem item) {
    Intent intent;
    TimerItem dbTimer = db.timerRead(selectedTimer);
    if (item.getItemId() == R.id.timers_edit) {
      intent = new Intent(myContext, TimerActivity.class);
      intent.putExtra(TimerItem.TIMER_ITEM, dbTimer);
      startActivityForResult(intent, SA4R_TIMER);
    } else if (item.getItemId() == R.id.timers_duplicate) {
      dbTimer.setName("");
      intent = new Intent(myContext, TimerActivity.class);
      intent.putExtra(TimerItem.TIMER_ITEM, dbTimer);
      startActivityForResult(intent, SA4R_TIMER);
    } else if (item.getItemId() == R.id.timers_delete) {
      new AlertDialog.Builder(myContext)
          .setTitle(R.string.timers_deleteText)
          .setMessage(selectedTimer)
          .setIcon(android.R.drawable.ic_dialog_alert)
          .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
            //--- Delete confirmed ---
            db.timerDelete(selectedTimer);
            paintIt();
          })
          .setNegativeButton(android.R.string.no, null).show();
    }
    return true;
  }

  //------------------------------------------------------
  //--- EVENTS HANDLERS
  //------------------------------------------------------

  final AdapterView.OnItemClickListener onItemClick = new AdapterView.OnItemClickListener() {
    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
      TimerItem timerItem = db.timerRead(timerItemList.get(position).getName());
      Intent intent = new Intent();
      intent.putExtra(TimerItem.TIMER_ITEM, timerItem);
      setResult(Activity.RESULT_OK, intent); //Usefull?
      finish();
    }
  };

}

