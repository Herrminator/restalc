package com.johler.restalc;

import static android.app.UiModeManager.MODE_NIGHT_NO;
import static android.app.UiModeManager.MODE_NIGHT_YES;
import static android.support.v7.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.app.AppCompatDelegate;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.johler.restalc.ifc.App;

import java.util.Map;

@SuppressWarnings("SameParameterValue")
public class Restalc extends AppCompatActivity implements App<AppCompatActivity, AppCompatDelegate> {

  private static final int  MY_ACCEPTABLE_DRINKING_AGE = 16;
  private static final int DARK_MODE_DEFAULT = 2;
  // see R.array.dark_mode
  private static final Map<Integer, Integer> DARK_MODE = Map.of(0, MODE_NIGHT_YES, 1, MODE_NIGHT_NO, 2, MODE_NIGHT_FOLLOW_SYSTEM);


  private SharedPreferences   pref_   = null;
  private Resources           res_    = null;
  private ViewGroup           cnr_    = null;
  private Promille            calc_   = null;
  private float floatCtl(int id) { return Promille.parseFloatLoc(((EditText) findViewById(id)).getText().toString()); }
  private int   intCtl(int id)   { return Integer.parseInt(((EditText) findViewById(id)).getText().toString()); }
  
  private void floatCtl(int id, float val, String fmt) {
    ((EditText) findViewById(id)).setText(String.format(fmt, val));
  }
  private void floatCtl(int id, float val)                              { floatCtl(id, val, "%.2f"); }
  private void floatCtl(int id, String prefKey, String fmt, float dflt) { floatCtl(id, pref_.getFloat(prefKey, dflt), fmt);  }
  private void floatCtl(int id, String prefKey, float dflt)             { floatCtl(id, prefKey, "%.2f", dflt); }

  private void intCtl(int id, String prefKey, String fmt, int dflt) {
    ((EditText) findViewById(id)).setText(String.format(fmt, pref_.getInt(prefKey, dflt)));
  }
  private void intCtl(int id, String prefKey, int dflt) { intCtl(id, prefKey, "%d", dflt); }

  @SuppressWarnings("ApplySharedPref")
  public void savePreferences() {
    SharedPreferences.Editor ed = pref_.edit();
    ed.putFloat("time",   floatCtl(R.id.edit_time));
    ed.putInt(  "meal",   ((Spinner)  findViewById(R.id.spinner_meal)).getSelectedItemPosition());
    ed.putInt(  "sex",    ((Spinner)  findViewById(R.id.spinner_sex)) .getSelectedItemPosition());
    ed.putInt(  "weight", intCtl(R.id.edit_weight));
    ed.putInt(  "height", intCtl(R.id.edit_height));
    ed.putInt(  "age",    intCtl(R.id.edit_age));
    ed.putFloat("legal",  floatCtl(R.id.edit_legal));

    ed.putInt(  "dark",    ((Spinner)  findViewById(R.id.spinner_dark)).getSelectedItemPosition());

    calc_.setConfig(ed, ((Spinner)findViewById(R.id.spinner_method)).getSelectedItemPosition(),
                    floatCtl(R.id.edit_var), floatCtl(R.id.edit_rate), floatCtl(R.id.edit_rvar),
                    floatCtl(R.id.edit_rf),  floatCtl(R.id.edit_rm),
                    // TODO: UI for those:
                    calc_.getRFVar(),   calc_.getRMVar());
    
    ed.putInt("settings", findViewById(R.id.layout_settings).getVisibility());
    ed.putInt("advanced", findViewById(R.id.layout_advanced).getVisibility());
    
    saveDrinks(ed);
    ed.commit(); // Do *NOT* us ed.apply(), in case we're force closing...
  }
  
