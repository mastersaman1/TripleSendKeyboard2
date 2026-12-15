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
        info.setText("کیبورد فارسی و انگلیسی با ظاهر تیره و چیدمان استاندارد فارسی. برای شروع، کیبورد را فعال و انتخاب کن. سپس دسترسی Accessibility را فعال کن تا دکمه ارسال پیام‌رسان شناسایی شود.\n\nدر صفحه گفتگو متن را بنویس و فقط یک بار «ارسال ۳ پیام» را بزن. برنامه سه بار روی دکمه ارسال قابل‌شناسایی می‌زند و بین ارسال‌ها متن را دوباره در کادر قرار می‌دهد.\n\nنکته: ساختار دکمه ارسال در روبیکا، تلگرام و سروش‌پلاس ممکن است با نسخه‌های مختلف تغییر کند؛ بنابراین عملکرد روی همه نسخه‌ها تضمین‌شده نیست. ابتدا در یک گفتگوی آزمایشی تست کن.");
        info.setTextSize(15);
        info.setTextColor(0xFFD8DDE5);
        info.setPadding(0, 24, 0, 24);
        root.addView(info);

        addButton(root, "۱. فعال‌کردن کیبورد", () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        addButton(root, "۲. انتخاب کیبورد", () -> ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker());
        addButton(root, "۳. فعال‌کردن دسترسی ارسال سه‌باره", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        TextView note = new TextView(this);
        note.setText("حریم خصوصی: متن فقط از کادر ورودی فعال خوانده می‌شود و به سرور یا اینترنت ارسال نمی‌شود.");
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
