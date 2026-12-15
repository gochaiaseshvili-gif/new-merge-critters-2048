package com.iasegstudio.mergecritters2048;

import android.content.ComponentCallbacks2;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.getcapacitor.BridgeActivity;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends BridgeActivity {

    // Official Google Test Ad Unit IDs (Closed Testing)
    private static final String TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111";
    private static final String TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712";
    private static final String TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917";

    private LinearLayout rootLayout;
    private FrameLayout bannerContainer;
    private AdView adView;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;
    private ConsentInformation consentInformation;

    private final AtomicBoolean isMobileAdsInitialized = new AtomicBoolean(false);
    private boolean isDestroyed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setupLayoutAndInsets();
        attachJsBridge();
        requestConsentAndInitAds();
    }

    private void setupLayoutAndInsets() {
        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (webView == null) return;

        ViewParent parent = webView.getParent();
        if (!(parent instanceof ViewGroup)) return;
        ViewGroup originalParent = (ViewGroup) parent;

        int index = originalParent.indexOfChild(webView);
        ViewGroup.LayoutParams originalParams = webView.getLayoutParams();
        originalParent.removeView(webView);

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#14112b"));
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout.LayoutParams webParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
        );
        rootLayout.addView(webView, webParams);

        bannerContainer = new FrameLayout(this);
        bannerContainer.setBackgroundColor(Color.parseColor("#14112b"));
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bannerParams.gravity = Gravity.CENTER_HORIZONTAL;
        rootLayout.addView(bannerContainer, bannerParams);

        originalParent.addView(rootLayout, index, originalParams);

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        updateBannerVisibilityForOrientation(getResources().getConfiguration());
    }

    private void attachJsBridge() {
        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (webView != null) {
            webView.addJavascriptInterface(new AndroidAdsBridge(), "AndroidAds");
        }
    }

    private void requestConsentAndInitAds() {
        ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
        consentInformation = UserMessagingPlatform.getConsentInformation(this);
        consentInformation.requestConsentInfoUpdate(
                this,
                params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        this,
                        formError -> {
                            if (consentInformation.canRequestAds()) {
                                initializeMobileAds();
                            }
                        }
                ),
                requestConsentError -> {
                    if (consentInformation != null && consentInformation.canRequestAds()) {
                        initializeMobileAds();
                    }
                }
        );

        if (consentInformation.canRequestAds()) {
            initializeMobileAds();
        }
    }

    private void initializeMobileAds() {
        if (isDestroyed || isMobileAdsInitialized.getAndSet(true)) return;

        MobileAds.initialize(this, initializationStatus -> {
            if (isDestroyed) return;
            runOnUiThread(() -> {
                loadBannerAd();
                loadInterstitialAd();
                loadRewardedAd();
            });
        });
    }

    private void loadBannerAd() {
        if (isDestroyed || bannerContainer == null) return;
        if (adView != null) {
            bannerContainer.removeAllViews();
            adView.destroy();
        }

        adView = new AdView(this);
        adView.setAdUnitId(TEST_BANNER_ID);
        adView.setAdSize(AdSize.BANNER);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL
        );
        bannerContainer.addView(adView, lp);
        adView.loadAd(new AdRequest.Builder().build());
    }

    private void loadInterstitialAd() {
        if (isDestroyed) return;
        InterstitialAd.load(
                this,
                TEST_INTERSTITIAL_ID,
                new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        interstitialAd = ad;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        interstitialAd = null;
                    }
                }
        );
    }

    private void loadRewardedAd() {
        if (isDestroyed) return;
        RewardedAd.load(
                this,
                TEST_REWARDED_ID,
                new AdRequest.Builder().build(),
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        rewardedAd = ad;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        rewardedAd = null;
                    }
                }
        );
    }

    private void updateBannerVisibilityForOrientation(Configuration config) {
        if (bannerContainer == null || config == null) return;
        boolean compactLandscape =
                config.orientation == Configuration.ORIENTATION_LANDSCAPE
                        && config.screenHeightDp <= 550;
        bannerContainer.setVisibility(compactLandscape ? View.GONE : View.VISIBLE);
    }

    private void evalJs(String script) {
        if (isDestroyed || getBridge() == null) return;
        WebView webView = getBridge().getWebView();
        if (webView != null) {
            webView.post(() -> {
                if (!isDestroyed) {
                    webView.evaluateJavascript(script, null);
                }
            });
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateBannerVisibilityForOrientation(newConfig);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adView != null) {
            adView.resume();
        }
    }

    @Override
    public void onPause() {
        if (adView != null) {
            adView.pause();
        }
        super.onPause();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN && getBridge() != null) {
            WebView webView = getBridge().getWebView();
            if (webView != null) {
                webView.clearCache(false);
            }
        }
    }

    @Override
    public void onDestroy() {
        isDestroyed = true;

        if (getBridge() != null && getBridge().getWebView() != null) {
            WebView webView = getBridge().getWebView();
            webView.removeJavascriptInterface("AndroidAds");
        }

        if (bannerContainer != null) {
            bannerContainer.removeAllViews();
        }
        if (adView != null) {
            adView.destroy();
            adView = null;
        }
        interstitialAd = null;
        rewardedAd = null;

        super.onDestroy();
    }

    public class AndroidAdsBridge {

        @JavascriptInterface
        public void initAds(String configJson) {
            runOnUiThread(() -> {
                if (consentInformation != null && consentInformation.canRequestAds()) {
                    initializeMobileAds();
                }
            });
        }

        @JavascriptInterface
        public void showInterstitial(String adUnitId) {
            runOnUiThread(() -> {
                if (isDestroyed || interstitialAd == null) {
                    evalJs("window.__onAdClosed && window.__onAdClosed();");
                    loadInterstitialAd();
                    return;
                }

                InterstitialAd adToShow = interstitialAd;
                interstitialAd = null;
                adToShow.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        evalJs("window.__onAdClosed && window.__onAdClosed();");
                        loadInterstitialAd();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                        evalJs("window.__onAdClosed && window.__onAdClosed();");
                        loadInterstitialAd();
                    }
                });
                adToShow.show(MainActivity.this);
            });
        }

        @JavascriptInterface
        public void showRewarded(String adUnitId) {
            runOnUiThread(() -> {
                if (isDestroyed || rewardedAd == null) {
                    evalJs("window.__onRewardedClosed && window.__onRewardedClosed();");
                    loadRewardedAd();
                    return;
                }

                RewardedAd adToShow = rewardedAd;
                rewardedAd = null;
                final boolean[] earned = {false};

                adToShow.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        if (!earned[0]) {
                            evalJs("window.__onRewardedClosed && window.__onRewardedClosed();");
                        }
                        loadRewardedAd();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                        evalJs("window.__onRewardedClosed && window.__onRewardedClosed();");
                        loadRewardedAd();
                    }
                });

                adToShow.show(MainActivity.this, rewardItem -> {
                    earned[0] = true;
                    evalJs("window.__onRewardedEarned && window.__onRewardedEarned();");
                });
            });
        }

        @JavascriptInterface
        public void showPrivacyOptionsForm() {
            runOnUiThread(() -> UserMessagingPlatform.showPrivacyOptionsForm(
                    MainActivity.this,
                    formError -> {
                        // Form closed or not required
                    }
            ));
        }
    }
}
