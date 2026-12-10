package com.jessedev.munoxtv;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import org.json.*;
import java.io.*;
import java.util.Scanner;

public class MainActivity extends Activity {
    private WebView web;
    private PlayerView video;
    private LinearLayout root;
    private ExoPlayer player;
    private JSONArray channels;
    private int channel = -1;
    private boolean readyToPlay;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(), i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
            return i;
        });
        video = new PlayerView(this);
        root.addView(video, -1, 1);
        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        try (InputStream in = getAssets().open("final-channels.json");
             Scanner scanner = new Scanner(in,"UTF-8")) {
            channels = new JSONArray(scanner.useDelimiter("\\A").next());
        } catch (Exception e) { throw new IllegalStateException("Channel catalogue unavailable", e); }
        web.setBackgroundColor(Color.BLACK);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return true; }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
        });
        web.addJavascriptInterface(new Bridge(), "TV");
        web.loadUrl("file:///android_asset/index.html");
        layoutPlayer();
    }

    private class Bridge {
        @JavascriptInterface public String catalogue() { return channels.toString(); }
        @JavascriptInterface public void play(int index, boolean auto, boolean keep) {
            runOnUiThread(() -> startChannel(index, auto, keep));
        }
        @JavascriptInterface public void closePlayer() { runOnUiThread(() -> {
            channel = -1; releasePlayer(); portrait(); layoutPlayer();
        }); }
        @JavascriptInterface public void fullscreen() { runOnUiThread(() ->
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)); }
        @JavascriptInterface public void exit() { runOnUiThread(() -> finish()); }
    }

    private void startChannel(int index, boolean auto, boolean keep) {
        JSONObject item = channels.optJSONObject(index);
        if (item == null) return;
        releasePlayer();
        channel = index;
        player = new ExoPlayer.Builder(this).build();
        video.setPlayer(player);
        video.setKeepScreenOn(keep);
        if (keep) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        video.setFullscreenButtonClickListener(full -> {
            if (isWide()) portrait();
            else setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        });
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException error) {
                portrait();
                web.evaluateJavascript("showError()", null);
            }
        });
        player.setMediaItem(MediaItem.fromUri(item.optString("url")));
        player.prepare();
        player.setPlayWhenReady(auto);
        layoutPlayer();
    }

    private void portrait() { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED); }
    private boolean isWide() { return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE; }
    private void layoutPlayer() {
        boolean full = channel >= 0 && isWide();
        video.setVisibility(channel >= 0 ? View.VISIBLE : View.GONE);
        video.setLayoutParams(new LinearLayout.LayoutParams(-1, full ? -1 : getResources().getDisplayMetrics().widthPixels * 9 / 16));
        web.setVisibility(full ? View.GONE : View.VISIBLE);
        video.setFullscreenButtonState(full);
        getWindow().getDecorView().setSystemUiVisibility(full ? 5894 : 0);
    }
    @Override public void onConfigurationChanged(Configuration c) { super.onConfigurationChanged(c); layoutPlayer(); }
    @Override public void onBackPressed() {
        if (channel >= 0 && isWide()) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        else web.evaluateJavascript("goBack()", null);
    }
    private void releasePlayer() {
        video.setPlayer(null);
        if (player != null) { player.release(); player = null; }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    @Override protected void onStop() {
        if (player != null) { readyToPlay = player.getPlayWhenReady(); player.pause(); }
        super.onStop();
    }
    @Override protected void onStart() { super.onStart(); if (player != null && readyToPlay) player.play(); }
    @Override protected void onDestroy() { releasePlayer(); web.destroy(); super.onDestroy(); }
}
