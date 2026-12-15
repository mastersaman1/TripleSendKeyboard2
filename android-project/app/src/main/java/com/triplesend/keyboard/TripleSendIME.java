package com.triplesend.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;

public class TripleSendIME extends InputMethodService {
    private static volatile TripleSendIME instance;
    private boolean persian = true;
    private LinearLayout keyboard;
    private boolean sending = false;

    public static boolean reinsertForAccessibility(String text) {
        TripleSendIME ime = instance;
        if (ime == null || ime.getCurrentInputConnection() == null) return false;
        return ime.getCurrentInputConnection().commitText(text, 1);
    }

    @Override public void onCreate() { super.onCreate(); instance = this; }
    @Override public void onDestroy() { if (instance == this) instance = null; super.onDestroy(); }

    @Override public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(5, 7, 5, 8);
        keyboard.setBackgroundColor(Color.rgb(20, 23, 29));
        buildKeyboard();
        return keyboard;
    }

    private void buildKeyboard() {
        keyboard.removeAllViews();
        String[][] rows = persian
            ? new String[][]{{"ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"},{"ش","س","ی","ب","ل","ا","ت","ن","م","ک","گ"},{"ظ","ط","ز","ر","ذ","د","پ","و","چ"}}
            : new String[][]{{"q","w","e","r","t","y","u","i","o","p"},{"a","s","d","f","g","h","j","k","l"},{"z","x","c","v","b","n","m"}};
        for (String[] row : rows) {
            LinearLayout line = new LinearLayout(this); line.setGravity(Gravity.CENTER); line.setOrientation(LinearLayout.HORIZONTAL);
            for (String key : row) line.addView(keyButton(key, 1f, false));
            keyboard.addView(line, new LinearLayout.LayoutParams(-1, dp(49)));
        }
        LinearLayout controls = new LinearLayout(this); controls.setGravity(Gravity.CENTER); controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.addView(keyButton(persian ? "EN" : "فا", 1.1f, true));
        controls.addView(keyButton("?123", 1f, false));
        controls.addView(keyButton("،", .7f, false));
        controls.addView(keyButton("فاصله", 2.8f, false));
        controls.addView(keyButton("⌫", 1f, false));
        controls.addView(keyButton("↵", .8f, false));
        keyboard.addView(controls, new LinearLayout.LayoutParams(-1, dp(51)));
        Button send = makeButton("ارسال ×۳", 0xFF16865B, Color.WHITE);
        send.setTextSize(16); send.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        send.setOnClickListener(v -> sendThreeTimes());
        keyboard.addView(send, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private Button keyButton(String label, float weight, boolean accent) {
        Button b = makeButton(label, accent ? 0xFF315C50 : 0xFF343A44, Color.WHITE);
        b.setTextSize(label.length() > 2 ? 13 : 18);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, weight);
        p.setMargins(dp(2), dp(3), dp(2), dp(3)); b.setLayoutParams(p);
        b.setOnClickListener(v -> onKey(label));
        return b;
    }

    private Button makeButton(String text, int bg, int fg) {
        Button b = new Button(this); b.setText(text); b.setTextColor(fg); b.setAllCaps(false);
        b.setPadding(2, 0, 2, 0); b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        GradientDrawable shape = new GradientDrawable(); shape.setColor(bg); shape.setCornerRadius(dp(7)); b.setBackground(shape);
        return b;
    }

    private void onKey(String key) {
        InputConnection ic = getCurrentInputConnection(); if (ic == null) return;
        switch (key) {
            case "EN": case "فا": persian = !persian; buildKeyboard(); break;
            case "فاصله": ic.commitText(" ", 1); break;
            case "⌫": ic.deleteSurroundingText(1, 0); break;
            case "↵": ic.commitText("\n", 1); break;
            case "?123": ic.commitText("123", 1); break;
            default: ic.commitText(key, 1);
        }
    }

    private void sendThreeTimes() {
        if (sending) return;
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence value = ic.getTextBeforeCursor(2000, 0);
        final String message = value == null ? "" : value.toString();
        if (message.trim().isEmpty()) return;
        sending = true;
        if (!TripleSendAccessibilityService.startThreeSend(message)) {
            sending = false;
            android.widget.Toast.makeText(this, "ابتدا دسترسی TripleSend را در تنظیمات فعال کن", android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> sending = false, 2500);
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}
