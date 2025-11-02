package it.vware.vtimer;

import android.os.Bundle;
import android.webkit.WebView;
import java.util.Locale;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import it.vware.vtimer.lib.File;

public class HtmlActivity extends AppCompatActivity {

  String usrLanguage ="?";

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_html);
    Toolbar toolbar = findViewById(R.id.html_toolbar);
    setSupportActionBar(toolbar);
    ActionBar actionBar = getSupportActionBar();
    if (actionBar != null) {
      actionBar.setDisplayHomeAsUpEnabled(true);
      actionBar.setDisplayShowHomeEnabled(true);
    }
    usrLanguage = Locale.getDefault().getLanguage();  //it
    if (usrLanguage==null)
      usrLanguage = "";
    else
      usrLanguage = usrLanguage.toUpperCase();
    WebView myWebView = findViewById(R.id.webview);
    Bundle extras = getIntent().getExtras();
    String sUrl = null;
    if (extras != null)
      sUrl = extras.getString("URL");
    if (sUrl == null || sUrl.isEmpty()) {
      finish();
      return;
    }

    String appVersion = getString(R.string.app_name) + (VApp.appInfo != null ? " " + VApp.appInfo.versionName : "");
    String sData;
    if (sUrl.charAt(0) == 'A') {  //About
      if (actionBar != null)
        actionBar.setTitle(R.string.main_menu_about);
      if (usrLanguage.equalsIgnoreCase("IT"))
        sData = File.readAssetsFile(this, "about_IT.htm");
      else
        sData = File.readAssetsFile(this, "about_EN.htm");
      sData = sData.replace("@VERSION@", appVersion);
      myWebView.loadDataWithBaseURL("file:///android_asset/", sData, "text/html", "UTF-8", "about:blank");
/*
    } else if (sUrl.charAt(0) == 'H') {  //Help {
      if (actionBar != null)
        actionBar.setTitle(R.string.main_menu_help);
      if (usrLanguage.equals("IT"))
        sData = VApp.readAssetsFile(this, "help_IT.htm");
      else
        sData = VApp.readAssetsFile(this, "help_EN.htm");
      sData = sData.replace("@VERSION@", appVersion);
      myWebView.loadDataWithBaseURL("file:///android_asset/", sData, "text/html", "UTF-8", "about:blank");
*/
    }
  }

}
