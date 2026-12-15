package com.triplesend.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setBackgroundColor(0xFF101216);
        TextView title = new TextView(this);
        title.setText("TripleSend Keyboard 2.0"); title.setTextSize(25); title.setTextColor(0xFFFFFFFF);
        root.addView(title);
        TextView info = new TextView(this);
        info.setText("کیبورد فارسی و انگلیسی با تم مشکی. برای استفاده، کیبورد را فعال و انتخاب کن. سپس دسترسی ارسال سه‌باره را هم از تنظیمات Accessibility فعال کن.\n\nدر چت، متن را بنویس و فقط یک بار دکمه «ارسال ×۳» را بزن. برنامه تلاش می‌کند دکمه‌ای با عنوان ارسال/Send را در صفحه پیدا کند، آن را سه بار با متن یکسان فعال کند و در صورت پیدا نکردن دکمه یا درج‌نشدن متن، متوقف می‌شود.\n\nسازگاری روبیکا، تلگرام و سروش پلاس تضمین‌شده نیست؛ نام و ساختار دکمه ارسال در نسخه‌های مختلف ممکن است متفاوت باشد. ابتدا فقط در گفت‌وگوی آزمایشی استفاده کن.");
        info.setTextSize(15); info.setTextColor(0xFFD8DCE3); info.setPadding(0,24,0,24);
        root.addView(info);
        Button enable = new Button(this); enable.setText("۱. فعال‌کردن کیبورد");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable);
        Button choose = new Button(this); choose.setText("۲. انتخاب کیبورد");
        choose.setOnClickListener(v -> ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker());
        root.addView(choose);
        Button accessibility = new Button(this); accessibility.setText("۳. فعال‌کردن دسترسی ارسال سه‌باره");
        accessibility.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(accessibility);
        setContentView(root);
    }
}
