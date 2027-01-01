package com.qingxinji.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.biometrics.BiometricPrompt;
import android.media.AudioAttributes;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.Executor;

/**
 * 清心记 Android 壳。
 * 仅使用 Android 平台 API（不依赖 AndroidX / Kotlin），降低不同厂商 ROM 的启动风险。
 * 注意：刻意不声明 INTERNET 权限，应用完全离线。
 */
public class MainActivity extends Activity {

    private static final String TAG = "QingxinJi";
    private static final int REQ_FILE = 1001;
    private static final int REQ_NOTIF = 1002;
    private static final String PERM_NOTIF = "android.permission.POST_NOTIFICATIONS";
    private static final int COLOR_LIGHT_BG = 0xFFEEF4F0;
    private static final int COLOR_DARK_BG = 0xFF101B18;

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private String launchAction = "";
    private TextToSpeech tts;
    private boolean ttsReady;
    private String pendingSpeak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            launchAction = actionFrom(getIntent());
            boot();
        } catch (Throwable t) {
            Log.e(TAG, "boot failed", t);
            showBootError(t);
        }
    }

    private static String actionFrom(Intent intent) {
        if (intent == null) return "";
        String a = intent.getStringExtra("qx_action");
        return "sos".equals(a) ? "sos" : "";
    }

    private void runJs(final String js) {
        runOnUiThread(() -> {
            if (webView != null) {
                try {
                    webView.evaluateJavascript(js, null);
                } catch (Exception ignored) {
                }
            }
        });
    }

    private void boot() {
        // 默认禁止截屏 / 录屏 / 最近任务预览，页面加载后会按用户设置（允许截屏）放开
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);

        webView = new WebView(this);
        setContentView(webView);

        getWindow().setStatusBarColor(COLOR_LIGHT_BG);
        applyLightStatus(true);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.setBackgroundColor(COLOR_LIGHT_BG);
        webView.addJavascriptInterface(new NativeBridge(), "QingxinNative");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                Uri u = req.getUrl();
                if ("file".equals(u.getScheme()) && u.getPath() != null
                        && u.getPath().startsWith("/android_asset/")) {
                    return false;
                }
                // 外部链接（如「关于」里的项目地址）交给系统浏览器打开
                if ("http".equals(u.getScheme()) || "https".equals(u.getScheme())) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, u));
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "无法打开浏览器", Toast.LENGTH_SHORT).show();
                    }
                }
                return true;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = cb;
                try {
                    Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    startActivityForResult(Intent.createChooser(i, "选择备份文件"), REQ_FILE);
                } catch (Exception e) {
                    filePathCallback = null;
                    try {
                        cb.onReceiveValue(null);
                    } catch (Exception ignored) {
                    }
                    Toast.makeText(MainActivity.this, "无法打开文件选择器", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });

        try {
            ReminderScheduler.ensureChannel(this);
        } catch (Exception e) {
            Log.e(TAG, "channel failed", e);
        }

        webView.loadUrl("file:///android_asset/index.html");
    }

    private void applyLightStatus(boolean light) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController ic = getWindow().getInsetsController();
            if (ic != null) {
                ic.setSystemBarsAppearance(
                        light ? WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS : 0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        } else {
            int flags = getWindow().getDecorView().getSystemUiVisibility();
            if (light) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
    }

    private void showBootError(Throwable t) {
        try {
            ScrollView sc = new ScrollView(this);
            TextView tv = new TextView(this);
            tv.setPadding(48, 96, 48, 48);
            tv.setTextSize(13f);
            tv.setTextColor(0xFF1F2A26);
            tv.setTextIsSelectable(true);
            StringBuilder sb = new StringBuilder();
            sb.append("清心记启动时遇到问题，请把此页截图反馈：\n\n");
            sb.append(t.getClass().getName()).append(": ").append(t.getMessage()).append("\n\n");
            StackTraceElement[] st = t.getStackTrace();
            for (int i = 0; i < Math.min(st.length, 14); i++) {
                sb.append("  at ").append(st[i]).append('\n');
            }
            tv.setText(sb.toString());
            sc.addView(tv);
            setContentView(sc);
        } catch (Throwable ignored) {
            // 最后的兜底失败时只能交给系统处理
        }
    }

    private class NativeBridge {
        @JavascriptInterface
        public void setDark(final boolean dark) {
            runOnUiThread(() -> {
                int bg = dark ? COLOR_DARK_BG : COLOR_LIGHT_BG;
                getWindow().setStatusBarColor(bg);
                applyLightStatus(!dark);
                if (webView != null) webView.setBackgroundColor(bg);
            });
        }

        @JavascriptInterface
        public void vibrate(final int ms) {
            try {
                int dur = Math.max(10, Math.min(400, ms));
                Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (v == null || !v.hasVibrator()) return;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(dur, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(dur);
                }
            } catch (Exception e) {
                Log.e(TAG, "vibrate failed", e);
            }
        }

        @JavascriptInterface
        public void vibratePattern(final String pattern) {
            try {
                if (pattern == null || pattern.trim().isEmpty()) return;
                String[] parts = pattern.split(",");
                int n = parts.length;
                if (n == 0 || n > 32) return;
                long[] timings = new long[n];
                for (int i = 0; i < n; i++) {
                    long tv;
                    try {
                        tv = Long.parseLong(parts[i].trim());
                    } catch (Exception ex) {
                        tv = 0;
                    }
                    timings[i] = Math.max(0, Math.min(800, tv));
                }
                Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (v == null || !v.hasVibrator()) return;
                v.vibrate(VibrationEffect.createWaveform(timings, -1));
            } catch (Exception e) {
                Log.e(TAG, "vibratePattern failed", e);
            }
        }

        @JavascriptInterface
        public void prepareTts() {
            runOnUiThread(() -> initTts());
        }

        @JavascriptInterface
        public void speak(final String text) {
            if (text == null || text.isEmpty()) return;
            runOnUiThread(() -> {
                initTts();
                if (tts == null) return;
                if (ttsReady) {
                    try {
                        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qx");
                    } catch (Exception e) {
                        Log.e(TAG, "speak failed", e);
                    }
                } else {
                    pendingSpeak = text;
                }
            });
        }

        @JavascriptInterface
        public void stopSpeak() {
            runOnUiThread(() -> {
                pendingSpeak = null;
                if (tts != null) {
                    try {
                        tts.stop();
                    } catch (Exception e) {
                        Log.e(TAG, "tts stop failed", e);
                    }
                }
            });
        }

        @JavascriptInterface
        public void setKeepOn(final boolean on) {
            runOnUiThread(() -> {
                if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }

        /** 禁止（默认）或允许截屏 / 录屏 / 最近任务缩略图 */
        @JavascriptInterface
        public void setSecure(final boolean secure) {
            runOnUiThread(() -> {
                try {
                    if (secure) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                } catch (Exception e) {
                    Log.e(TAG, "setSecure failed", e);
                }
            });
        }

        @JavascriptInterface
        public boolean hasBiometric() {
            try {
                if (Build.VERSION.SDK_INT < 28) return false;
                PackageManager pm = getPackageManager();
                return pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
                        || pm.hasSystemFeature(PackageManager.FEATURE_FACE);
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void authenticate() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT < 28 || webView == null) {
                    runJs("window.__qxBioFail&&window.__qxBioFail()");
                    return;
                }
                try {
                    final Executor ex = getMainExecutor();
                    BiometricPrompt bp = new BiometricPrompt.Builder(MainActivity.this)
                            .setTitle("指纹解锁")
                            .setSubtitle("验证后进入清心记")
                            .setNegativeButton("使用密码", ex, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    runJs("window.__qxBioFail&&window.__qxBioFail()");
                                }
                            })
                            .build();
                    bp.authenticate(new CancellationSignal(), ex, new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            runJs("window.__qxBioOk&&window.__qxBioOk()");
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            runJs("window.__qxBioFail&&window.__qxBioFail()");
                        }

                        @Override
                        public void onAuthenticationFailed() {
                            runJs("window.__qxBioFail&&window.__qxBioFail()");
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "biometric failed", e);
                    runJs("window.__qxBioFail&&window.__qxBioFail()");
                }
            });
        }

        /** 每日本地通知：enabled=false 取消；否则按 hour:minute 每日提醒，可选第二条高危时段提醒 */
        @JavascriptInterface
        public void setReminder(final boolean enabled, final int hour, final int minute, final String text,
                                final boolean hotEnabled, final int hotHour, final int hotMinute) {
            runOnUiThread(() -> {
                try {
                    if (!enabled) {
                        ReminderScheduler.cancel(MainActivity.this);
                        return;
                    }
                    if (Build.VERSION.SDK_INT >= 33
                            && checkSelfPermission(PERM_NOTIF) != PackageManager.PERMISSION_GRANTED) {
                        try {
                            requestPermissions(new String[]{PERM_NOTIF}, REQ_NOTIF);
                        } catch (Exception ignored) {
                        }
                    }
                    ReminderScheduler.schedule(MainActivity.this, hour, minute, text);
                    if (hotEnabled) ReminderScheduler.scheduleHot(MainActivity.this, hotHour, hotMinute);
                    else ReminderScheduler.cancelHot(MainActivity.this);
                } catch (Exception e) {
                    Log.e(TAG, "setReminder failed", e);
                }
            });
        }

        /** 当前是否允许发通知（Android 13+ 需运行时授权，用户可能拒绝或在系统设置里撤销） */
        @JavascriptInterface
        public boolean canNotify() {
            try {
                return ReminderScheduler.canNotify(MainActivity.this);
            } catch (Exception e) {
                return false;
            }
        }

        /** 打开本应用的通知设置页，让用户补授权限 */
        @JavascriptInterface
        public void openNotificationSettings() {
            runOnUiThread(() -> {
                try {
                    Intent i;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                        i.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                    } else {
                        i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + getPackageName()));
                    }
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    Log.e(TAG, "openNotificationSettings failed", e);
                }
            });
        }

        /** 首页数据同步给桌面小组件 */
        @JavascriptInterface
        public void updateWidget(final int days, final int score, final int recorded,
                                 final String items, final int goal) {
            runOnUiThread(() -> {
                try {
                    StreakWidget.updateAll(MainActivity.this, days, score, recorded == 1, items, goal);
                } catch (Exception e) {
                    Log.e(TAG, "updateWidget failed", e);
                }
            });
        }

        /** 请求系统把指定尺寸的小组件固定到桌面；是否添加由用户在系统弹窗中决定 */
        @JavascriptInterface
        public void pinWidget(final boolean large) {
            runOnUiThread(() -> {
                boolean ok = false;
                try {
                    AppWidgetManager mgr = AppWidgetManager.getInstance(MainActivity.this);
                    if (Build.VERSION.SDK_INT >= 26 && mgr.isRequestPinAppWidgetSupported()) {
                        ComponentName cn = new ComponentName(MainActivity.this,
                                large ? StreakWidgetLarge.class : StreakWidget.class);
                        ok = mgr.requestPinAppWidget(cn, null, null);
                        if (ok) StreakWidget.refreshAll(MainActivity.this);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "pinWidget failed", e);
                }
                runJs("window.__qxPinResult && window.__qxPinResult(" + (ok ? "true" : "false") + ")");
            });
        }

        @JavascriptInterface
        public String getLaunchAction() {
            String a = launchAction;
            launchAction = "";
            return a == null ? "" : a;
        }

        @JavascriptInterface
        public boolean saveFile(String name, String content) {
            try {
                String safe = name == null ? "backup.json"
                        : name.replaceAll("[^\\w\\u4e00-\\u9fa5.\\-]", "_");
                byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
                String mime = safe.endsWith(".csv") ? "text/csv" : "application/json";
                String where = writeToDownloads(safe, bytes, mime);
                if (where == null) return false;
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "已保存：" + where, Toast.LENGTH_LONG).show());
                return true;
            } catch (Exception e) {
                Log.e(TAG, "saveFile failed", e);
                return false;
            }
        }

        /** 保存 PNG 长图（base64，不含 data: 前缀） */
        @JavascriptInterface
        public boolean saveImage(String name, String base64) {
            try {
                String safe = name == null ? "review.png"
                        : name.replaceAll("[^\\w\\u4e00-\\u9fa5.\\-]", "_");
                if (!safe.endsWith(".png")) safe = safe + ".png";
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                String where = writeToDownloads(safe, bytes, "image/png");
                if (where == null) return false;
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "已保存：" + where, Toast.LENGTH_LONG).show());
                return true;
            } catch (Exception e) {
                Log.e(TAG, "saveImage failed", e);
                return false;
            }
        }
    }

    private void initTts() {
        if (tts != null) return;
        try {
            tts = new TextToSpeech(this, status -> {
                if (status != TextToSpeech.SUCCESS) {
                    Log.e(TAG, "tts init failed: " + status);
                    return;
                }
                try {
                    int r = tts.setLanguage(Locale.SIMPLIFIED_CHINESE);
                    tts.setSpeechRate(1.02f);
                    tts.setPitch(1.0f);
                    tts.setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build());
                    if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.w(TAG, "tts chinese unavailable: " + r);
                        return;
                    }
                    ttsReady = true;
                    if (pendingSpeak != null) {
                        String p = pendingSpeak;
                        pendingSpeak = null;
                        tts.speak(p, TextToSpeech.QUEUE_FLUSH, null, "qx");
                    }
                } catch (Exception e) {
                    Log.e(TAG, "tts init config failed", e);
                }
            });
        } catch (Exception e) {
            tts = null;
            Log.e(TAG, "tts create failed", e);
        }
    }

    private String writeToDownloads(String safe, byte[] bytes, String mime) throws Exception {
        String where;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, safe);
            cv.put(MediaStore.Downloads.MIME_TYPE, mime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/清心记");
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return null;
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(bytes);
            }
            where = "下载/清心记/" + safe;
        } else {
            // Android 8.x：写入应用专属下载目录，无需存储权限
            File base = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (base == null) return null;
            File dir = new File(base, "清心记");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File f = new File(dir, safe);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(bytes);
            }
            MediaScannerConnection.scanFile(MainActivity.this,
                    new String[]{f.getAbsolutePath()}, null, null);
            where = f.getAbsolutePath();
        }
        return where;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_FILE || filePathCallback == null) return;
        Uri[] result = null;
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            result = new Uri[]{data.getData()};
        }
        filePathCallback.onReceiveValue(result);
        filePathCallback = null;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIF && grantResults != null && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            try {
                ReminderScheduler.rescheduleFromPrefs(this);
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if ("sos".equals(actionFrom(intent))) {
            launchAction = "sos";
            runJs("window.__qxAction&&window.__qxAction('sos')");
        }
    }

    @Override
    public void onBackPressed() {
        if (webView == null) {
            finish();
            return;
        }
        webView.evaluateJavascript(
                "(function(){try{if(window.qxBack&&window.qxBack())return '1'}catch(e){}" +
                        "var m=document.getElementById('mask');" +
                        "if(m&&m.classList.contains('show')&&typeof closeSheet==='function')" +
                        "{closeSheet();return '1'}return '0'})()",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        if (!"\"1\"".equals(value) && !"1".equals(value)) finish();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        pendingSpeak = null;
        if (tts != null) {
            try {
                tts.stop();
                tts.shutdown();
            } catch (Exception e) {
                Log.e(TAG, "tts shutdown failed", e);
            }
            tts = null;
            ttsReady = false;
        }
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
