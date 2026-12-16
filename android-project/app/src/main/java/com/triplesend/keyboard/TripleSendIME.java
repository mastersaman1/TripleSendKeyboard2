package com.triplesend.keyboard;

import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class TripleSendIME extends InputMethodService {
    private static volatile TripleSendIME instance;
    private static final String PREFS = "triplesend_settings";
    private static final String KEY_TEXT = "saved_message";
    private static final String KEY_INTERVAL = "interval_ms";
    private LinearLayout panel;
    private TextView messagePreview, statusView, speedView;
    private boolean sending = false;
    private long intervalMs = 500L;
    private String savedMessage = "";

    public static boolean reinsertForAccessibility(String text) {
        TripleSendIME ime = instance;
        if (ime == null) return false;
        InputConnection ic = ime.getCurrentInputConnection();
        if (ic == null) return false;
        ic.beginBatchEdit();
        boolean ok = ic.commitText(text, 1);
        ic.endBatchEdit();
        return ok;
    }

    public static void requestKeyboardVisible() {
        TripleSendIME ime = instance;
        if (ime != null) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (instance == ime) ime.requestShowSelf(0);
            }, 250L);
        }
    }

    public static void finishSendSequence() {
        TripleSendIME ime = instance;
        if (ime != null) {
            ime.sending = false;
            new Handler(Looper.getMainLooper()).post(ime::refreshPanel);
        }
    }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        savedMessage = p.getString(KEY_TEXT, "");
        intervalMs = Math.max(500L, p.getLong(KEY_INTERVAL, 500L));
    }

    @Override public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    @Override public View onCreateInputView() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(10), dp(12), dp(10));
        panel.setBackgroundColor(Color.rgb(20, 23, 29));
        buildPanel();
        return panel;
    }

    private void buildPanel() {
        panel.removeAllViews();
        TextView heading = new TextView(this);
        heading.setText("TripleSend  •  حداکثر ۱۰ پیام");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(17);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        panel.addView(heading, new LinearLayout.LayoutParams(-1, dp(36)));

        messagePreview = new TextView(this);
        messagePreview.setTextColor(0xFFD8DDE5);
        messagePreview.setTextSize(13);
        messagePreview.setMaxLines(3);
        messagePreview.setText(savedMessage.isEmpty() ? "هنوز متنی تنظیم نشده است." : "متن ذخیره‌شده: " + savedMessage);
        messagePreview.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.addView(messagePreview, new LinearLayout.LayoutParams(-1, dp(72)));

        speedView = new TextView(this);
        speedView.setTextColor(0xFFB8C2D1);
        speedView.setGravity(Gravity.CENTER);
        panel.addView(speedView, new LinearLayout.LayoutParams(-1, dp(28)));

        statusView = new TextView(this);
        statusView.setTextColor(0xFF9BA4B2);
        statusView.setGravity(Gravity.CENTER);
        panel.addView(statusView, new LinearLayout.LayoutParams(-1, dp(26)));

        addButton("▶  شروع ارسال", 0xFF167D59, this::startSending);
        addButton("■  توقف ارسال", 0xFF9B343B, this::stopSending);
        addButton("✎  تنظیم متن", 0xFF34445C, this::editMessage);
        addButton("＋  افزایش سرعت", 0xFF3A4658, () -> changeSpeed(-250));
        addButton("－  کاهش سرعت", 0xFF3A4658, () -> changeSpeed(250));
        refreshPanel();
    }

    private void addButton(String label, int color, Runnable action) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(43));
        lp.setMargins(0, dp(4), 0, dp(4));
        panel.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void editMessage() {
        EditText input = new EditText(this);
        input.setText(savedMessage);
        input.setMinLines(4);
        input.setMaxLines(10);
        input.setGravity(Gravity.TOP | Gravity.START);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("متن پیام")
                .setMessage("متن تا زمانی که خودت تغییرش بدهی ذخیره می‌ماند. برای وارد کردن متن کپی‌شده، دکمهٔ «چسباندن» را بزن.")
                .setView(input)
                .setNegativeButton("انصراف", null)
                .setNeutralButton("چسباندن", null)
                .setPositiveButton("ذخیره", (d, w) -> {
                    savedMessage = input.getText().toString();
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_TEXT, savedMessage).apply();
                    refreshPanel();
                }).create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            try {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null && clipboard.hasPrimaryClip()) {
                    ClipData clip = clipboard.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0) {
                        CharSequence pasted = clip.getItemAt(0).coerceToText(this);
                        if (pasted != null) {
                            input.setText(pasted);
                            input.setSelection(input.length());
                        }
                    } else {
                        Toast.makeText(this, "متنی در کلیپ‌بورد نیست.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "متنی در کلیپ‌بورد نیست.", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "خواندن کلیپ‌بورد انجام نشد.", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.getWindow();
        dialog.show();
    }

    private void changeSpeed(long delta) {
        intervalMs = Math.max(500L, Math.min(60000L, intervalMs + delta));
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putLong(KEY_INTERVAL, intervalMs).apply();
        refreshPanel();
    }

    private void startSending() {
        if (sending) return;
        if (savedMessage.trim().isEmpty()) {
            Toast.makeText(this, "ابتدا متن پیام را تنظیم کن.", Toast.LENGTH_SHORT).show();
            editMessage();
            return;
        }
        sending = true;
        refreshPanel();
        if (!TripleSendAccessibilityService.startLimitedSend(savedMessage, intervalMs, 10)) {
            sending = false;
            refreshPanel();
            Toast.makeText(this, "دسترسی TripleSend را فعال کن یا ارسال فعلی را متوقف کن.", Toast.LENGTH_LONG).show();
        }
    }

    private void stopSending() {
        TripleSendAccessibilityService.stopFromKeyboard();
        sending = false;
        refreshPanel();
    }

    private void refreshPanel() {
        if (panel == null) return;
        if (messagePreview != null) messagePreview.setText(savedMessage.isEmpty() ? "هنوز متنی تنظیم نشده است." : "متن ذخیره‌شده: " + savedMessage);
        if (speedView != null) speedView.setText("فاصلهٔ ارسال: " + (intervalMs / 1000.0) + " ثانیه  •  حداقل ۰٫۵");
        if (statusView != null) statusView.setText(sending ? "در حال ارسال؛ حداکثر ۱۰ پیام" : "آمادهٔ ارسال  •  سقف هر نوبت: ۱۰ پیام");
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
