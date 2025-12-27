package com.johler.restalc;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.Menu;
import android.webkit.WebSettings;
import android.webkit.WebView;

import java.util.IllegalFormatConversionException;

@SuppressWarnings("SameParameterValue")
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

    WebView viewer = findViewById(R.id.webview);
    WebSettings set = viewer.getSettings();

    set.setDefaultTextEncodingName("utf-8");
    set.setUseWideViewPort(true);
    set.setLoadWithOverviewMode(true);
    set.setBuiltInZoomControls(true);

    set.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING);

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
              e +"<br>Conversion: " + e.getConversion()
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
