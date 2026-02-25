package it.vware.vtimer.lib;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

//-----------------------------------------------------------------------
//--- FILE MANAGEMENT
//-----------------------------------------------------------------------

public class File {

  public static String readAssetsFile(Context context, String fileName) {
    final String mimeType= "UTF-8";
    BufferedReader reader = null;
    StringBuilder result = new StringBuilder();
    try {
      reader = new BufferedReader(
          new InputStreamReader(context.getAssets().open(fileName), mimeType));
      String mLine;
      while ((mLine = reader.readLine()) != null) {
        result.append(mLine);
      }
    } catch (IOException e) {
      //Utils.logWrite(Constants.LOG_ERROR, "READASSETSFILE", e.toString());
    } finally {
      if (reader != null) {
        try {
          reader.close();
        } catch (IOException e) {
          //
        }
      }
    }
    return result.toString();
  }

//  public static File[] getFolders(String pathname) {
//    File myDirectory = new File(pathname);
//    return myDirectory.listFiles(new FileFilter() {
//      @Override
//      public boolean accept(File pathname1) {
//        return pathname1.isDirectory();
//      }
//    });
//  }


}
