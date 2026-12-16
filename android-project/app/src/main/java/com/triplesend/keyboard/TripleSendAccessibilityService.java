package com.triplesend.keyboard;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TripleSendAccessibilityService extends AccessibilityService {
    private static volatile TripleSendAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean busy = false;
    private String activeMessage = "";
    private long intervalMs = 500L;
    private int maxMessages = 10;
    private int sentCount = 0;

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        AccessibilityServiceInfo info = getServiceInfo();
        if (info != null) {
            info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
                    | AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS;
            setServiceInfo(info);
        }
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { stopSequence(null); }
    @Override public void onDestroy() {
        if (instance == this) instance = null;
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    public static boolean startLimitedSend(String message, long delayMs, int limit) {
        TripleSendAccessibilityService s = instance;
        if (s == null || s.busy || message == null || message.trim().isEmpty()) return false;
        s.busy = true;
        s.activeMessage = message;
        s.intervalMs = Math.max(500L, delayMs);
        s.maxMessages = Math.max(1, Math.min(10, limit));
        s.sentCount = 0;
        if (!TripleSendIME.reinsertForAccessibility(message)) {
            s.stopSequence("متن در کادر پیام قرار نگرفت.");
            return false;
        }
        s.handler.postDelayed(() -> s.sendOne(0), 180L);
        return true;
    }

    public static void stopFromKeyboard() {
        TripleSendAccessibilityService s = instance;
        if (s != null) s.stopSequence("ارسال متوقف شد.");
    }

    private void sendOne(final int retry) {
        if (!busy) return;
        AccessibilityNodeInfo send = findSendNode();
        boolean clicked = send != null && send.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        if (send != null) send.recycle();
        if (!clicked) {
            if (retry < 3) handler.postDelayed(() -> sendOne(retry + 1), 300);
            else stopSequence("دکمه ارسال پیدا نشد؛ ارسال متوقف شد.");
            return;
        }
        sentCount++;
        // Restore the IME if the messenger hides it after the send action.
        TripleSendIME.requestKeyboardVisible();
        if (sentCount >= maxMessages) {
            stopSequence("ارسال تمام شد: " + sentCount + " پیام.");
            return;
        }
        handler.postDelayed(() -> {
            if (!busy) return;
            if (!TripleSendIME.reinsertForAccessibility(activeMessage)) {
                stopSequence("متن برای پیام بعدی در کادر قرار نگرفت.");
                return;
            }
            handler.postDelayed(() -> sendOne(0), intervalMs);
        }, intervalMs);
    }

    private AccessibilityNodeInfo findSendNode() {
        List<AccessibilityNodeInfo> roots = new ArrayList<>();
        AccessibilityNodeInfo active = getRootInActiveWindow();
        if (active != null) roots.add(active);
        try {
            List<AccessibilityWindowInfo> windows = getWindows();
            if (windows != null) for (AccessibilityWindowInfo window : windows) {
                if (window != null && window.getType() == AccessibilityWindowInfo.TYPE_APPLICATION) {
                    AccessibilityNodeInfo root = window.getRoot();
                    if (root != null) roots.add(root);
                }
            }
        } catch (Exception ignored) { }
        AccessibilityNodeInfo found = null;
        for (int i = 0; i < roots.size(); i++) {
            AccessibilityNodeInfo root = roots.get(i);
            if (found == null) found = searchTree(root);
            root.recycle();
            if (found != null) {
                for (int j = i + 1; j < roots.size(); j++) roots.get(j).recycle();
                break;
            }
        }
        return found;
    }

    private AccessibilityNodeInfo searchTree(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> nodes = new ArrayList<>();
        collect(root, nodes, 0);
        AccessibilityNodeInfo result = null;
        for (AccessibilityNodeInfo node : nodes) {
            String label = ((node.getText() == null ? "" : node.getText().toString()) + " " +
                    (node.getContentDescription() == null ? "" : node.getContentDescription().toString()) +
                    " " + safeViewId(node)).toLowerCase(Locale.ROOT);
            if (isSendLabel(label)) {
                result = clickableAncestor(node);
                if (result != null) break;
            }
        }
        for (AccessibilityNodeInfo node : nodes) node.recycle();
        return result;
    }
    private String safeViewId(AccessibilityNodeInfo node) {
        try { String id = node.getViewIdResourceName(); return id == null ? "" : id; }
        catch (Exception ignored) { return ""; }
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
            if (child != null) { collect(child, out, depth + 1); child.recycle(); }
        }
    }
    private boolean isSendLabel(String label) {
        if (label == null || label.trim().isEmpty()) return false;
        String s = label.toLowerCase(Locale.ROOT);
        return s.equals("send") || s.equals("ارسال") || s.equals("ارسال پیام") ||
                s.equals("فرستادن") || s.equals("send message") || s.equals("ارسال پیامک") ||
                s.equals("send message button") || s.equals("ارسال پیام به مخاطب") ||
                s.contains("/id/send") || s.endsWith(":id/send") || s.contains("send_button") ||
                s.contains("ارسال");
    }
    private void stopSequence(String message) {
        busy = false;
        activeMessage = "";
        sentCount = 0;
        handler.removeCallbacksAndMessages(null);
        TripleSendIME.finishSendSequence();
        if (message != null) Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
