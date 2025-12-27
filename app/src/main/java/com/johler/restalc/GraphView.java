package com.johler.restalc;

import static com.johler.restalc.Util.isDarkMode;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import com.johler.restalc.Promille.Val;

import java.util.Locale;

@SuppressWarnings("SameParameterValue")
public class GraphView extends View { private float NORMAL    = 24f;
  private float SMALL     = 16f;
  private float PIXEL     =  1f;

  private /* final */  Typeface BOLD;

  private       Promille  calc_   = null;
  private final Paint     paint_  = new Paint();
  private final Path      path_   = new Path();
  private       Resources res_    = null;
  private       Locale    loc_    = null;

  private ColorMap colorMap = null;

  private int w, h;
  
  public GraphView(Context ctx) {
    super(ctx);
    init(ctx);
  }
  
  public GraphView(Context ctx, AttributeSet attrs) {
    super(ctx, attrs);
    init(ctx);
  }
  
  public GraphView(Context ctx, AttributeSet attrs, int defStyle) {
    super(ctx, attrs, defStyle);
    init(ctx);
  }
 
  private void init(Context ctx) {
    res_ = ctx.getResources();
    loc_ = res_.getConfiguration().getLocales().get(0); // primary locale

    NORMAL = res_.getDimensionPixelSize(R.dimen.fontNormal);
    SMALL  = res_.getDimensionPixelSize(R.dimen.fontSmall);
    PIXEL  = res_.getDimensionPixelSize(R.dimen.onePixel);

    colorMap = new ColorMap(isDarkMode(ctx));
  }

  public void setCalculator(Promille calc) {
    calc_ = calc;
  }

  private class Printer {
    protected final Canvas  cv;
    public    final float lh, cw;
    private         float y;
    
    Printer(Canvas canvas, float start, float lineHeight, float widthChar) {
      cv = canvas; lh = lineHeight; y = start+lh; cw = widthChar;
    }
    
    public void print(String txt, float x, float y, Integer color, float size, Typeface typef) {
      float yy  = (y == 0f ? this.y : y);
      float sz  = 0f;
      int   col = -1;

      Typeface tf = null;
      if (size  != 0f)   { sz  = paint_.getTextSize(); paint_.setTextSize(size); }
      if (typef != null) { tf  = paint_.getTypeface(); paint_.setTypeface(tf); }
      if (color != null) { col = paint_.getColor();    paint_.setColor(color); }
      
      cv.drawText(txt, x, yy, paint_);

      // restore
      if (sz    != 0f)   { paint_.setTextSize(sz); }
      if (tf    != null) { paint_.setTypeface(tf); }
      if (color != null) { paint_.setColor(col); }

      if (y == 0f) this.y += lh;
    }
    
    public void print(String txt) { print(txt, 2f*PIXEL, 0f, null, 0f, null); }

    public void adv(float px) { y += px; }
    public void lf()          { adv(lh); }
  }

  private void prval(Printer prt, String label, Object av, Object mn, Object mx, String unit, String fmt, int... colors ) {
    final float DCOL = 60*PIXEL;
    
    if (fmt == null) fmt = "%.2f";
    float line = prt.y;

    int[] c = { 0, 0, 0, 0, 0 };
    for (int i = 0; i < c.length; i++) if (i < colors.length)  c[i] = colors[i]; else c[i] = colorMap.TEXT;

    
    prt.print(label,                  0f,               line,  c[0], NORMAL, BOLD);
    prt.print(String.format(fmt, mn), DCOL,             line,  c[2], SMALL,  null);
    prt.print(String.format(fmt, av), DCOL+2.5f*prt.cw, line,  c[1], NORMAL, BOLD);
    prt.print(String.format(fmt, mx), DCOL+7f  *prt.cw, line,  c[3], SMALL,  BOLD);
    prt.print(unit,                   DCOL+9.5f*prt.cw, line,    c[4], SMALL,  null);
  }

  private void prval(Printer prt, String label, Val val, float delay, String unit, int... colors ) {
    prval(prt, label, hm(val.avg, delay), hm(val.min, delay), hm(val.max, delay), unit, "%s", colors);
  }

  private String rstr(int id)                { return res_.getString(id); }
  private String rstr(int id, Object... obj) { return res_.getString(id, obj); }
  
