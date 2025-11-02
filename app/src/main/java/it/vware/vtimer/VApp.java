package it.vware.vtimer;

import android.app.Application;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;


public class VApp extends Application {
  //private static final String TAG = VApp.class.getSimpleName();

  //--- Constants must be static
  public static final long ONE_SECOND = 1000;
  public static PackageInfo appInfo = null;
  public static final int PERMISSION_REQUEST_EXTERNAL_STORAGE = 1;


  static String getTimeString(int seconds) {
    int iHour = seconds / 3600;
    int iMin = seconds / 60 - (iHour * 60);
    int iSec = seconds - (iHour * 3600) - (iMin * 60);
    return (iHour > 0 ? iHour + ":" : "")
        + (iMin > 0 ? (iMin < 10 ? "0" + iMin : iMin) +":" : "") + (iSec < 10 ? "0" + iSec : iSec);
  }

  //-----------------------------------//
  //--- Application events override ---//
  //-----------------------------------//
  @Override
  public void onCreate() {
    super.onCreate();
    try {
      appInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
    } catch (PackageManager.NameNotFoundException e) {
      appInfo = null;
    } //used by MainActivity for "About ..."
  }

}
