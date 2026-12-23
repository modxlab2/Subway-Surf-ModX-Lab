package com.android.support;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Self-contained spotlight onboarding ("coach mark") overlay for the full-screen toolbar icons.
 * Also provides lightweight floating tooltip bubbles for long-press / hover accessibility.
 * Zero R.* / res/ / assets/ dependency — safe for DEX + .so injection.
 */
final class CoachMarkOverlay extends FrameLayout {

    static final class Step {
        final View target;
        final String title;
        final String message;

        Step(View target, String title, String message) {
            this.target = target;
            this.title = title;
            this.message = message;
        }
    }

    interface Callback {
        void onCompleted(boolean skipped);
    }

    private static final int SCRIM_COLOR = 0xB8000000;
    private static final float SPOTLIGHT_PAD_DP = 4f;
    private static final float SPOTLIGHT_RADIUS_DP = 8f;
    private static final float PULSE_EXPAND_DP = 6f;
    private static final float CARD_CORNER_DP = 10f;
    private static final float CARD_MARGIN_DP = 8f;
    private static final float CARD_MAX_WIDTH_DP = 256f;
    private static final float ARROW_W_DP = 14f;
    private static final float ARROW_H_DP = 7f;
    private static final long FADE_IN_MS = 220L;
    private static final long FADE_OUT_MS = 160L;
    private static final long MOVE_MS = 260L;
    private static final long PULSE_MS = 1250L;

    private final List<Step> steps = new ArrayList<Step>();
    private final Callback callback;
    private final int accentColor;
    private final float cornerRadiusPx;
    private final boolean animationsEnabled;

    private final SpotlightScrimView scrimView;
    private final LinearLayout tooltipWrap;
    private final ArrowView topArrow;
    private final ArrowView bottomArrow;
    private final LinearLayout card;
    private final TextView titleView;
    private final TextView counterView;
    private final TextView messageView;
    private final TextView skipBtn;
    private final TextView backBtn;
    private final TextView nextBtn;

    private final Rect tmpRect = new Rect();
    private final RectF curSpot = new RectF();
    private final RectF startSpot = new RectF();
    private final RectF targetSpot = new RectF();

    private int currentIndex = 0;
    private boolean dismissed = false;
    private boolean arrowOnTop = true;
    private ValueAnimator moveAnimator = null;
    private ValueAnimator pulseAnimator = null;
    private Runnable onLayoutReadyRunnable = null;

    CoachMarkOverlay(Context ctx, List<Step> stepList, int accentColor, float cornerRadiusPx, Callback callback) {
        super(ctx);
        this.accentColor = accentColor;
        this.cornerRadiusPx = cornerRadiusPx;
        this.callback = callback;
        this.animationsEnabled = shouldAnimate(ctx);
        if (stepList != null) {
            for (int i = 0; i < stepList.size(); i++) {
                Step s = stepList.get(i);
                if (s != null && s.target != null) {
                    steps.add(s);
                }
            }
        }

        setClickable(true);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClipChildren(false);
        setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            setElevation(ModxTheme.dp(ctx, 40f));
        }

        scrimView = new SpotlightScrimView(ctx);
        scrimView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(scrimView);

        tooltipWrap = new LinearLayout(ctx);
        tooltipWrap.setOrientation(LinearLayout.VERTICAL);
        tooltipWrap.setClipChildren(false);
        tooltipWrap.setClipToPadding(false);
        tooltipWrap.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        topArrow = new ArrowView(ctx, true, ModxTheme.CARD, ModxTheme.LINE_STRONG);
        topArrow.setLayoutParams(new LinearLayout.LayoutParams(
                ModxTheme.dp(ctx, ARROW_W_DP), ModxTheme.dp(ctx, ARROW_H_DP)));

        bottomArrow = new ArrowView(ctx, false, ModxTheme.CARD, ModxTheme.LINE_STRONG);
        bottomArrow.setLayoutParams(new LinearLayout.LayoutParams(
                ModxTheme.dp(ctx, ARROW_W_DP), ModxTheme.dp(ctx, ARROW_H_DP)));

