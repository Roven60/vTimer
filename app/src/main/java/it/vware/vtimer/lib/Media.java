package it.vware.vtimer.lib;

import android.content.Context;
import android.database.Cursor;
import android.provider.MediaStore;

import java.util.ArrayList;

import it.vware.vtimer.item.MusicItem;

//-----------------------------------------------------------------------
//--- MEDIASTORE MANAGEMENT
//-----------------------------------------------------------------------

@SuppressWarnings("deprecation")
public class Media {

  private final static String[] playlistProjection = {
      MediaStore.Audio.Playlists._ID,
      MediaStore.Audio.Playlists.NAME
  };

  private final static String[] mediaProjection = {
      MediaStore.Audio.Media._ID,
      MediaStore.Audio.Media.DURATION,  //wrong deprecated warning
      MediaStore.Audio.Media.TITLE,
      MediaStore.Audio.Media.ARTIST,
      MediaStore.Audio.Media.DATA
  };

  public static String getPlaylistName(Context myContext, int playlistId) {
    Cursor mediaCursor = myContext.getContentResolver().query(
        MediaStore.Audio.Playlists.EXTERNAL_CONTENT_URI,    // The content URI to access table
        playlistProjection,                                 // The columns to return for each row
        MediaStore.Audio.Playlists._ID + "=?",     // Selection criteria (names)
        new String[]{playlistId + ""},                     // Selection criteria (values)
        null);                                    // The sort order for the returned rows
    if (mediaCursor == null || !mediaCursor.moveToNext())
      return null;
    int nameColumn = mediaCursor.getColumnIndex(MediaStore.Audio.Playlists.NAME);
    String plName = mediaCursor.getString(nameColumn);
    mediaCursor.close();
    return plName;
  }

  public static ArrayList<MusicItem> getMusicFromPlaylist(Context myContext, int playlistId) {
    Cursor mediaCursor = myContext.getContentResolver().query(
        MediaStore.Audio.Playlists.Members.getContentUri("external", playlistId), // The content URI to access table
        mediaProjection,                                         // The columns to return for each row
        MediaStore.Audio.Media.IS_MUSIC + "!=0",                            // Selection criteria (names)
        null,                                                              // Selection criteria (values)
        null);                                                             // The sort order for the returned rows
    ArrayList<MusicItem> trackList = new ArrayList<>();
    if (mediaCursor == null) {
      return null;
    }
    int idColumnIndex = mediaCursor.getColumnIndexOrThrow(MediaStore.Audio.Playlists.Members._ID);
    int durationColumIndex = mediaCursor.getColumnIndexOrThrow(MediaStore.Audio.Playlists.Members.DURATION);
    int titleColumIndex = mediaCursor.getColumnIndexOrThrow(MediaStore.Audio.Playlists.Members.TITLE);
    int artistColumIndex = mediaCursor.getColumnIndexOrThrow(MediaStore.Audio.Playlists.Members.ARTIST);
    int dataColumIndex = mediaCursor.getColumnIndexOrThrow(MediaStore.Audio.Playlists.Members.DATA);
    while (mediaCursor.moveToNext()) {
      MusicItem mi = new MusicItem();
      mi.setMediaId(mediaCursor.getInt(idColumnIndex));
      mi.setDuration(mediaCursor.getLong(durationColumIndex)/1000);
      mi.setTitle(mediaCursor.getString(titleColumIndex));
      mi.setArtist(mediaCursor.getString(artistColumIndex));
      mi.setData(mediaCursor.getString(dataColumIndex));
      // /storage/emulated/0/Music/Playlist - Before The Wild Night - 500327838 --- Jamendo - MP3/004-1672835-Square a Saw-Wake Up.mp3
      //mi.setUri(ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, mi.getId()));
      //  content://media/external/audio/media/7
      trackList.add(mi);
    }
    mediaCursor.close();
    return trackList;
  }

}
