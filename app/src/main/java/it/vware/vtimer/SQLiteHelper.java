package it.vware.vtimer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.LinkedList;
import java.util.List;

import it.vware.vtimer.item.TimerItem;

class SQLiteHelper extends SQLiteOpenHelper {
  private final String TAG = SQLiteHelper.class.getSimpleName();

  // database version
  private static final int database_VERSION = 4;
  // database name
  private static final String DATABASE = "TimersDB";
  // Table "timers"
  private static final String timer_TABLE = "timers";
  private static final String timer_ID = "id";
  private static final String timer_NAME = "name";
  private static final String timer_T0SEC = "t0Sec";
  private static final String timer_T1SEC = "t1Sec";
  private static final String timer_T2SEC = "t2Sec";
  private static final String timer_L1LOOPS = "l1Loops";
  private static final String timer_L2LOOPS = "l2Loops";
  private static final String timer_T1SOUND = "t1Sound";
  private static final String timer_L1SOUND = "l1Sound";
  private static final String timer_L2SOUND = "l2Sound";
  private static final String timer_ENDSOUND = "endSound";
  private static final String timer_L2PAUSE = "l2Pause";
  private static final String timer_PLAYLIST = "playlist";
  private static final String timer_MUSIC_CHANGE = "musicChange";
  private static final String timer_MUSIC_SHUFFLE = "shuffle";
  private static final String timer_FADING_TIME = "fadingTime";


  private final Context myContext;

  private static final String[] timer_COLUMNS = {
      timer_ID, timer_NAME,
      timer_T0SEC, timer_T1SEC, timer_T2SEC,
      timer_L1LOOPS, timer_L2LOOPS,
      timer_T1SOUND, timer_L1SOUND, timer_L2SOUND, timer_ENDSOUND,
      timer_L2PAUSE,
      timer_PLAYLIST, timer_MUSIC_CHANGE, timer_MUSIC_SHUFFLE, timer_FADING_TIME
  };

  SQLiteHelper(Context context) {
    super(context, DATABASE, null, database_VERSION);
    myContext = context;
  }

  private void timerTableCreate(SQLiteDatabase db) {
    String SQL_COMMAND = "CREATE TABLE " + timer_TABLE + " ("
        + timer_ID + " INTEGER, "
        + timer_NAME + " TEXT, "
        + timer_T0SEC + " INTEGER, "
        + timer_T1SEC + " INTEGER, "
        + timer_T2SEC + " INTEGER, "
        + timer_L1LOOPS + " INTEGER, "
        + timer_L2LOOPS + " INTEGER, "
        + timer_T1SOUND + " TEXT, "
        + timer_L1SOUND + " TEXT, "
        + timer_L2SOUND + " TEXT, "
        + timer_ENDSOUND + " TEXT, "
        + timer_L2PAUSE + " INTEGER, "
        + timer_PLAYLIST + " TEXT, "
        + timer_MUSIC_CHANGE + " INTEGER, "
        + timer_MUSIC_SHUFFLE + " INTEGER, "
        + timer_FADING_TIME + " INTEGER"
        + ")";
    db.execSQL(SQL_COMMAND);
  }