  private void loadPreferences() {
    floatCtl(R.id.edit_time, "time", 3.0f);
    ((Spinner)   findViewById(R.id.spinner_meal)).setSelection(pref_.getInt("meal", Promille.REGULAR), false);
    ((Spinner)   findViewById(R.id.spinner_sex)) .setSelection(pref_.getInt("sex",  Promille.MALE), false);
    intCtl(R.id.edit_weight, "weight", 85);
    intCtl(R.id.edit_height, "height", 180);
    intCtl(R.id.edit_age,    "age",    42);
    floatCtl(R.id.edit_legal,"legal",  0.5f);
    
    ((Spinner)   findViewById(R.id.spinner_method)).setSelection(calc_.getMethod(), false);
    floatCtl(R.id.edit_var,  calc_.getVarPref());
    floatCtl(R.id.edit_rate, calc_.getRate());
    floatCtl(R.id.edit_rvar, calc_.getRVar(),    "%.4f");
    floatCtl(R.id.edit_rf,   calc_.getRFemale(), "%.4f");
    floatCtl(R.id.edit_rm,   calc_.getRMale(),   "%.4f");
    
    int v = pref_.getInt("settings", View.VISIBLE);
    findViewById(R.id.layout_settings).setVisibility(v);
    ((CheckedTextView) findViewById(R.id.label_settings)).setChecked(v == View.VISIBLE);
    ((Spinner)   findViewById(R.id.spinner_dark)).setSelection(pref_.getInt("dark", DARK_MODE_DEFAULT), false);

    v = pref_.getInt("advanced", View.GONE);
    findViewById(R.id.layout_advanced).setVisibility(v);
    ((CheckedTextView) findViewById(R.id.label_advanced)).setChecked(v == View.VISIBLE);
    
    createDrinks(pref_.getString("drinks", res_.getString(R.string.sample_drinks)));
    
    enableControls();
  }

  private void saveDrinks(SharedPreferences.Editor ed) {
    String drinkDef = "";
    float  alc      = 0.0f, amt = 0.0f;
    for (int i = 0; i < cnr_.getChildCount(); i++) {
      DrinkItemView drink = (DrinkItemView) cnr_.getChildAt(i);
        //noinspection StringConcatenationInLoop
        drinkDef += drink.getName() + ";" + drink.getPercent().toString() + ";" + drink.getAmount();
      if (i + 1 < cnr_.getChildCount()) drinkDef += "|";
      alc += drink.getAlcohol();
      amt += drink.getAmount();
    }
    ed.putString("drinks", drinkDef);
    ed.putFloat("alcohol", alc);
    ed.putFloat("liquids", amt);
  }
  
  private void createDrinks(String drinkDef) {
    String[] drinks = drinkDef.split("\\|");
    if (drinks.length < 1) return; // someone should have mad sure that there's at least one!
    cnr_.removeAllViews();
    for (int i = 0; i < drinks.length; i++) {
      String[] vals = drinks[i].split(";");
      assert vals.length == 3;
      DrinkItemView drink = new DrinkItemView(this, vals[0], Float.parseFloat(vals[1]), Float.parseFloat(vals[2]), i == 0);
      cnr_.addView(drink);
    }
  }
  
  private void enableControls() {
    boolean isWatson = ((Spinner)   findViewById(R.id.spinner_method)).getSelectedItemPosition() == Promille.WIDMARK_WATSON;
    findViewById(R.id.edit_height).setEnabled( isWatson);
    findViewById(R.id.edit_age)   .setEnabled( isWatson);
    findViewById(R.id.edit_var)   .setEnabled( isWatson); // TODO: widmark m/f-var controls
    findViewById(R.id.edit_rf)    .setEnabled(!isWatson);
    findViewById(R.id.edit_rm)    .setEnabled(!isWatson);
  }

  private int nightModeFromSelection(int sel) {
      // if Map.getOrDefault can produce a NPE, then there's no need to use it...
      Integer mode = DARK_MODE.get(sel);
      if (mode == null)  mode = MODE_NIGHT_FOLLOW_SYSTEM;
      return mode;
  }

  private void setDarkMode(boolean fromUi, boolean allowRestart) {
      // TODO: this should all happen automatically - at least on SDK 29+ (Android 10+)
      int mode = nightModeFromSelection(fromUi ?
              ((Spinner) findViewById(R.id.spinner_dark)).getSelectedItemPosition() :
              pref_.getInt("dark", DARK_MODE_DEFAULT));

      Util.setDarkMode(this, allowRestart, mode);
  }

  protected DrinkItemView getSelectedDrink() {
    for (int i = 0; i < cnr_.getChildCount(); i++) {
      if (cnr_.getChildAt(i).hasFocus())
        return (DrinkItemView) cnr_.getChildAt(i);
    }
    return null;
  }

  protected void deleteDrink(DrinkItemView drink) {
    if (drink == null) return;
    ViewGroup cnr = (ViewGroup) drink.getParent();
    if (cnr.getChildCount() > 1) {
      cnr.removeView(drink);
      ((DrinkItemView) cnr.getChildAt(0)).setFocused(true);
    }
    else
      Toast.makeText(this, R.string.error_drink_required, Toast.LENGTH_SHORT).show();
  }
  
  public void onViewRestalc(View ctl) {
    savePreferences();

    if (pref_.getInt("age", 0) < MY_ACCEPTABLE_DRINKING_AGE)
      Toast.makeText(this, "You're sure you're old enough to drink?", Toast.LENGTH_LONG).show();

    Intent intent = new Intent(Intent.ACTION_VIEW).setClass(this, ViewActivity.class);
    startActivity(intent);
  }
  