  public static String hm(float tm, float delay, String fmt) {
    if (tm > 0f) tm += delay; else return "––:––"; // \\u2013 "En-Dash"!
    return String.format(fmt, (int)tm, (int)((tm-(int)tm) * 60)).replace(' ', '\u2000');
  }
  public static String hm(float tm, float delay)  { return hm(tm, delay, "%2d:%02d"); }
  
  private String pm(float conc, String fmt) { return String.format(fmt + "‰", conc); }
  private String pm(float conc)             { return pm(conc, "%.1f"); }

  @SuppressLint("DrawAllocation")
  @Override
  protected void onDraw(Canvas cv) {
    if (calc_ == null) return;
    
    paint_.setAntiAlias(true);
    float        delay = calc_.getDelayed(), stop = calc_.getTime();
    float        legal = calc_.getLegal(),   meal = calc_.getMealDelay();
    Promille.Val max   = calc_.rest(delay);
    
    Typeface font = paint_.getTypeface();
    BOLD = Typeface.create(font, Typeface.BOLD);

    // Get some measurements
    Rect  bd = new Rect();
    paint_.setTextSize(NORMAL); paint_.getTextBounds("Mg", 0, 2, bd);
    float hl    = bd.height() * 1.1f;
    paint_.getTextBounds("M", 0, 1, bd);
    float wc    = bd.width();
    paint_.setTextSize(SMALL); paint_.getTextBounds("M", 0, 1, bd);
    float hls   = bd.height() * 1.1f;
    float wcs   = bd.width();
    paint_.setTextSize(NORMAL);

    // Get values for several points
    float av    = max.avg, mx = max.max, mn = max.min;
    Val   sober = calc_.timeFor(max, 0.0f);
    Val   legtm = calc_.timeFor(max, legal);  // legal limit
    Val   p8tm  = calc_.timeFor(max, 0.8f);   // gone are the times...
    Val   p5tm  = calc_.timeFor(max, 0.5f);   // :-(

    Printer prt = new Printer(cv, 0f, hl, wc);

    paint_.setColor(colorMap.TEXT);

    // Show basic info on top
    prt.print(rstr(R.string.txt_maximum, hm(delay, 0f, "%d:%02d")));
    String hr  = rstr(R.string.txt_units_hr);
    prt.adv(3);
    String hra = hr + " " + rstr(R.string.txt_after_drinks);
    prval(prt, "", rstr(R.string.txt_avg), rstr(R.string.txt_min), rstr(R.string.txt_max), "", "%s",
          colorMap.DIM, colorMap.DIM, colorMap.DIM, colorMap.DIM); prt.lf();
    prval(prt, "", av, mn, mx, "‰", "\u2000%4.2f", colorMap.TEXT, av >= legal ? colorMap.LIGHT_RED : colorMap.LIGHT_GREEN); prt.lf();
    prt.adv(hl/4f);
    if (mx > legal)               { prval(prt, pm(legal), legtm, meal,  hr, colorMap.LIGHT_RED, colorMap.LIGHT_RED); prt.lf(); }
    if (mx > .8f && legal != .8f) { prval(prt, pm(0.8f),  p8tm,  meal,  hr, colorMap.DARK_RED, colorMap.DARK_RED); prt.lf(); }
    if (mx > .5f && legal != .5f) { prval(prt, pm(.5f),   p5tm,  meal,  hr, colorMap.DARK_YELLOW, colorMap.DARK_YELLOW); prt.lf(); }
    prval(prt, rstr(R.string.txt_sober),       sober, meal, hra, colorMap.LIGHT_GREEN, colorMap.LIGHT_GREEN);
    prt.adv(hl/3f);

    // we need those values absolute from the beginning of drinking:
    Val absbr = sober.add(delay);
    float sav = absbr.avg, smn = absbr.min, smx = absbr.max;

    float dh    = h - prt.y;
    float ys    = dh / Math.max(mx, 0.2f); // y-points for 1.0
    float xs    = w  / smx;                // x-pints  for 1.0
    float top   = h-mx*ys;

    paint_.setColor(colorMap.DIM);
    for (int i = 0; i < (int)(mx / 0.1f) + 1; i++)       // y-Grid
      cv.drawLine(0, h-i*ys*0.1f, w, h-i*ys*0.1f, paint_);
    for (int i = 0; i < (int)smx + 1; i++)             // x-Grid
      cv.drawLine(i*xs, h-dh, i*xs, h, paint_);
    
    paint_.setColor(colorMap.TEXT);
    
    // THE BAC GRAPH
    Path p = path_;  p.reset(); // min-max-outline
    p.moveTo(0,      h); p.lineTo(delay*xs, h-mn*ys); p.lineTo(smn*xs, h);
    p.lineTo(smx*xs, h); p.lineTo(delay*xs, h-mx*ys); p.close();
    paint_.setColor(colorMap.TRANSPARENT_PALE_BLUE); paint_.setStyle(Style.FILL);
    cv.drawPath(p, paint_);
    paint_.setColor(colorMap.DARK_BLUE); paint_.setStyle(Style.STROKE);  paint_.setStrokeWidth(2);
    cv.drawPath(p, paint_);
    float[] avgLines = { 0f, h, delay*xs, h-max.avg*ys, delay*xs, h-max.avg*ys, (sav)*xs, h};
    cv.drawLines(avgLines, paint_);
    paint_.setStrokeWidth(1);
    
    // Other lines and markers (draw over graph)

    paint_.setTextSize(SMALL); paint_.setStyle(Style.FILL);
    
    if (max.max >= legal) { // legal limit
      paint_.setColor(colorMap.LIGHT_RED);
      cv.drawLine(0,  h - legal*ys, w, h - legal*ys, paint_);
      cv.drawText(pm(legal), 4, h - legal*ys+hls+1f, paint_);
    }
    if (max.max >= 0.8f && legal != .8f) { // 0.8 ‰
      paint_.setColor(colorMap.DARK_RED);
      cv.drawLine(0,  h - 0.8f*ys, w, h - 0.8f*ys, paint_);
      cv.drawText(pm(0.8f), 4, h - 0.8f*ys+hls+1f, paint_); // use String.format for locale conversion
    }
    if (max.max >= 0.5f && legal != .5f) { // 0.5 ‰
      paint_.setColor(colorMap.DARK_YELLOW);
      cv.drawLine(0,  h - 0.5f*ys, w, h - 0.5f*ys, paint_);
      cv.drawText(pm(0.5f), 4, h - 0.5f*ys+hls+1f, paint_);
    }

    paint_.setColor(colorMap.TEXT);

    cv.drawLine(0, top, w, top, paint_);  // top hor. line and label
    cv.drawText(String.format(loc_, "%.2f‰", mx), 4, top+hls, paint_);

    for (int i = 0; i < (int)(mx / 0.1f) + 1; i++) { // y-ticks and labels
      cv.drawLine(0f, h-i*ys*.1f, 3f, h-i*ys*.1f, paint_);
      if (i > 0 && (int)(i *.1f) == i*.1f) {
        cv.drawLine(0f, h-i*ys*.1f, w, h-i*ys*.1f, paint_);
        cv.drawText(String.format(loc_, "%.1f", i*.1f), 4, h-i*ys*.1f+hls+1f, paint_);
      }
    }
    for (int i = 1; i < (int)smx + 2; i++) { // x-ticks and labels
      cv.drawLine(i*xs, top, i*xs , top+3f, paint_);
      if (i % 2 == 0)
        cv.drawText(String.format(loc_, "%dh", i), i*xs-wcs, top+hls+4f, paint_);
    }
    
    for (int i = 0; i < (int)(smx-stop) + 2; i++) { // x-ticks after drinking 
      cv.drawLine((i+stop)*xs, h, (i+stop)*xs , h-3f, paint_);
      if (i % 2 == 0 && i > 0)
        cv.drawText(String.format(loc_,"%dh", i), (i+stop)*xs-wcs, h-hls-1f, paint_);
    }
    paint_.setTextSize(NORMAL);
    
    cv.drawLine(delay*xs, h, delay*xs, top, paint_); // maximum time
    cv.drawLine(stop*xs,  h, stop*xs,  top, paint_); // drink stop
  }

  @Override
  protected void onSizeChanged(int w, int h, int oldw, int oldh) {
    super.onSizeChanged(w, h, oldw, oldh);
  
    this.w = w; this.h = h;
  }
}