  @Override
  public void onCreate(SQLiteDatabase db) {
    timerTableCreate(db);
    TimerItem timerItem;
    //Potenziamento Quadricipiti 3 x 10
    timerItem = new TimerItem(0);
    timerItem.setName(myContext.getString(R.string.timers_sample1Name));
    timerItem.setT0Sec(0);
    timerItem.setT1Sec(10);
    timerItem.setT2Sec(0);
    timerItem.setL1Loops(3);
    timerItem.setL2Loops(30);
    timerItem.setL2Pause(0);
    timerItem.setPlayListId(TimerItem.PLAYLIST_NONE);
    timerItem.setMusicChange(0);
    timerItem.setMusicShuffle(true);
    timerItem.setFadingTime(1);
    timerInsert(db, timerItem);
    //Potenziamento Quadricipiti 4 x 10
    timerItem = new TimerItem(0);
    timerItem.setName(myContext.getString(R.string.timers_sample2Name));
    timerItem.setT0Sec(0);
    timerItem.setT1Sec(10);
    timerItem.setT2Sec(0);
    timerItem.setL1Loops(4);
    timerItem.setL2Loops(15);
    timerItem.setL2Pause(0);
    timerItem.setPlayListId(TimerItem.PLAYLIST_NONE);
    timerItem.setMusicChange(0);
    timerItem.setMusicShuffle(true);
    timerItem.setFadingTime(1);
    timerInsert(db, timerItem);
    //Reiki 7x3=21minutes
    timerItem = new TimerItem(1);
    timerItem.setName(myContext.getString(R.string.timers_sample3Name));
    timerItem.setT0Sec(10);
    timerItem.setT1Sec(180);
    timerItem.setT2Sec(0);
    timerItem.setL1Loops(7);
    timerItem.setL2Loops(4);
    timerItem.setL2Pause(120);
    timerItem.setPlayListId(TimerItem.PLAYLIST_NONE);
    timerItem.setMusicChange(2);
    timerItem.setMusicShuffle(true);
    timerItem.setFadingTime(2);
    timerInsert(db, timerItem);
  }

