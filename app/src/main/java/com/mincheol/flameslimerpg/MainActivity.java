package com.mincheol.flameslimerpg;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/**
 * 불꽃 슬라임 RPG — 메인 액티비티
 *
 * 순수 Android 프레임워크(Activity + WebView)만 사용한다. 외부 라이브러리 의존성 없음.
 * - assets/www/index.html (오프라인 100% 로컬 게임) 로드
 * - 몰입형 풀스크린(sticky) + 가로/세로 자동 대응
 * - JS 브리지(AndroidFSRPG): 화면 꺼짐 방지(FLAG_KEEP_SCREEN_ON), 진동
 * - onPause → JS 저장 트리거(window.FSRPG.onPause) 후 WebView 타이머 정지
 * - onResume → WebView 재개 + JS 복귀 정산 트리거(window.FSRPG.onResume)
 * - 뒤로가기 → JS handleBack()이 처리(일시정지·모달 닫기·탭 복귀). 타이틀에서만 앱 종료
 */
public class MainActivity extends Activity {

    private static final String GAME_URL = "file:///android_asset/www/index.html";

    private WebView webView;
    private boolean pageReady = false;
    private boolean keepScreenOn = true;
    private volatile boolean timersPaused = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Api30Impl.setDecorFitsSystemWindows(window);
        }

        webView = new WebView(this);
        webView.setBackgroundColor(0xFF04070D);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setLongClickable(false);
        webView.setHapticFeedbackEnabled(false);
        webView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                return true;
            }
        });

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF04070D);
        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        configureWebView(webView);
        applyKeepScreenOn(keepScreenOn);
        hideSystemBars();

        webView.loadUrl(GAME_URL);
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    private void configureWebView(WebView view) {
        WebSettings s = view.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // localStorage: 세이브 · 오프라인 자동사냥 타임스탬프
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        // file:///android_asset/www/index.html 페이지가 같은 로컬 에셋(assets/www/assets/*)을 불러올 수 있게 허용
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setMediaPlaybackRequiresUserGesture(false); // Web Audio 효과음 즉시 재생
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setTextZoom(100);                    // 시스템 글자 크기 배율과 무관하게 UI 고정
        s.setDefaultTextEncodingName("utf-8");
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            s.setSafeBrowsingEnabled(false);
        }
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        view.addJavascriptInterface(new JsBridge(), "AndroidFSRPG");

        view.setWebChromeClient(new WebChromeClient());

        view.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                // 완전 오프라인 게임: 외부/내부 페이지 이동을 모두 차단
                return true;
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return true;
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                pageReady = true;
                // 저장된 설정(화면 유지 여부)을 JS가 페이지 초기화 시 브리지로 다시 보낸다
                applyKeepScreenOn(keepScreenOn);
            }
        });
    }

    /** JS → 네이티브 브리지 (window.AndroidFSRPG) */
    public class JsBridge {
        @JavascriptInterface
        public void setKeepScreenOn(final boolean on) {
            keepScreenOn = on;
            applyKeepScreenOn(on);
        }

        @JavascriptInterface
        public void vibrate(final int ms) {
            try {
                Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (v == null || !v.hasVibrator()) {
                    return;
                }
                int d = Math.max(1, Math.min(120, ms));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrateNew(v, d);
                } else {
                    vibrateLegacy(v, d);
                }
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public String getPlatform() {
            return "android";
        }
    }

    private void applyKeepScreenOn(final boolean on) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (on) {
                        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    } else {
                        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }
                } catch (Exception ignored) {
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Api30Impl.hideSystemBars(getWindow());
            } else {
                View decor = getWindow().getDecorView();
                decor.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        if (webView != null) {
            timersPaused = false;
            webView.resumeTimers();
            webView.onResume();
            if (pageReady) {
                // 앱 복귀: 경과 시간을 계산해 오프라인 자동사냥 보상을 정산한다
                webView.evaluateJavascript(
                        "(window.FSRPG && window.FSRPG.onResume) ? window.FSRPG.onResume() : null", null);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView == null) {
            return;
        }
        // 잠금/백그라운드 진입: 마지막 활동 시각(lastActiveAt)을 JS가 저장한 뒤 WebView를 멈춘다
        webView.evaluateJavascript(
                "(window.FSRPG && window.FSRPG.onPause) ? window.FSRPG.onPause() : null",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        pauseWebViewTimers();
                    }
                });
        // evaluateJavascript 콜백이 오지 않는 예외 상황에서도 확실히 멈추도록 안전장치
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                pauseWebViewTimers();
            }
        }, 300);
    }

    private void pauseWebViewTimers() {
        if (webView == null || timersPaused) {
            return;
        }
        timersPaused = true;
        try {
            webView.onPause();
            webView.pauseTimers();
        } catch (Exception ignored) {
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView == null || !pageReady) {
            finish();
            return;
        }
        // JS가 처리(모달 닫기 · 탭 복귀 · 일시정지)하면 유지, 타이틀 화면이면 앱 종료
        webView.evaluateJavascript(
                "(window.FSRPG && window.FSRPG.handleBack) ? window.FSRPG.handleBack() : false",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        boolean handled = "true".equals(value);
                        if (!handled) {
                            finish();
                        }
                    }
                });
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (webView != null) {
            try {
                webView.removeJavascriptInterface("AndroidFSRPG");
                webView.stopLoading();
                webView.setWebChromeClient(null);
                webView.setWebViewClient(new WebViewClient());
                webView.destroy();
            } catch (Exception ignored) {
            }
            webView = null;
        }
        super.onDestroy();
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.O)
    private void vibrateNew(Vibrator v, int ms) {
        try {
            v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
        } catch (Exception ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    private void vibrateLegacy(Vibrator v, int ms) {
        try {
            v.vibrate((long) ms);
        } catch (Exception ignored) {
        }
    }

    /** API 30+ 전용 몰입형/엣지투엣지 처리 (구버전 기기에서 클래스 로드되지 않도록 분리) */
    @android.annotation.TargetApi(Build.VERSION_CODES.R)
    private static class Api30Impl {
        static void setDecorFitsSystemWindows(Window window) {
            window.setDecorFitsSystemWindows(false);
        }

        static void hideSystemBars(Window window) {
            android.view.WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(android.view.WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
    }
}