        card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        int padH = ModxTheme.dp(ctx, 12f);
        int padV = ModxTheme.dp(ctx, 10f);
        card.setPadding(padH, padV, padH, padV);
        card.setBackground(ModxTheme.roundRect(ctx, ModxTheme.CARD, ModxTheme.LINE_STRONG, 1f, CARD_CORNER_DP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            card.setElevation(ModxTheme.dp(ctx, 12f));
        }

        // Title + step counter row
        LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        titleView = new TextView(ctx);
        titleView.setTextColor(ModxTheme.FG);
        titleView.setTypeface(ModxTheme.FONT_SEMIBOLD);
        titleView.setTextSize(13.5f);
        titleView.setIncludeFontPadding(false);
        titleView.setSingleLine(true);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        counterView = new TextView(ctx);
        counterView.setTextColor(accentColor);
        counterView.setTypeface(ModxTheme.FONT_MEDIUM);
        counterView.setTextSize(11f);
        counterView.setIncludeFontPadding(false);
        int cPadH = ModxTheme.dp(ctx, 6f);
        int cPadV = ModxTheme.dp(ctx, 2f);
        counterView.setPadding(cPadH, cPadV, cPadH, cPadV);
        counterView.setBackground(ModxTheme.roundRect(
                ctx, ModxTheme.accentSoft(accentColor), ModxTheme.accentLine(accentColor), 1f, ModxTheme.RADIUS_DP));

        headerRow.addView(titleView);
        headerRow.addView(counterView);
        card.addView(headerRow);

        // Message body
        messageView = new TextView(ctx);
        messageView.setTextColor(ModxTheme.MUTED);
        messageView.setTypeface(ModxTheme.FONT_REGULAR);
        messageView.setTextSize(12f);
        messageView.setLineSpacing(ModxTheme.dpf(ctx, 2f), 1f);
        messageView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        msgLp.setMargins(0, ModxTheme.dp(ctx, 6f), 0, ModxTheme.dp(ctx, 10f));
        messageView.setLayoutParams(msgLp);
        card.addView(messageView);

        // Buttons row: Skip (left), Back + Next/Got it (right)
        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        int btnH = ModxTheme.dp(ctx, 32f);
        int btnPadH = ModxTheme.dp(ctx, 10f);

        skipBtn = makeActionText(ctx, "Skip", ModxTheme.SUBTLE, ModxTheme.FONT_MEDIUM, 11.5f);
        skipBtn.setPadding(ModxTheme.dp(ctx, 6f), 0, ModxTheme.dp(ctx, 8f), 0);
        skipBtn.setMinHeight(btnH);
        skipBtn.setGravity(Gravity.CENTER);
        skipBtn.setBackground(ModxTheme.withInteractiveRipple(
                ctx, ModxTheme.transparentBg(), ModxTheme.withAlpha(ModxTheme.FG, 0x16), ModxTheme.RADIUS_DP));
        skipBtn.setContentDescription("Skip tutorial");
        skipBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                finish(true);
            }
        });

        View spacer = new View(ctx);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));

        backBtn = makeActionText(ctx, "Back", ModxTheme.FG, ModxTheme.FONT_MEDIUM, 11.5f);
        backBtn.setPadding(btnPadH, 0, btnPadH, 0);
        backBtn.setMinHeight(btnH);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setBackground(ModxTheme.secondaryButtonBg(ctx));
        backBtn.setContentDescription("Previous tip");
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, btnH);
        backLp.setMargins(0, 0, ModxTheme.dp(ctx, 6f), 0);
        backBtn.setLayoutParams(backLp);
        backBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                goToStep(currentIndex - 1);
            }
        });

        nextBtn = makeActionText(ctx, "Next", ModxTheme.onAccent(accentColor), ModxTheme.FONT_SEMIBOLD, 11.5f);
        nextBtn.setPadding(ModxTheme.dp(ctx, 12f), 0, ModxTheme.dp(ctx, 12f), 0);
        nextBtn.setMinHeight(btnH);
        nextBtn.setGravity(Gravity.CENTER);
        nextBtn.setBackground(ModxTheme.primaryButtonBg(ctx, accentColor));
        nextBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, btnH));
        nextBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ModxTheme.hapticTap(v);
                if (currentIndex + 1 >= steps.size()) {
                    finish(false);
                } else {
                    goToStep(currentIndex + 1);
                }
            }
        });

        btnRow.addView(skipBtn);
        btnRow.addView(spacer);
        btnRow.addView(backBtn);
        btnRow.addView(nextBtn);
        card.addView(btnRow);

        tooltipWrap.addView(topArrow);
        tooltipWrap.addView(card);
        tooltipWrap.addView(bottomArrow);
        addView(tooltipWrap);

        setOnKeyListener(new OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                    dismiss(false);
                    return true;
                }
                return false;
            }
        });
    }

    private static TextView makeActionText(Context ctx, String text, int color,
                                           android.graphics.Typeface tf, float sizeSp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTypeface(tf);
        tv.setTextSize(sizeSp);
        tv.setIncludeFontPadding(false);
        tv.setSingleLine(true);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static boolean shouldAnimate(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                if (!ValueAnimator.areAnimatorsEnabled()) {
                    return false;
                }
            } catch (Throwable ignored) { }
        }
        try {
            float durScale = Settings.Global.getFloat(
                    ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            float transScale = Settings.Global.getFloat(
                    ctx.getContentResolver(), Settings.Global.TRANSITION_ANIMATION_SCALE, 1f);
            return durScale > 0f && transScale > 0f;
        } catch (Throwable ignored) {
            return true;
        }
    }

    void showIn(final ViewGroup host) {
        if (host == null || steps.isEmpty() || dismissed) return;
        if (getParent() instanceof ViewGroup) {
            ((ViewGroup) getParent()).removeView(this);
        }
        host.addView(this, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        if (animationsEnabled) {
            setAlpha(0f);
            animate().alpha(1f).setDuration(FADE_IN_MS)
                    .setInterpolator(new DecelerateInterpolator()).start();
        } else {
            setAlpha(1f);
        }

        onLayoutReadyRunnable = new Runnable() {
            @Override
            public void run() {
                if (dismissed || getParent() == null) return;
                applyStep(0, false);
                startPulseIfEnabled();
            }
        };
        post(onLayoutReadyRunnable);
    }

    private void goToStep(int index) {
        if (dismissed || index < 0 || index >= steps.size()) return;
        applyStep(index, animationsEnabled);
    }

    private void applyStep(int index, boolean animate) {
        if (dismissed || index < 0 || index >= steps.size()) return;
        currentIndex = index;
        Step step = steps.get(index);

        titleView.setText(step.title);
        messageView.setText(step.message);
        counterView.setText((index + 1) + "/" + steps.size());
        backBtn.setVisibility(index == 0 ? View.GONE : View.VISIBLE);
        boolean isLast = (index == steps.size() - 1);
        nextBtn.setText(isLast ? "Got it" : "Next");
        nextBtn.setContentDescription(isLast ? "Finish tutorial" : "Next tip");

        if (!computeTargetSpotlightRect(step.target, targetSpot)) {
            dismiss(false);
            return;
        }

        if (moveAnimator != null) {
            moveAnimator.cancel();
            moveAnimator = null;
        }

        if (animate && !curSpot.isEmpty()) {
            startSpot.set(curSpot);
            ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(MOVE_MS);
            va.setInterpolator(new DecelerateInterpolator(1.5f));
            va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    float f = (Float) a.getAnimatedValue();
                    curSpot.set(
                            startSpot.left + (targetSpot.left - startSpot.left) * f,
                            startSpot.top + (targetSpot.top - startSpot.top) * f,
                            startSpot.right + (targetSpot.right - startSpot.right) * f,
                            startSpot.bottom + (targetSpot.bottom - startSpot.bottom) * f);
                    scrimView.invalidate();
                    positionTooltipForSpot(curSpot, false);
                }
            });
            moveAnimator = va;
            va.start();

            tooltipWrap.animate().cancel();
            tooltipWrap.setAlpha(0.35f);
            tooltipWrap.animate().alpha(1f).setDuration(180L)
                    .setInterpolator(new DecelerateInterpolator()).start();
        } else {
            curSpot.set(targetSpot);
            scrimView.invalidate();
            positionTooltipForSpot(curSpot, false);
            tooltipWrap.setAlpha(1f);
        }
    }

    private boolean computeTargetSpotlightRect(View target, RectF out) {
        if (target == null || target.getVisibility() != View.VISIBLE
                || target.getWidth() <= 0 || target.getHeight() <= 0) {
            return false;
        }
        try {
            tmpRect.set(0, 0, target.getWidth(), target.getHeight());
            offsetDescendantRectToMyCoords(target, tmpRect);
        } catch (IllegalArgumentException e) {
            // Fall back to window-relative offset if target is in a sibling subtree of menuFrame
            if (!(getParent() instanceof ViewGroup)) return false;
            try {
                ViewGroup host = (ViewGroup) getParent();
                tmpRect.set(0, 0, target.getWidth(), target.getHeight());
                host.offsetDescendantRectToMyCoords(target, tmpRect);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        float pad = ModxTheme.dpf(getContext(), SPOTLIGHT_PAD_DP);
        out.set(
                Math.max(0f, tmpRect.left - pad),
                Math.max(0f, tmpRect.top - pad),
                Math.min(getWidth(), tmpRect.right + pad),
                Math.min(getHeight(), tmpRect.bottom + pad));
        return out.width() > 0f && out.height() > 0f;
    }

    private void positionTooltipForSpot(RectF spot, boolean animateCard) {
        int hostW = getWidth();
        int hostH = getHeight();
        if (hostW <= 0 || hostH <= 0) return;

        int edgeMargin = ModxTheme.dp(getContext(), CARD_MARGIN_DP);
        int maxCardW = Math.min(ModxTheme.dp(getContext(), CARD_MAX_WIDTH_DP),
                Math.max(ModxTheme.dp(getContext(), 140f), hostW - edgeMargin * 2));

        card.getLayoutParams().width = maxCardW;
        int wSpec = MeasureSpec.makeMeasureSpec(maxCardW, MeasureSpec.EXACTLY);
        int hSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        tooltipWrap.measure(wSpec, hSpec);

        int wrapW = tooltipWrap.getMeasuredWidth();
        int wrapH = tooltipWrap.getMeasuredHeight();
        int gap = ModxTheme.dp(getContext(), 4f);

        boolean placeBelow = (hostH - spot.bottom >= wrapH + gap + edgeMargin)
                || (spot.top < wrapH + gap + edgeMargin);
        arrowOnTop = placeBelow;
        topArrow.setVisibility(placeBelow ? View.VISIBLE : View.GONE);
        bottomArrow.setVisibility(placeBelow ? View.GONE : View.VISIBLE);

        // Re-measure with exact arrow visibility
        tooltipWrap.measure(wSpec, hSpec);
        wrapW = tooltipWrap.getMeasuredWidth();
        wrapH = tooltipWrap.getMeasuredHeight();

        float targetX = Math.max(edgeMargin, Math.min(hostW - wrapW - edgeMargin, spot.right - wrapW));
        float targetY;
        if (placeBelow) {
            targetY = Math.min(hostH - wrapH - edgeMargin, spot.bottom + gap);
        } else {
            targetY = Math.max(edgeMargin, spot.top - wrapH - gap);
        }

        // Align arrow precisely to spotlight horizontal center
        int arrowW = ModxTheme.dp(getContext(), ARROW_W_DP);
        int minArrowX = ModxTheme.dp(getContext(), CARD_CORNER_DP);
        int maxArrowX = Math.max(minArrowX, wrapW - arrowW - ModxTheme.dp(getContext(), CARD_CORNER_DP));
        float desiredArrowLeft = spot.centerX() - targetX - arrowW * 0.5f;
        float clampedArrowLeft = Math.max(minArrowX, Math.min(maxArrowX, desiredArrowLeft));
        ArrowView activeArrow = placeBelow ? topArrow : bottomArrow;
        activeArrow.setTranslationX(clampedArrowLeft);

        if (animateCard && animationsEnabled) {
            tooltipWrap.animate().translationX(targetX).translationY(targetY)
                    .setDuration(MOVE_MS).setInterpolator(new DecelerateInterpolator()).start();
        } else {
            tooltipWrap.setTranslationX(targetX);
            tooltipWrap.setTranslationY(targetY);
        }
    }

    private void startPulseIfEnabled() {
        stopPulse();
        if (!animationsEnabled || dismissed) {
            scrimView.setPulseProgress(0f, false);
            return;
        }
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(PULSE_MS);
        va.setRepeatCount(ValueAnimator.INFINITE);
        va.setInterpolator(new DecelerateInterpolator(1.2f));
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                scrimView.setPulseProgress((Float) a.getAnimatedValue(), true);
            }
        });
        pulseAnimator = va;
        va.start();
    }

    private void stopPulse() {
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
    }

    private void finish(boolean skipped) {
        if (dismissed) return;
        Callback cb = callback;
        dismiss(animationsEnabled);
        if (cb != null) {
            cb.onCompleted(skipped);
        }
    }

    void dismiss(boolean animate) {
        if (dismissed) return;
        dismissed = true;
        if (onLayoutReadyRunnable != null) {
            removeCallbacks(onLayoutReadyRunnable);
            onLayoutReadyRunnable = null;
        }
        stopPulse();
        if (moveAnimator != null) {
            moveAnimator.cancel();
            moveAnimator = null;
        }
        tooltipWrap.animate().cancel();
        animate().cancel();

        if (animate && animationsEnabled && getParent() instanceof ViewGroup) {
            final View self = this;
            animate().alpha(0f).setDuration(FADE_OUT_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            detachSelf(self);
                        }
                    }).start();
        } else {
            detachSelf(this);
        }
    }

    private static void detachSelf(View v) {
        if (v != null && v.getParent() instanceof ViewGroup) {
            ((ViewGroup) v.getParent()).removeView(v);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopPulse();
        if (moveAnimator != null) {
            moveAnimator.cancel();
            moveAnimator = null;
        }
        if (onLayoutReadyRunnable != null) {
            removeCallbacks(onLayoutReadyRunnable);
            onLayoutReadyRunnable = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Consume touches inside menu bounds during tour; game touches outside menuFrame pass through.
        return true;
    }

    private final class SpotlightScrimView extends View {
        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path scrimPath = new Path();
        private final RectF outerRect = new RectF();
        private final RectF pulseRect = new RectF();
        private float pulseProgress = 0f;
        private boolean pulseActive = false;

        SpotlightScrimView(Context ctx) {
            super(ctx);
            scrimPaint.setColor(SCRIM_COLOR);
            scrimPaint.setStyle(Paint.Style.FILL);
            scrimPath.setFillType(Path.FillType.EVEN_ODD);

            ringPaint.setColor(accentColor);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(ModxTheme.dpf(ctx, 1.5f));

            pulsePaint.setColor(accentColor);
            pulsePaint.setStyle(Paint.Style.STROKE);
            pulsePaint.setStrokeWidth(ModxTheme.dpf(ctx, 2f));
        }

        void setPulseProgress(float p, boolean active) {
            this.pulseProgress = p;
            this.pulseActive = active;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            outerRect.set(0f, 0f, w, h);
            scrimPath.reset();
            scrimPath.addRoundRect(outerRect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
            float spotRadius = ModxTheme.dpf(getContext(), SPOTLIGHT_RADIUS_DP);
            if (!curSpot.isEmpty()) {
                scrimPath.addRoundRect(curSpot, spotRadius, spotRadius, Path.Direction.CW);
            }
            canvas.drawPath(scrimPath, scrimPaint);

            if (!curSpot.isEmpty()) {
                canvas.drawRoundRect(curSpot, spotRadius, spotRadius, ringPaint);
                if (pulseActive) {
                    float expand = ModxTheme.dpf(getContext(), PULSE_EXPAND_DP) * pulseProgress;
                    int alpha = Math.round((1f - pulseProgress) * 180f);
                    if (alpha > 0) {
                        pulseRect.set(
                                curSpot.left - expand,
                                curSpot.top - expand,
                                curSpot.right + expand,
                                curSpot.bottom + expand);
                        pulsePaint.setAlpha(alpha);
                        canvas.drawRoundRect(pulseRect, spotRadius + expand * 0.6f, spotRadius + expand * 0.6f, pulsePaint);
                    }
                }
            }
        }
    }

    private static final class ArrowView extends View {
        private final boolean pointsUp;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        ArrowView(Context ctx, boolean pointsUp, int fillColor, int strokeColor) {
            super(ctx);
            this.pointsUp = pointsUp;
            fillPaint.setColor(fillColor);
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setColor(strokeColor);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(Math.max(1f, ModxTheme.dpf(ctx, 1f)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            path.reset();
            if (pointsUp) {
                path.moveTo(0f, h);
                path.lineTo(w * 0.5f, 0f);
                path.lineTo(w, h);
            } else {
                path.moveTo(0f, 0f);
                path.lineTo(w * 0.5f, h);
                path.lineTo(w, 0f);
            }
            path.close();
            canvas.drawPath(path, fillPaint);
            // Draw diagonal edges only so seam against card stays seamless
            canvas.drawLine(0f, pointsUp ? h : 0f, w * 0.5f, pointsUp ? 0f : h, strokePaint);
            canvas.drawLine(w * 0.5f, pointsUp ? 0f : h, w, pointsUp ? h : 0f, strokePaint);
        }
    }

    // =========================================================================
    // Accessible quick label bubble (for long-press / tap hints without PopupWindow leaks)
    // =========================================================================
    private static View activeQuickBubble = null;
    private static Runnable activeQuickDismiss = null;

    static void dismissQuickTooltip() {
        if (activeQuickBubble != null) {
            if (activeQuickDismiss != null) {
                activeQuickBubble.removeCallbacks(activeQuickDismiss);
                activeQuickDismiss = null;
            }
            activeQuickBubble.animate().cancel();
            detachSelf(activeQuickBubble);
            activeQuickBubble = null;
        }
    }

    static void showQuickTooltip(final ViewGroup host, View anchor, String label, int accentColor) {
        if (host == null || anchor == null || label == null || label.isEmpty()) return;
        dismissQuickTooltip();

        Context ctx = host.getContext();
        final TextView bubble = new TextView(ctx);
        bubble.setText(label);
        bubble.setTextColor(ModxTheme.FG);
        bubble.setTypeface(ModxTheme.FONT_MEDIUM);
        bubble.setTextSize(11f);
        bubble.setSingleLine(true);
        bubble.setIncludeFontPadding(false);
        bubble.setClickable(false);
        bubble.setFocusable(false);
        bubble.setPadding(ModxTheme.dp(ctx, 8f), ModxTheme.dp(ctx, 4f),
                ModxTheme.dp(ctx, 8f), ModxTheme.dp(ctx, 4f));
        bubble.setBackground(ModxTheme.pillBadgeBg(
                ctx, ModxTheme.CARD, ModxTheme.accentLine(accentColor)));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            bubble.setElevation(ModxTheme.dp(ctx, 18f));
        }

        Rect r = new Rect(0, 0, anchor.getWidth(), anchor.getHeight());
        try {
            host.offsetDescendantRectToMyCoords(anchor, r);
        } catch (IllegalArgumentException e) {
            return;
        }

        int wSpec = MeasureSpec.makeMeasureSpec(Math.max(1, host.getWidth() - ModxTheme.dp(ctx, 12f)), MeasureSpec.AT_MOST);
        int hSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        bubble.measure(wSpec, hSpec);
        int bw = bubble.getMeasuredWidth();
        int bh = bubble.getMeasuredHeight();
        int margin = ModxTheme.dp(ctx, 6f);

        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Math.max(margin, Math.min(host.getWidth() - bw - margin, r.centerX() - bw / 2));
        lp.topMargin = Math.min(host.getHeight() - bh - margin, r.bottom + ModxTheme.dp(ctx, 4f));
        bubble.setLayoutParams(lp);
        bubble.setAlpha(0f);

        host.addView(bubble);
        activeQuickBubble = bubble;

        final boolean anim = shouldAnimate(ctx);
        if (anim) {
            bubble.animate().alpha(1f).setDuration(120L).start();
        } else {
            bubble.setAlpha(1f);
        }

        Runnable dismissRun = new Runnable() {
            @Override
            public void run() {
                if (activeQuickBubble != bubble) return;
                activeQuickDismiss = null;
                if (anim) {
                    bubble.animate().alpha(0f).setDuration(160L).setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            if (activeQuickBubble == bubble) {
                                activeQuickBubble = null;
                            }
                            detachSelf(bubble);
                        }
                    }).start();
                } else {
                    activeQuickBubble = null;
                    detachSelf(bubble);
                }
            }
        };
        activeQuickDismiss = dismissRun;
        bubble.postDelayed(dismissRun, 1600L);
    }
}