  @Override
  public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    switch (oldVersion) {
      case 1:
      case 2:
      case 3:
        final String oldTable = "sequences";
        String SQL_COMMAND = "DROP TABLE " + oldTable;
        db.execSQL(SQL_COMMAND);
        onCreate(db);
        break;
    }
  }

  //--------------------------//
  //--- Private procedures ---//
  //--------------------------//

  private TimerItem timerFromCursor(Cursor cursor) {
    TimerItem timerItem = new TimerItem(-1);
    timerItem.setId(cursor.getInt(0));
    timerItem.setName(cursor.getString(1));
    timerItem.setT0Sec(cursor.getInt(2));
    timerItem.setT1Sec(cursor.getInt(3));
    timerItem.setT2Sec(cursor.getInt(4));
    timerItem.setL1Loops(cursor.getInt(5));
    timerItem.setL2Loops(cursor.getInt(6));
    timerItem.setT1Sound(cursor.getString(7));
    timerItem.setL1Sound(cursor.getString(8));
    timerItem.setL2Sound(cursor.getString(9));
    timerItem.setEndSound(cursor.getString(10));
    timerItem.setL2Pause(cursor.getInt(11));
    timerItem.setPlayListId(cursor.getInt(12));
    timerItem.setMusicChange(cursor.getInt(13));
    timerItem.setMusicShuffle(cursor.getInt(14) > 0);
    timerItem.setFadingTime(cursor.getInt(15));
    return timerItem;
  }

  //-------------------------//
  //--- Public procedures ---//
  //-------------------------//

  TimerItem timerRead(String timerName) {
    SQLiteDatabase db = this.getReadableDatabase();
    Cursor cursor = db.query(timer_TABLE, timer_COLUMNS,
        timer_NAME + "=?", new String[]{timerName},
        null, null, null, null);
    if (cursor == null)
      return null;
    if (!cursor.moveToFirst())
      return null;
    TimerItem timerItem = timerFromCursor(cursor);
    cursor.close();
    return timerItem;
  }

  TimerItem timerRead(int timerNum) {
    SQLiteDatabase db = this.getReadableDatabase();
    //--- Read timerItem
    Cursor cursor = db.query(timer_TABLE, timer_COLUMNS,
        "CAST(" + timer_ID + " as TEXT) = ?", new String[]{"" + timerNum},
        null, null, null, null);
    if (cursor == null)
      return null;
    if (!cursor.moveToFirst())
      return null;
    TimerItem timerItem = timerFromCursor(cursor);
    cursor.close();
    return timerItem;
  }

  List<TimerItem> timerReadAll() {
    SQLiteDatabase db = this.getReadableDatabase();
    List<TimerItem> timerItemList = new LinkedList<>();
    //--- Read timerItem
    Cursor cursor = db.query(timer_TABLE, timer_COLUMNS,
        null, null, null, null,
        timer_NAME);
    if (cursor == null)
      return null;
    if (!cursor.moveToFirst()) {
      return null;
    }
    do {
      TimerItem timerItem = timerFromCursor(cursor);
      timerItemList.add(timerItem);
    } while (cursor.moveToNext());
    cursor.close();
    return timerItemList;
  }

  int timerGetNewId() {
    SQLiteDatabase db = this.getWritableDatabase();
    return timerGetNewId(db);
  }

  int timerGetNewId(SQLiteDatabase db) {
    Cursor cursor = db.rawQuery("SELECT MAX(" + timer_ID + ") FROM " + timer_TABLE, new String[]{});
    if (cursor == null)
      return 0;
    if (!cursor.moveToFirst()) {
      cursor.close();
      return 0;
    }
    int newId = cursor.getInt(0) + 1;
    cursor.close();
    return newId;
  }

  long timerInsert(TimerItem timerItem) {
    SQLiteDatabase db = this.getWritableDatabase();
    return timerInsert(db, timerItem);
  }

  ContentValues timerItem2ContentValues(TimerItem timerItem) {
    return timerItem2ContentValues(timerItem, timerItem.getId());
  }

  ContentValues timerItem2ContentValues(TimerItem timerItem, Integer newId) {
    ContentValues values = new ContentValues();
    values.put(timer_ID, newId);
    values.put(timer_NAME, timerItem.getName());
    values.put(timer_T0SEC, timerItem.getT0Sec());
    values.put(timer_T1SEC, timerItem.getT1Sec());
    values.put(timer_T2SEC, timerItem.getT2Sec());
    values.put(timer_L1LOOPS, timerItem.getL1Loops());
    values.put(timer_L2LOOPS, timerItem.getL2Loops());
    values.put(timer_T1SOUND, timerItem.getT1Sound());
    values.put(timer_L1SOUND, timerItem.getL1Sound());
    values.put(timer_L2SOUND, timerItem.getL2Sound());
    values.put(timer_ENDSOUND, timerItem.getEndSound());
    values.put(timer_L2PAUSE, timerItem.getL2Pause());
    values.put(timer_PLAYLIST, timerItem.getPlayListId());
    values.put(timer_MUSIC_CHANGE, timerItem.getMusicChange());
    values.put(timer_MUSIC_SHUFFLE, timerItem.isMusicShuffle() ? 1 : 0);
    values.put(timer_FADING_TIME, timerItem.getFadingTime());
    return values;
  }

  long timerInsert(SQLiteDatabase db, TimerItem timerItem) {
    long result;
    int newId = timerGetNewId(db);  //useless?
    timerItem.setId(newId);       //useless?
    ContentValues values = timerItem2ContentValues(timerItem);
    result = db.insert(timer_TABLE, null, values);  // insert timerItem
    return result;
  }

  long timerUpdate(TimerItem timerItem) {
    int timerId = timerItem.getId();
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = timerItem2ContentValues(timerItem, timerId);
    long result = db.update(timer_TABLE, values,
        "CAST(" + timer_ID + " as TEXT) = ?", new String[]{"" + timerId});
    return result;
  }

  long timerDelete(String timerName) {
    TimerItem timerItem = timerRead(timerName);
    if (timerItem == null) {
      return 0;
    }
    return timerDelete(timerItem.getId());
  }

  long timerDelete(int timerId) {
    SQLiteDatabase db = this.getWritableDatabase();
    long result;
    result = db.delete(timer_TABLE, timer_ID + " = ?", new String[]{"" + timerId});
    //db.close();
    return result;
  }

}