  public void onToggleSettings(View ctl) {
    View settings = findViewById(R.id.layout_settings);
    boolean v = settings.getVisibility() == View.VISIBLE;
    settings.setVisibility(v ? View.GONE : View.VISIBLE);
    ((CheckedTextView) findViewById(R.id.label_settings)).setChecked(!v);
  }
  
  public void onToggleAdvanced(View ctl) {
    View settings = findViewById(R.id.layout_advanced);
    boolean v = settings.getVisibility() == View.VISIBLE;
    settings.setVisibility(v ? View.GONE : View.VISIBLE);
    ((CheckedTextView) findViewById(R.id.label_advanced)).setChecked(!v);
  }
  
  public void onResetAll(View ctl) {
    // TODO: confirm
    String drinks = pref_.getString("drinks", res_.getString(R.string.sample_drinks));
    SharedPreferences.Editor ed = pref_.edit();
    ed.clear();
    ed.putString("drinks", drinks);
    ed.apply();
    loadPreferences();
  }
  
  public void onShowInfo(View ctl) {
    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(res_.getString(R.string.url_advhelp))));
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);

      res_  = getResources();
      pref_ = getSharedPreferences("restalc-prefs", MODE_PRIVATE);
      calc_ = new Promille(pref_);

      setContentView(R.layout.activity_restalc);
      cnr_  = findViewById(R.id.list_drinks);

      setDarkMode(false, false);

  }

  @Override
  protected void onResume() {
    super.onResume();
      // According to http://developer.android.com/reference/android/app/Activity.html,
      // onResume gets called after onCreate anyway, so load the preferences here
      loadPreferences();

      // set the listeners after loading the preferences to avoid callbacks during loading
      ((Spinner)   findViewById(R.id.spinner_dark)).setOnItemSelectedListener(new OnItemSelectedListener() {
          @Override public void onItemSelected(AdapterView<?> parent, View ctl, int pos, long id) { setDarkMode(true, true); }
          @Override public void onNothingSelected(AdapterView<?> parent) { }
      });
      ((Spinner)   findViewById(R.id.spinner_method)).setOnItemSelectedListener(new OnItemSelectedListener() {
          @Override public void onItemSelected(AdapterView<?> parent, View ctl, int pos, long id) { enableControls(); }
          @Override public void onNothingSelected(AdapterView<?> parent) { }
      });
  }
  
  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
      getMenuInflater().inflate(R.menu.activity_restalc, menu);
      return true;
  }
  
  @Override
  public boolean onPrepareOptionsMenu(Menu menu) {
    boolean onDrink = getSelectedDrink() != null;
    menu.findItem(R.id.menu_delete).setEnabled(onDrink);
    menu.findItem(R.id.menu_edit).setEnabled(onDrink);
    
    return super.onPrepareOptionsMenu(menu);
  }

  @SuppressLint("NonConstantResourceId")
  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    DrinkItemView drink;

    switch (item.getItemId()) {
      case R.id.menu_ok: {
        onViewRestalc(null);
        return true;
      }
      case R.id.menu_delete: {
        deleteDrink(getSelectedDrink());
        return true;
      }
      case R.id.menu_edit: {
        drink = getSelectedDrink();
        if (drink != null) drink.edit(this);
        return true;
      }
      case R.id.menu_new: {
        drink = new DrinkItemView(this, null, 0.0f, 0.0f, true);
        cnr_.addView(drink);
        drink.edit(this);
        drink.requestFocus();
        return true;
      }
    }
    return super.onOptionsItemSelected(item);
  }

  @SuppressLint("NonConstantResourceId")
  @Override
  public boolean onContextItemSelected(MenuItem item) {
    switch (item.getItemId()) {
      case R.id.drink_item_delete: {
        deleteDrink(((DrinkItemView.ContextMenuInfo) item.getMenuInfo()).getView());
        return true;
      }
      case R.id.drink_item_edit: {
        DrinkItemView drink = ((DrinkItemView.ContextMenuInfo) item.getMenuInfo()).getView();
        drink.edit(drink.getContext());
        return true;
      }
      case R.id.drink_item_new: {
        DrinkItemView drink = new DrinkItemView(this, null, 0.0f, 0.0f, true);
        cnr_.addView(drink);
        drink.edit(this);
        drink.requestFocus();
        return true;
      }
    }
    return super.onContextItemSelected(item);
  }

  @Override
  protected void onPause() {
    savePreferences();
    super.onPause();
  }
}
