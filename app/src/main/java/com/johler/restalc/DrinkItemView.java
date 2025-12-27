package com.johler.restalc;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.support.v7.widget.AppCompatEditText;
import android.text.InputType;
import android.util.AttributeSet;
import android.view.ContextMenu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class DrinkItemView
  extends AppCompatEditText
  implements View.OnCreateContextMenuListener, View.OnClickListener, View.OnFocusChangeListener
{

  private Activity main_ = null;

  private String name_   = null;
  private float  pct_    = 0f;
  private float  amount_ = 0f;
  
  private Resources res_     = null;
  private boolean   focused_ = true;

  public DrinkItemView(Context context) {
    super(context);
    init(context, null);
  }

  public DrinkItemView(Context context, AttributeSet attrs) {
    super(context, attrs);
    init(context, attrs);
  }

  public DrinkItemView(Context context, AttributeSet attrs, int defStyle) {
    super(context, attrs, defStyle);
    init(context, attrs);
  }

  public DrinkItemView(Context context, String name, float pct, float amt, boolean getsFocus) {
    super(context);
    name_    = name;
    pct_     = pct;
    amount_  = amt;
    focused_ = getsFocus;
    init(context, null);
  }
  
  protected void showValues() {
    if (isInEditMode()) { // Eclipse etc. (avoid resources???
      if (name_ == null ||  name_.equals("")) setText("(Create Drink - IDE)");
      else                                    setText(String.format("%1$s %2$.0f%%, %3$.1fl - IDE", name_, pct_, amount_));
    }
    else if (name_ == null ||  name_.equals("")) { // FIXME: String.isEmpty() requires API level 9 ??? 
      setText(R.string.new_drink);
    } else {
      setText(res_.getString(R.string.drink_format, name_, pct_, amount_));
    }
  }
  
  protected void init(Context context, AttributeSet attrs) {
    main_ = (Activity) context;
    res_  = context.getResources();

    if (attrs != null) {
      TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.DrinkItemView, 0, 0);
      name_   = a.getString(R.styleable.DrinkItemView_name);
      amount_ = a.getFloat(R.styleable.DrinkItemView_amount, 0f);
      pct_    = a.getFloat(R.styleable.DrinkItemView_percent, 0f);
      if (name_ == null) name_ = "";
    }

    showValues();

    setInputType(InputType.TYPE_NULL);
    setFocusable(true);
    setClickable(true);
    setCursorVisible(false);
    setOnClickListener(this);
    setOnCreateContextMenuListener(this);
    setOnFocusChangeListener(this);
  }
  
  @Override
  protected boolean getDefaultEditable() {
    return true;
  }

  private Dialog editDlg_ = null;
  private final DrinkItemView self_ = this;
  
  public void edit(Context ctx) {
    if (isInEditMode()) return;

    editDlg_ = new Dialog(ctx);
    editDlg_.setContentView(R.layout.drink_dialog);
    editDlg_.setTitle(R.string.title_drink_dialog);
    
    ((TextView) editDlg_.findViewById(R.id.edit_name))   .setText(name_);
    ((TextView) editDlg_.findViewById(R.id.edit_percent)).setText(String.format("%.1f", pct_));
    ((TextView) editDlg_.findViewById(R.id.edit_amount)) .setText(String.format("%.2f", amount_));

    ((Button) editDlg_.findViewById(R.id.button_ok)).setOnClickListener(new OnClickListener() {
      @Override public void onClick(View v) {
        name_ = ((TextView) editDlg_.findViewById(R.id.edit_name)).getText().toString();
        name_ = name_.replace('|', ' ').replace(';', ' ');
        String pct = ((TextView) editDlg_.findViewById(R.id.edit_percent)).getText().toString();
        String amt = ((TextView) editDlg_.findViewById(R.id.edit_amount)).getText().toString();
        pct_    = Promille.parseFloatLoc(pct);
        amount_ = Promille.parseFloatLoc(amt);
        
        Context ctx = editDlg_.getContext(); int d = Toast.LENGTH_SHORT;
        if (name_.equals("")) { Toast.makeText(ctx, R.string.error_name,    d).show(); }
        else if (pct_ <= 0)   { Toast.makeText(ctx, R.string.error_percent, d).show(); }
        else {
          editDlg_.dismiss();
          showValues();
        }
      }
    });
    ((Button) editDlg_.findViewById(R.id.button_cancel)).setOnClickListener(new OnClickListener() {
      @Override  public void onClick(View v) {
        if (name_ == null || name_.equals("")) { // new drink
          ViewGroup cnr = (ViewGroup) main_.findViewById(R.id.list_drinks);
          cnr.removeView(self_);
        }
        editDlg_.cancel();
      }
    });
    editDlg_.setOnDismissListener(new OnDismissListener() {
      @Override public void onDismiss(DialogInterface dialog) { editDlg_ = null; }
    });
    editDlg_.show();
  }
  
  @Override
  public void onClick(View v) {
    edit(v.getContext());
  }

  @Override
  public void onFocusChange(View v, boolean getFocus) {
    if (getFocus && !focused_)
      Toast.makeText(v.getContext(), R.string.help_tap, Toast.LENGTH_SHORT).show();
    focused_ = getFocus;
    setSelection(0);
  }

  class ContextMenuInfo implements ContextMenu.ContextMenuInfo {
    private DrinkItemView view_ = null;
    public ContextMenuInfo(DrinkItemView view) { view_ = view; }
    public DrinkItemView getView()             { return view_; }
  }

  @Override
  protected ContextMenu.ContextMenuInfo getContextMenuInfo() {
    return new ContextMenuInfo(this);
  }

  @Override
  public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
    MenuInflater inflater = main_.getMenuInflater();
    menu.clear();
    menu.setHeaderTitle(R.string.label_drink);
    inflater.inflate(R.menu.view_drink_item, menu);
    selectAll(); // mark
  }

  // getter
  public String getName()    { return name_; }
  public Float  getPercent() { return pct_; }
  public Float  getAmount()  { return amount_; }
  public Float  getAlcohol() { return amount_ * pct_ / 100f * Promille.RHO_ALC; }

  // setter
  public void setFocused(boolean f) { focused_ = f; }

}
