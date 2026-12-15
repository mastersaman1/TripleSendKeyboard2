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

public class TripleSendAccessibilityService extends AccessibilityService {
    private static volatile TripleSendAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean busy = false;
    private String activeMessage = "";

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override public void onInterrupt() {
        stopSequence(null);
    }

    @Override public void onDestroy() {
        if (instance == this) instance = null;
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    public static boolean startThreeSend(String message) {
        TripleSendAccessibilityService service = instance;
        if (service == null || service.busy || message == null || message.trim().isEmpty()) return false;
        service.busy = true;
        service.activeMessage = message;
        service.sendOne(1, 0);
        return true;
    }

    private void sendOne(final int number, final int retry) {
        if (!busy) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        AccessibilityNodeInfo send = root == null ? null : findSendNode(root);
        if (root != null) root.recycle();

        boolean clicked = send != null && send.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        if (send != null) send.recycle();

        if (!clicked) {
            if (retry < 2) {
                handler.postDelayed(() -> sendOne(number, retry + 1), 180);
            } else {
                stopSequence("دکمه ارسال در مرحله " + number + " پیدا نشد؛ عملیات متوقف شد.");
            }
            return;
        }

        if (number >= 3) {
            stopSequence("درخواست ارسال سه‌باره انجام شد.");
            return;
        }

        handler.postDelayed(() -> {
            if (!busy) return;
            if (!TripleSendIME.reinsertForAccessibility(activeMessage)) {
                stopSequence("متن برای پیام بعدی در کادر قرار نگرفت؛ عملیات متوقف شد.");
                return;
            }
            handler.postDelayed(() -> sendOne(number + 1, 0), 240);
        }, 280);
    }

    private AccessibilityNodeInfo findSendNode(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> nodes = new ArrayList<>();
        collect(root, nodes, 0);
        AccessibilityNodeInfo result = null;

        for (AccessibilityNodeInfo node : nodes) {
            String label = ((node.getText() == null ? "" : node.getText().toString()) + " " +
                    (node.getContentDescription() == null ? "" : node.getContentDescription().toString()))
                    .toLowerCase(Locale.ROOT).trim();
            if (isSendLabel(label)) {
                result = clickableAncestor(node);
                if (result != null) break;
            }
        }

        for (AccessibilityNodeInfo node : nodes) node.recycle();
        return result;
    }

    private AccessibilityNodeInfo clickableAncestor(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo current = AccessibilityNodeInfo.obtain(node);
        for (int depth = 0; depth < 4 && current != null; depth++) {
            if (current.isEnabled() && current.isClickable()) return current;
            AccessibilityNodeInfo parent = current.getParent();
            current.recycle();
            current = parent;
        }
        if (current != null) current.recycle();
        return null;
    }

    private void collect(AccessibilityNodeInfo node, List<AccessibilityNodeInfo> out, int depth) {
        if (node == null || depth > 20 || out.size() > 450) return;
        out.add(AccessibilityNodeInfo.obtain(node));
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                collect(child, out, depth + 1);
                child.recycle();
            }
        }
    }

    private boolean isSendLabel(String label) {
        if (label.isEmpty()) return false;
        return label.equals("send") || label.equals("ارسال") || label.equals("ارسال پیام") ||
               label.equals("فرستادن") || label.equals("send message") || label.equals("ارسال پیامک") ||
               label.equals("send message button") || label.equals("ارسال پیام به مخاطب");
    }

    private void stopSequence(String message) {
        busy = false;
        activeMessage = "";
        TripleSendIME.finishSendSequence();
        if (message != null) Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
