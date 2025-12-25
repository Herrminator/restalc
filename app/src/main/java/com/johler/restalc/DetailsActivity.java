package com.johler.restalc;

import java.util.IllegalFormatConversionException;

import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.Menu;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class DetailsActivity extends Activity {

  private Resources           res_    = null;

  private String rstr(int id)                { return res_.getString(id); }
  private String rstr(int id, Object... obj) { return res_.getString(id, obj); }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    res_  = getApplicationContext().getResources();

    setContentView(R.layout.activity_details);

    SharedPreferences pref = getSharedPreferences("restalc-prefs", MODE_PRIVATE);
    Promille calc = new Promille(pref);

    calc.calc(pref.getFloat("alcohol", 0f),
               pref.getFloat("time",    0f),
               pref.getInt(  "meal",    Promille.REGULAR),
               pref.getInt(  "sex",     Promille.MALE),
               pref.getInt(  "age",     0),
               pref.getInt(  "height",  0) / 100f,
               pref.getInt(  "weight",  0),
               pref.getFloat("legal",   0.0f));

/*
    int screenSize = res_.getConfiguration().screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK;

    WebSettings.TextSize[] fonts = {WebSettings.TextSize.NORMAL, WebSettings.TextSize.SMALLER, WebSettings.TextSize.NORMAL, WebSettings.TextSize.LARGER, WebSettings.TextSize.LARGEST};
    WebSettings.TextSize   font  = fonts[Math.min(screenSize, Configuration.SCREENLAYOUT_SIZE_XLARGE)];
    int                    zoom  = 0;

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
      int density = res_.getConfiguration().densityDpi;
      zoom = 100;
      if      (density <= DisplayMetrics.DENSITY_LOW)    zoom = 50;
      else if (density <  DisplayMetrics.DENSITY_MEDIUM) zoom = 75;
      else if (density >= DisplayMetrics.DENSITY_HIGH)   zoom = 125;
      else if (density >= DisplayMetrics.DENSITY_XHIGH)  zoom = 150;
    }
*/

    WebView viewer = findViewById(R.id.webview);
    WebSettings set = viewer.getSettings();

    set.setDefaultTextEncodingName("utf-8");
    set.setUseWideViewPort(true);
    set.setLoadWithOverviewMode(true);
    set.setBuiltInZoomControls(true);

/*
    if (zoom != 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
      set.setTextZoom(zoom);
    } else {
      set.setTextSize(font);
    }
*/
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
      set.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING);
    } else
      viewer.setInitialScale(100);

    Promille.Val max = calc.rest(calc.getDelayed());

    String html;

    try {
        html = rstr(R.string.html_details
            , calc.getConcentration()
            , GraphView.hm(calc.getTime(), 0f, "%d:%02d")
            , calc.getMealDelay() * 60
            , res_. getStringArray(R.array.sex)[pref.getInt("sex", Promille.MALE)]
            , pref.getInt("age",    0)
            , pref.getInt("height", 0)
            , pref.getInt("weight", 0)
            , pref.getFloat("liquids", 0f)
            , pref.getFloat("alcohol", 0f) * 1000f
            , calc.getTBW()
            , calc.getReduction()
            , rstr( calc.getMethod() == Promille.WIDMARK ? R.string.html_widmark : R.string.html_watson)
            , calc.rest(calc.getTime()).avg    // ‰ right after drinking
            , GraphView.hm(calc.getDelayed(), 0f, "%d:%02d") // time for max. ‰
            , max.avg // avg. max. ‰
            , GraphView.hm(calc.timeFor(max, 0.0f).add(calc.getDelayed()).avg, 0f, "%d:%02d") // sober after
        );
    } catch (IllegalFormatConversionException e) {
      html = "<html><body>"+
      e.toString() +"<br>Conversion: " + String.valueOf(e.getConversion())
      +"</pre></body></html>";
    }
    viewer.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
  }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.activity_details, menu);
    return true;
  }
}
