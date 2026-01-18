package com.johler.restalc;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.support.annotation.NonNull;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Objects;


public class Promille {
  public static final int    REGULAR = 2;
  public static final int    FEMALE  = 0;
  public static final int    MALE    = 1;

  public static final int    WIDMARK = 0;
  public static final int    WIDMARK_WATSON = 1;
  
  public static final float  RHO_BLOOD = 1.0550f;
  public static final float  RHO_ALC   = 0.7913f;
  
  public static final float[] DELAYS    = { 0.5f, 1.0f, 1.5f, 2.0f }; // corresponds to @strings/meals

  // Results
  float tbw_   = 0f;
  float r_     = 0f;
  float conc_  = 0f;
  float var_   = 0f;
  float delayed_ = 0f;
  float meal_  = 0f;
  float time_  = 0f;
  float legal_ = 0f;
  
  public static class Val {
    public float min = 0f, avg = 0f, max;
    public Val() {}
    public Val(float mn, float av, float mx) { min = mn; avg = av; max = mx; }
    
    public Val add(float rhs)  { return new Val(min + rhs, avg + rhs, max + rhs); } public Val sub(float rhs) { return add(-rhs); }
    public Val mult(float rhs) { return new Val(min * rhs, avg * rhs, max * rhs); } public Val div(float rhs) { return mult(1f/rhs); }

      @Override @NonNull @SuppressLint("DefaultLocale") // the conversion is for debugging / information only
      public String toString() {
          return String.format("Val{min=%.3f, avg=%.3f, max=%.3f}", min, avg, max);
      }
  }

  public static float parseFloatLoc(String s) {
    try {
      return Objects.requireNonNull(NumberFormat.getNumberInstance().parse(s)).floatValue();
    } catch (ParseException exc) {
      return 0.0f; // behave like C
    }
  }
  
  private final SharedPreferences pref_;
  
  public Promille(SharedPreferences pref) {
    pref_ = pref;
  }
  
  public Promille(Context ctx) {
    this(ctx.getSharedPreferences("promille-prefs", Context.MODE_PRIVATE));
  }
  
  /*
   * Total Body Water
   */
  public float TBW(int sex, int age, float height, float weight) {
    // http://de.wikipedia.org/wiki/Blutalkoholkonzentration#Berechnung_der_BAK
    if (sex == FEMALE) return 0.203f - 0.07000f * age + 0.1069f * height * 100.0f + 0.2466f * weight;
    else               return 2.447f - 0.09516f * age + 0.1074f * height * 100.0f + 0.3362f * weight;
  }

    /**
     * Calculate the concentration and delays according to Widmark or Widmark / Watson.<br/>
     *
     * @param alcohol - consumed
     * @param time - to consume
     * @param meal - considered for delays
     * @param sex - see documentation
     * @param age - same
     * @param height - same
     * @param weight - same
     * @param legal - legal alcohol concentration limit
     */
  public void calc(float alcohol, float time, int meal, int sex, int age, float height, float weight, float legal) {
    if (getMethod() == WIDMARK_WATSON) {
      tbw_ = TBW(sex, age, height, weight);
      r_   = tbw_ / 0.8f / weight * RHO_BLOOD;
      var_ = getVarPref();
    } else if (sex == FEMALE) {
      r_   = getRFemale();
      var_ = getRFVar();
    } else {
      r_   = getRMale();
      var_ = getRMVar();
    }
    conc_    = 1000f * alcohol / weight / r_;
    delayed_ = time + DELAYS[meal];
    meal_    = DELAYS[meal];
    time_    = time;
    legal_   = legal;
  }

  /*
   * Calculate the remaining concentration after starting with `conc`
   */
  private float rest(float conc, float delayed, float time, float rate, float rateVar) {
    float cmax = conc;
    if (delayed != 0f)
      cmax = cmax - delayed * (rate + rateVar) + 0.09f;
    float rest = time < delayed ? cmax * time / delayed :
                                  cmax - (time - delayed) * (rate + rateVar);
    return Math.max(rest, 0f);
  }

    /**
     * Calculate the remaining concentration starting from the currently set value.
     *
     * @param time - time after current measurement / calculation
     * @return a {@link Promille.Val}-object containing the error margins.
     */
  public Val rest(float time) {
    float conc = getConcentration(), delayed = getDelayed(), var = getVar(),
          rate = getRate(),          rvar    = getRVar();
    Val val = new Val();
    val.avg = rest(conc,            delayed, time, rate,  0f);
    val.min = rest(conc * (1f-var), delayed, time, rate,  rvar);
    val.max = rest(conc * (1f+var), delayed, time, rate, -rvar);
    return val;
  }

  public Val timeFor(Val from, float conc) {
    Val neew = new Val();
    float rate = getRate(), rvar = getRVar();
    neew.avg = Math.max((from.avg-conc) / (rate),      0f); 
    neew.min = Math.max((from.min-conc) / (rate+rvar), 0f);
    neew.max = Math.max((from.max-conc) / (rate-rvar), 0f);
    return neew;
  }
  
  // getter, results
  public float getReduction()     { return r_; }
  public float getConcentration() { return conc_; }
  public float getDelayed()       { return delayed_; }
  public float getVar()           { return var_; }
  public float getTBW()           { return tbw_; }
  public float getMealDelay()     { return meal_; }
  public float getTime()          { return time_; }
  public float getLegal()         { return legal_; }
  
  // getter, calculation constants
  public int   getMethod()  { return pref_.getInt(  "method", WIDMARK_WATSON); }
  public float getVarPref() { return pref_.getFloat("var",    0.04f); }    // Error factor
  public float getRate()    { return pref_.getFloat("rate",   0.15f); }    // Metabolism rate 
  public float getRVar()    { return pref_.getFloat("rvar",   0.042f); }   // Rate Error factor
  public float getRFemale() { return pref_.getFloat("rf",     0.66f); }    // Rate correction
  public float getRMale()   { return pref_.getFloat("rm",     0.73f); }    // Rate correction
  public float getRFVar()   { return pref_.getFloat("rfv",    0.082f); }   // Rate correction error factor
  public float getRMVar()   { return pref_.getFloat("rmv",    0.067f); }   // Rate correction error factor

  public void setConfig(SharedPreferences.Editor ed,
                        int   method, float var, float rate, float rvar,
                        float rf,     float rm,  float rfv,  float rmv)
  {
    ed.putInt(  "method", method);    ed.putFloat("var",    var);
    ed.putFloat("rate",   rate);      ed.putFloat("rvar",   rvar);
    ed.putFloat("rf",     rf);        ed.putFloat("rm",     rm);
    ed.putFloat("rfv",    rfv);       ed.putFloat("rmv",    rmv);
  }
  
  public void setConfig(int   method, float var, float rate, float rvar,
                        float rf,     float rm,  float rfv,  float rmv)
  {
    SharedPreferences.Editor ed = pref_.edit();
    setConfig(ed, method, var, rate, rvar, rf, rm, rfv, rmv);
    ed.apply();
  }
  
}
