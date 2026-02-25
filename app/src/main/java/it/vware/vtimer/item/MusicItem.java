package it.vware.vtimer.item;

import androidx.annotation.NonNull;

import java.io.Serializable;

/*
 * All String variables are returned valorized or empty, never null
 */
public class MusicItem implements Serializable {

  private int mediaId = 0;
  private long duration = 0;
  private String title = "";
  private String artist = "";
  private String data = "";
  private boolean selected = false;

  public void setMediaId(int musicId) {
    this.mediaId = musicId;
  }

  public long getDuration() {
    return duration;
  }

  public void setDuration(long duration) {
    this.duration = duration;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getArtist() {
    return artist;
  }

  public void setArtist(String artist) {
    this.artist = artist;
  }

  public String getData() { return data; }

  public void setData(String data) { this.data = data; }

  public boolean isSelected() { return selected; }

  public void setSelected(boolean selected) { this.selected = selected; }

  @NonNull
  @Override
  public String toString() {
    return "Music [mediaId=" + mediaId
        + ", duration=" + duration
        + ", title=" + title
        + ", artist=" + artist
        + ", data=" + data
        + (selected ? ", selected" : "")
        + "]";
  }

}
