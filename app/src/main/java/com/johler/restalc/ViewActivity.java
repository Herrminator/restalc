package com.johler.restalc;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

public class ViewActivity extends Activity {

  private SharedPreferences   pref_   = null;
  private Promille            calc_   = null;
  
  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    pref_ = getSharedPreferences("restalc-prefs", MODE_PRIVATE);
    calc_ = new Promille(pref_);

    setContentView(R.layout.activity_view);
    
    calc_.calc(pref_.getFloat("alcohol", 0f),
               pref_.getFloat("time",    0f),
               pref_.getInt(  "meal",    Promille.REGULAR),
               pref_.getInt(  "sex",     Promille.MALE),
               pref_.getInt(  "age",     0),
               pref_.getInt(  "height",  0) / 100f,
               pref_.getInt(  "weight",  0),
               pref_.getFloat("legal",   0.0f));

    ((GraphView)findViewById(R.id.graph_view)).setCalculator(calc_);

/*
    TextView test = (TextView) findViewById(R.id.debug_text);
    test.setText("Time: "    + Float.toString(pref_.getFloat("time", 0f)) + "\n" +
                 "Meal: "    + Integer.toString(pref_.getInt("meal", -1)) + "\n" +
                 "Sex:  "    + Integer.toString(pref_.getInt("sex", -1)) + "\n" +
                 "Alcohol: " + Float.toString(pref_.getFloat("alcohol", 0f) * 1000f) + " mg\n" +
                 "Drinks: "  + Float.toString(pref_.getFloat("liquids", 0f)) + " l\n" +
                 "Max. Conc.: " + Float.toString(calc_.getConcentration()) + " %o\n" +
                 "r-Factor: "   + Float.toString(calc_.getReduction()) + "\n" +
                 "TBW: "        + Float.toString(calc_.getTBW()) + "\n" +
                 ""
                );
*/
  }

  public void onViewDetails(View ctl) {
    Intent intent = new Intent(Intent.ACTION_VIEW).setClass(this, DetailsActivity.class);
    startActivity(intent);
  }
  
  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.activity_view, menu);
    return true;
  }
  
  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_settings:
        finish();
        return true;
    }
    return super.onOptionsItemSelected(item);
  }
}
