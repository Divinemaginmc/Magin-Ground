// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Entry point for the isolated Android port probe; this does not start the Terasology game engine yet. */
public final class MainActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(10, 16, 23);
    private static final int PANEL = Color.rgb(17, 26, 36);
    private static final int TEXT = Color.rgb(233, 240, 246);
    private static final int MUTED = Color.rgb(157, 173, 187);
    private static final int ACCENT = Color.rgb(116, 220, 176);
    private static final long PROBE_TIMEOUT_MILLIS = 15_000;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private TextView statusView;
    private TextView diagnosticsView;
    private GraphicsProbeView graphicsProbeView;
    private boolean probeCompleted;

    private final Runnable probeTimeout = () -> {
        if (!probeCompleted && statusView != null) {
            statusView.setText("No EGL/GLES context has reported yet. Check logcat for device EGL support or context-creation errors.");
            diagnosticsView.setText("This is still a native Android diagnostic shell, not the playable game.\n\n"
                    + "If the graphics panel remains blank, the device may not expose an ES 2/3 window context to the probe.");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(BACKGROUND);
        window.setNavigationBarColor(BACKGROUND);

        setContentView(createContentView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (graphicsProbeView != null) {
            graphicsProbeView.onResume();
            if (!probeCompleted) {
                mainHandler.removeCallbacks(probeTimeout);
                mainHandler.postDelayed(probeTimeout, PROBE_TIMEOUT_MILLIS);
            }
        }
    }

    @Override
    protected void onPause() {
        mainHandler.removeCallbacks(probeTimeout);
        if (graphicsProbeView != null) {
            graphicsProbeView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacks(probeTimeout);
        super.onDestroy();
    }

    private View createContentView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        int horizontalPadding = dp(22);
        root.setPadding(horizontalPadding, dp(24), horizontalPadding, dp(18));

        TextView title = makeText("TERASOLOGY / ANDROID PORT", 14, ACCENT, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(title, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView subtitle = makeText("Standalone native build · graphics capability probe", 20, TEXT,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(8);
        root.addView(subtitle, subtitleParams);

        statusView = makeText("Starting EGL/GLES probe…", 14, ACCENT, Typeface.DEFAULT);
        statusView.setGravity(Gravity.CENTER_VERTICAL);
        statusView.setPadding(dp(14), dp(12), dp(14), dp(12));
        statusView.setBackground(roundedPanel());
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(18);
        root.addView(statusView, statusParams);

        FrameLayout graphicsFrame = new FrameLayout(this);
        graphicsFrame.setBackground(roundedPanel());
        graphicsProbeView = new GraphicsProbeView(this, this::onProbeResult);
        graphicsProbeView.setBackgroundColor(PANEL);
        FrameLayout.LayoutParams surfaceParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        graphicsFrame.addView(graphicsProbeView, surfaceParams);
        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(144));
        frameParams.topMargin = dp(14);
        root.addView(graphicsFrame, frameParams);

        TextView disclaimer = makeText(
                "The engine, gameplay modules, and world renderer are not connected yet. "
                        + "This separate build is intentionally kept out of the Magin Ground library until the game is playable.",
                13, MUTED, Typeface.DEFAULT);
        disclaimer.setPadding(dp(2), dp(12), dp(2), dp(12));
        root.addView(disclaimer, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        diagnosticsView = makeText("Waiting for an EGL surface. Device details will appear here and in Android logcat.",
                12, TEXT, Typeface.create("monospace", Typeface.NORMAL));
        diagnosticsView.setTextIsSelectable(true);
        diagnosticsView.setPadding(dp(14), dp(14), dp(14), dp(14));
        diagnosticsView.setBackground(roundedPanel());

        ScrollView diagnosticsScroll = new ScrollView(this);
        diagnosticsScroll.setFillViewport(true);
        diagnosticsScroll.addView(diagnosticsView, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        root.addView(diagnosticsScroll, scrollParams);

        return root;
    }

    private void onProbeResult(GraphicsCapabilities capabilities) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            probeCompleted = true;
            mainHandler.removeCallbacks(probeTimeout);
            statusView.setText(capabilities.getSummary());
            diagnosticsView.setText(capabilities.toDiagnosticReport());
        });
    }

    private TextView makeText(String value, int sizeSp, int color, Typeface typeface) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextColor(color);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        textView.setTypeface(typeface);
        textView.setLineSpacing(dp(3), 1.0f);
        return textView;
    }

    private GradientDrawable roundedPanel() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(PANEL);
        drawable.setCornerRadius(dp(14));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
