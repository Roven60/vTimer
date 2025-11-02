package it.vware.vtimer.lib;

import android.Manifest;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;

import androidx.annotation.NonNull;

import it.vware.vtimer.R;
import it.vware.vtimer.MainActivity;
import it.vware.vtimer.VApp;

//-----------------------------------------------------------------------
//--- PERMISSION MANAGEMENT
//-----------------------------------------------------------------------

public class Permission {

  public static void askMemoryReadPermission(Context myContext) {
    final Context mainContext = myContext;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      if (myContext.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(myContext);
        builder.setTitle(R.string.app_memoryReadAsk_title);
        builder.setMessage(R.string.app_memoryReadAsk_text);
        builder.setPositiveButton(android.R.string.ok, null);
        builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
          @TargetApi(23)
          @Override
          public void onDismiss(DialogInterface dialog) {
            ((MainActivity)mainContext).requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE},
                VApp.PERMISSION_REQUEST_EXTERNAL_STORAGE);
          }
        });
        builder.show();
      }
    }
  }

  public static void onMemoryReadPermissionsResult(Context myContext, int requestCode, @NonNull int[] grantResults) {
      if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        Toast.makeText(myContext, R.string.app_memoryRead_granted, Toast.LENGTH_SHORT).show();
      } else {
        final android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(myContext);
        builder.setTitle(R.string.app_memoryReadDenied_title);
        builder.setMessage(R.string.app_memoryReadDenied_text);
        builder.setPositiveButton(android.R.string.ok, null);
        builder.show();
      }
  }
}
