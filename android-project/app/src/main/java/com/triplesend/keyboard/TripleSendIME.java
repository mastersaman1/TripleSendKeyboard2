package com.triplesend.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class TripleSendIME extends InputMethodService {
    private static volatile TripleSendIME instance;
    private boolean persian = true;
    private boolean numeric = false;
    private boolean shifted = false;
    private boolean sending = false;
    private LinearLayout keyboard;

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

    public static void finishSendSequence() {
        TripleSendIME ime = instance;
        if (ime != null) ime.sending = false;
    }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    @Override public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(5), dp(6), dp(5), dp(7));
        keyboard.setBackgroundColor(Color.rgb(25, 28, 34));
        buildKeyboard();
        return keyboard;
    }

    private void buildKeyboard() {
        keyboard.removeAllViews();
        addToolbar();
        if (numeric) {
            addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"}, dp(48));
            addRow(new String[]{"@","#","$","%","&","-","+","(",")","/"}, dp(48));
            addRow(new String[]{"=","*","\"","'",":",";","!","?","⌫"}, dp(48));
            addBottomRow();
        } else {
            String[][] rows = persian
                ? new String[][]{
                    {"ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"},
                    {"ش","س","ی","ب","ل","ا","ت","ن","م","ک","گ"},
                    {"ظ","ط","ز","ر","ذ","د","پ","و","چ"}
                  }
                : new String[][]{
                    {"q","w","e","r","t","y","u","i","o","p"},
                    {"a","s","d","f","g","h","j","k","l"},
                    {"z","x","c","v","b","n","m"}
                  };
            addRow(rows[0], dp(48));
            addRow(rows[1], dp(48));
            addLetterRow(rows[2]);
            addBottomRow();
        }
        TextView send = key("ارسال ۳ پیام", 16, 0xFF167D59, Color.WHITE, true);
        send.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        send.setOnClickListener(v -> sendThreeTimes());
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(-1, dp(45));
        sendParams.setMargins(dp(2), dp(4), dp(2), 0);
        keyboard.addView(send, sendParams);
    }

    private void addToolbar() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] items = {"☷", "GIF", "⚙", "▣", "⋯"};
        for (String item : items) {
            TextView v = key(item, 14, 0xFF292E37, 0xFFD8DDE5, false);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(32), 1f);
            p.setMargins(dp(2), 0, dp(2), dp(4));
            row.addView(v, p);
            v.setOnClickListener(view -> {
                if ("⚙".equals(item)) {
                    Toast.makeText(this, "برای تنظیمات، برنامه TripleSend را باز کن.", Toast.LENGTH_SHORT).show();
                }
            });
        }
        keyboard.addView(row);
    }

    private void addRow(String[] labels, int height) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (String label : labels) {
            TextView v = key(label, label.length() > 1 ? 14 : 18, 0xFF3A404B, Color.WHITE, false);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1f);
            p.setMargins(dp(2), dp(3), dp(2), dp(3));
            row.addView(v, p);
            v.setOnClickListener(view -> onKey(label));
        }
        keyboard.addView(row, new LinearLayout.LayoutParams(-1, height));
    }

    private void addLetterRow(String[] labels) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView shift = key("⇧", 18, 0xFF4A515E, Color.WHITE, false);
        LinearLayout.LayoutParams side = new LinearLayout.LayoutParams(0, dp(48), 1.25f);
        side.setMargins(dp(2), dp(3), dp(2), dp(3));
        row.addView(shift, side);
        shift.setOnClickListener(v -> { shifted = !shifted; buildKeyboard(); });
        for (String label : labels) {
            TextView v = key(display(label), 18, 0xFF3A404B, Color.WHITE, false);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1f);
            p.setMargins(dp(2), dp(3), dp(2), dp(3));
            row.addView(v, p);
            v.setOnClickListener(view -> onKey(label));
        }
        TextView delete = key("⌫", 18, 0xFF4A515E, Color.WHITE, false);
        LinearLayout.LayoutParams end = new LinearLayout.LayoutParams(0, dp(48), 1.25f);
        end.setMargins(dp(2), dp(3), dp(2), dp(3));
        row.addView(delete, end);
        delete.setOnClickListener(v -> onKey("⌫"));
        keyboard.addView(row);
    }

    private void addBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        addBottomKey(row, numeric ? "ABC" : "?۱۲۳", 1.2f, 0xFF4A515E);
        addBottomKey(row, "،", .8f, 0xFF3A404B);
        addBottomKey(row, persian ? "EN" : "فا", 1.05f, 0xFF315C50);
        addBottomKey(row, "فاصله", 3.2f, 0xFF3A404B);
        addBottomKey(row, ".", .8f, 0xFF3A404B);
        addBottomKey(row, "↵", 1.05f, 0xFF4A515E);
        keyboard.addView(row, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private void addBottomKey(LinearLayout row, String label, float weight, int color) {
        TextView v = key(label, label.length() > 2 ? 13 : 17, color, Color.WHITE, false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(43), weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(v, p);
        v.setOnClickListener(view -> onKey(label));
    }

    private TextView key(String text, int size, int background, int foreground, boolean prominent) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(foreground);
        v.setTextSize(size);
        v.setGravity(Gravity.CENTER);
        v.setIncludeFontPadding(false);
        v.setTypeface(Typeface.DEFAULT, prominent ? Typeface.BOLD : Typeface.NORMAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(background);
        shape.setCornerRadius(dp(prominent ? 11 : 7));
        v.setBackground(shape);
        if (Build.VERSION.SDK_INT >= 21) v.setElevation(dp(prominent ? 2 : 1));
        return v;
    }

    private String display(String value) {
        if (persian || !shifted) return value;
        return value.toUpperCase();
    }

    private void onKey(String key) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        switch (key) {
            case "EN": case "فا":
                persian = !persian; numeric = false; shifted = false; buildKeyboard(); return;
            case "?۱۲۳": case "ABC":
                numeric = !numeric; buildKeyboard(); return;
            case "فاصله": ic.commitText(" ", 1); return;
            case "،": ic.commitText(persian ? "،" : ",", 1); return;
            case ".": ic.commitText(".", 1); return;
            case "⌫": ic.deleteSurroundingText(1, 0); return;
            case "↵": ic.commitText("\n", 1); return;
            case "⇧": shifted = !shifted; buildKeyboard(); return;
            default:
                String out = key;
                if (!persian && shifted && key.length() == 1) out = key.toUpperCase();
                ic.commitText(out, 1);
                if (shifted && !persian) { shifted = false; buildKeyboard(); }
        }
    }

    private void sendThreeTimes() {
        if (sending) return;
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        String message = "";
        try {
            ExtractedText extracted = ic.getExtractedText(new ExtractedTextRequest(), 0);
            if (extracted != null && extracted.text != null) message = extracted.text.toString();
        } catch (Exception ignored) { }
        if (message.isEmpty()) {
            CharSequence before = ic.getTextBeforeCursor(2000, 0);
            message = before == null ? "" : before.toString();
        }
        if (message.trim().isEmpty()) {
            Toast.makeText(this, "اول متن پیام را بنویس.", Toast.LENGTH_SHORT).show();
            return;
        }
        sending = true;
        if (!TripleSendAccessibilityService.startThreeSend(message)) {
            sending = false;
            Toast.makeText(this, "دسترسی TripleSend را در تنظیمات Accessibility فعال کن.", Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
