package it.vware.vtimer.item;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.ArrayList;

//@SuppressWarnings("serial")
//with this annotation we are going to hide compiler warning

/*
 * All String variables are returned valued or empty, never null
 */
public class TimerItem implements Serializable {

  //--- Intent values ---
  public final static String TIMER_ITEM = "TIMER_ITEM";
  public final static String PLAYLIST_ID = "PLAYLIST_ID";
  public final static int PHASE_T0 = 12;
  public final static int PHASE_T1 = 14;
  public final static int PHASE_T2 = 16;
  public final static int PHASE_L2PAUSE = 18;

  public final static int PLAYLIST_NONE = -1;
  public final static int TIME_T0 = 12;
  public final static int TIME_T1 = 13;
  public final static int TIME_T2 = 15;
  public final static int TIME_L2_WAIT = 17;
  public final static int NUMBER_LOOP1 = 22;
  public final static int NUMBER_LOOP2 = 24;
  public final static int NUMBER_FADING = 26;
  public final static int SOUND_T1 = 32;
  public final static int SOUND_L1 = 34;
  public final static int SOUND_L2 = 36;
  public final static int SOUND_END = 38;
  public final static int CHANGE_ON_REPETITION = 1;
  public final static int CHANGE_ON_CYCLE = 2;
  public final static int CHANGE_ON_ITEM = 0;

  //---
  private int id;
  private String name = "";
  private int t0Sec = 0;
  private int t1Sec = 0, t2Sec = 0;
  private int l1Loops = 1, l2Loops = 1;
  private String t1Sound = ""; // Uri.toString()
  private String l1Sound = ""; // Uri.toString()
  private String l2Sound = ""; // Uri.toString()
  private String endSound = ""; // Uri.toString()
  private int l2Pause = 0;
  private int playListId = PLAYLIST_NONE;
  private int musicChange = CHANGE_ON_ITEM;
  private boolean musicShuffle = false;
  private int fadingTime = 2;
  private int phase = PHASE_T0;
  private int remainingTime = 0;  //used to pass calculated value between service and app
  private ArrayList<MusicItem> trackList;   //used to pass values between service and app
  private String musicTitle = "";   //used to pass value between service and app

  public TimerItem(int id) {
    super();
    this.id = id;
  }

