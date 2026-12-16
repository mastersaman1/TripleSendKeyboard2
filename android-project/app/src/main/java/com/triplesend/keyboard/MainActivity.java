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
        root.setBackgroundColor(0xFF101318);

        TextView title = new TextView(this);
        title.setText("TripleSend Keyboard");
        title.setTextSize(26);
        title.setTextColor(0xFFFFFFFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("نسخهٔ پنل پنج‌دکمه‌ای TripleSend. متن دلخواه را از دکمه «تنظیم متن» ذخیره کن؛ متن تا زمانی که خودت تغییرش ندهی باقی می‌ماند. دکمه شروع حداکثر ۱۰ پیام می‌فرستد و دکمه توقف، ارسال جاری را متوقف می‌کند. فاصلهٔ ارسال از ۰٫۵ ثانیه به بالا قابل تنظیم است. برای عملکرد، کیبورد و دسترسی Accessibility را فعال کن. سازگاری دکمه ارسال به ساختار هر پیام‌رسان بستگی دارد؛ ابتدا در گفتگوی آزمایشی بررسی کن.");
        info.setTextSize(15);
        info.setTextColor(0xFFD8DDE5);
        info.setPadding(0, 24, 0, 24);
        root.addView(info);

        addButton(root, "۱. فعال‌کردن کیبورد", () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        addButton(root, "۲. انتخاب کیبورد", () -> ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker());
        addButton(root, "۳. فعال‌کردن دسترسی Accessibility", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        TextView note = new TextView(this);
        note.setText("حریم خصوصی: متن ذخیره‌شده فقط در حافظهٔ محلی برنامه نگهداری می‌شود و به سرور ارسال نمی‌شود.");
        note.setTextColor(0xFF9BA4B2);
        note.setTextSize(12);
        note.setPadding(0, 22, 0, 0);
        root.addView(note);
        setContentView(root);
    }

    private void addButton(LinearLayout root, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setOnClickListener(v -> action.run());
        root.addView(button);
    }
}
