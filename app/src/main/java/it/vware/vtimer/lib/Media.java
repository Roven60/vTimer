package it.vware.vtimer.lib;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.MediaStore;
import android.widget.Toast;

import java.util.ArrayList;

import it.vware.vtimer.R;
import it.vware.vtimer.MainActivity;
import it.vware.vtimer.item.MusicItem;

//-----------------------------------------------------------------------
//--- MEDIASTORE MANAGEMENT
//-----------------------------------------------------------------------

@SuppressWarnings("deprecation")
public class Media {
  private static final String TAG = Media.class.getSimpleName();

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

//-----------------------------------------------------------------------
//--- MEDIAPLAYER MANAGEMENT
//-----------------------------------------------------------------------

  @SuppressLint("NewApi")
  public static MediaPlayer getMusicMediaPlayer(Context myContext, String dataSource) {
    MediaPlayer mediaPlayer = new MediaPlayer();
    mediaPlayer.setAudioAttributes(
        new AudioAttributes
            .Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build());
    mediaPlayer.setLooping(false);
    mediaPlayer.setWakeMode(myContext, PowerManager.PARTIAL_WAKE_LOCK);
    mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
      @Override
      public void onCompletion(MediaPlayer mp) {
        MainActivity.writeLog(TAG, "Media: musicMediaPlayer error track completed!");
      }
    });
    try {
      mediaPlayer.setDataSource(dataSource); //Deprecated
    } catch (Exception e) {
      MainActivity.writeLog(TAG, "Media:" + e.getMessage());
      String msg = R.string.main_media_error + e.getMessage();
      Toast.makeText(myContext, msg, Toast.LENGTH_SHORT).show();
    }
    //myContext.grantUriPermission(this.getPackageName(), tpi.getMusicItem().getUri(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
    //mpMusic.setDataSource(myContext, tpi.getMusicItem().getUri());
    mediaPlayer.prepareAsync();
    return mediaPlayer;
  }

  public static MediaPlayer mediaPlayerSetUp(Context myContext, Uri soundUri) {
    MediaPlayer mediaPlayer = MediaPlayer.create(myContext, soundUri);
    mediaPlayer.setLooping(false);
    mediaPlayer.setWakeMode(myContext, PowerManager.PARTIAL_WAKE_LOCK);
    return mediaPlayer;
  }

  public static MediaPlayer mediaPlayerSetUp(Context myContext, int soundId) {
    MediaPlayer mediaPlayer = MediaPlayer.create(myContext, soundId);
    mediaPlayer.setLooping(false);
    mediaPlayer.setWakeMode(myContext, PowerManager.PARTIAL_WAKE_LOCK);
    return mediaPlayer;
  }

  public static void mediaPlayserStop(MediaPlayer mp) {
    if (mp == null)
      return;
    final MediaPlayer mpMusic = mp;
    Thread thread1 = new Thread(() -> {
      try {
        while (mpMusic.isPlaying()) {
          mpMusic.stop();
        }
      } catch (Exception ignored) {
      }
      mpMusic.release();
    });
    thread1.start();
  }
}