  public TimerItem(TimerItem ti) {
    super();
    this.id = ti.getId();
    this.name = ti.getName();
    this.t0Sec = ti.getT0Sec();
    this.t1Sec = ti.getT1Sec();
    this.t2Sec = ti.getT2Sec();
    this.l1Loops = ti.getL1Loops();
    this.l2Loops = ti.getL2Loops();
    this.t1Sound = ti.getT1Sound();
    this.l1Sound = ti.getL1Sound();
    this.l2Sound = ti.getL2Sound();
    this.endSound = ti.getEndSound();
    this.l2Pause = ti.getL2Pause();
    this.playListId = ti.getPlayListId();
    this.musicChange = ti.getMusicChange();
    this.musicShuffle = ti.isMusicShuffle();
    this.fadingTime = ti.getFadingTime();
    this.phase = ti.getPhase();
    this.remainingTime = ti.getRemainingTime();
    this.trackList = ti.getTrackList();
    this.musicTitle = ti.getMusicTitle();
  }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String value) {
    if (value != null)
      this.name = value.trim();
  }

  public int getT0Sec() {
    return t0Sec;
  }

  public void setT0Sec(int t0Sec) {
    this.t0Sec = t0Sec;
  }

  public int decAndGetT0Sec() {
    t0Sec--;
    return t0Sec;
  }

  public int getT1Sec() {
    return t1Sec;
  }

  public void setT1Sec(int t1Sec) {
    this.t1Sec = t1Sec;
  }

  public int decAndGetT1Sec() {
    t1Sec--;
    return t1Sec;
  }

  public int getT2Sec() {
    return t2Sec;
  }

  public void setT2Sec(int t2Sec) {
    this.t2Sec = t2Sec;
  }

  public int decAndGetT2Sec() {
    t2Sec--;
    return t2Sec;
  }

  public int getL1Loops() {
    return l1Loops;
  }

  public void setL1Loops(int l1Loops) {
    this.l1Loops = l1Loops;
  }

  public int decAndGetL1Loops() {
    l1Loops--;
    return l1Loops;
  }


  public int getL2Loops() {
    return l2Loops;
  }

  public void setL2Loops(int l2Loops) {
    this.l2Loops = l2Loops;
  }

  public int decAndGetL2Loops() {
    l2Loops--;
    return l2Loops;
  }

  public String getT1Sound() {
    return t1Sound;
  }

  public void setT1Sound(String sound) {
    if (sound != null)
      this.t1Sound = sound;
  }

  public String getL1Sound() {
    return l1Sound;
  }

  public void setL1Sound(String sound) {
    if (sound != null)
      this.l1Sound = sound;
  }

  public String getL2Sound() {
    return l2Sound;
  }

  public void setL2Sound(String sound) {
    if (sound != null)
      this.l2Sound = sound;
  }

  public String getEndSound() {
    return endSound;
  }

  public void setEndSound(String sound) {
    if (sound != null)
      this.endSound = sound;
  }

  public int getL2Pause() {
    return l2Pause;
  }

  public void setL2Pause(int l2Pause) {
    this.l2Pause = l2Pause;
  }

  public int decAndGetL2Pause() {
    l2Pause--;
    return l2Pause;
  }

  public int getFadingTime() {
    return fadingTime;
  }

  public void setFadingTime(int fadingTime) {
    this.fadingTime = fadingTime;
  }

  public int getPlayListId() {
    return playListId;
  }

  public void setPlayListId(int playListId) {
    this.playListId = playListId;
  }

  public int getMusicChange() {
    return musicChange;
  }

  public void setMusicChange(int musicChange) {
    this.musicChange = musicChange;
  }

  public boolean isMusicShuffle() {
    return musicShuffle;
  }

  public void setMusicShuffle(boolean musicShuffle) {
    this.musicShuffle = musicShuffle;
  }

  public int getPhase() {
    return phase;
  }

  public void setPhase(int timerPhase) {
    this.phase = timerPhase;
  }

  public void setRemainingTime(int remainingTime) {
    this.remainingTime = remainingTime;
  }

  public int getRemainingTime() {
    return remainingTime;
  }

  public ArrayList<MusicItem> getTrackList() {
    return trackList;
  }

  public void setTrackList(ArrayList<MusicItem> trackList) {
    this.trackList = trackList;
  }

  public String getMusicTitle() {
    return musicTitle;
  }

  public void setMusicTitle(String musicTitle) {
    this.musicTitle = musicTitle;
  }

  public boolean isEnhanced() {
    return getT0Sec() > 0 || getT2Sec() > 0 || getL2Pause() > 0;
  }

  public int getTotalTime() {
    int totalTime;
    if (isEnhanced()) {
      totalTime = t0Sec + ((t1Sec + t2Sec) * l1Loops + l2Pause) * l2Loops - l2Pause;
    } else {
      totalTime = t1Sec * l1Loops * l2Loops;
    }
    return totalTime;
  }


  @NonNull
  @Override
  public String toString() {
    return "TimerItem ["
        + "id=" + id
        + ", name=" + name
        + ", t0Sec=" + t0Sec
        + ", t1Sec=" + t1Sec
        + ", t2Sec=" + t2Sec
        + ", l1Loops=" + l1Loops
        + ", l2Loops=" + l2Loops
        + ", l2Pause=" + l2Pause
        + ", phase=" + phase
        + ", remainingTime=" + remainingTime
        + ", t1Sound=" + t1Sound
        + ", l1Sound=" + l1Sound
        + ", l2Sound=" + l2Sound
        + ", endSound=" + endSound
        + ", playlist=" + playListId
        + ", musicChange=" + musicChange
        + ", musicshuffle=" + musicShuffle
        + ", fadingTime=" + fadingTime
        + "]";
  }

}