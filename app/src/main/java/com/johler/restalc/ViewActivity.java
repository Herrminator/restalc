package com.johler.restalc;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

public class ViewActivity extends Activity {

  private SharedPreferences   pref_;
  private Promille            calc_;

  public ViewActivity() {
      pref_ = null;
      calc_ = null;
  }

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
    if (item.getItemId() == R.id.menu_settings) {
        finish();
        return true;
    }
    return super.onOptionsItemSelected(item);
  }
}
