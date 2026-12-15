package com.triplesend.keyboard;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** User-triggered helper: searches the foreground app for a clearly-labelled send control. */
public class TripleSendAccessibilityService extends AccessibilityService {
    private static volatile TripleSendAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean busy = false;

    @Override protected void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { busy = false; }
    @Override public void onDestroy() { if (instance == this) instance = null; handler.removeCallbacksAndMessages(null); super.onDestroy(); }

    public static boolean startThreeSend(String message) {
        TripleSendAccessibilityService service = instance;
        if (service == null || service.busy || message == null || message.trim().isEmpty()) return false;
        service.busy = true;
        service.sendOne(message, 1);
        return true;
    }

    private void sendOne(final String message, final int number) {
        if (number > 3) { busy = false; return; }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        AccessibilityNodeInfo send = root == null ? null : findSendNode(root);
        boolean clicked = send != null && send.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        if (send != null) send.recycle();
        if (root != null) root.recycle();
        if (!clicked) {
            busy = false;
            Toast.makeText(this, "دکمه ارسال در این برنامه شناسایی نشد؛ ارسال متوقف شد.", Toast.LENGTH_LONG).show();
            return;
        }
        if (number == 3) {
            busy = false;
            return;
        }
        handler.postDelayed(() -> {
            if (!TripleSendIME.reinsertForAccessibility(message)) {
                busy = false;
                Toast.makeText(this, "متن دوباره در کادر قرار نگرفت؛ ادامه ارسال متوقف شد.", Toast.LENGTH_LONG).show();
                return;
            }
            handler.postDelayed(() -> sendOne(message, number + 1), 180);
        }, 220);
    }

    private AccessibilityNodeInfo findSendNode(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> candidates = new ArrayList<>();
        collect(root, candidates, 0);
        for (AccessibilityNodeInfo node : candidates) {
            String label = ((node.getText() == null ? "" : node.getText().toString()) + " " +
                    (node.getContentDescription() == null ? "" : node.getContentDescription().toString())).toLowerCase(Locale.ROOT).trim();
            if (isSendLabel(label) && node.isEnabled() && node.isClickable()) return node;
        }
        for (AccessibilityNodeInfo node : candidates) node.recycle();
        return null;
    }

    private void collect(AccessibilityNodeInfo node, List<AccessibilityNodeInfo> out, int depth) {
        if (node == null || depth > 18 || out.size() > 300) return;
        out.add(AccessibilityNodeInfo.obtain(node));
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) { collect(child, out, depth + 1); child.recycle(); }
        }
    }

    private boolean isSendLabel(String label) {
        if (label.isEmpty()) return false;
        return label.equals("send") || label.equals("ارسال") || label.equals("ارسال پیام") ||
               label.equals("فرستادن") || label.equals("send message") || label.equals("ارسال پیامک");
    }
}
