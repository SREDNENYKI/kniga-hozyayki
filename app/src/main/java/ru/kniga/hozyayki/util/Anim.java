package ru.kniga.hozyayki.util;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

/** Анимации: нажатие с пружиной, «поп», счётчик цифр, появление. */
public final class Anim {
    private Anim() {}

    /** При нажатии элемент чуть сжимается, при отпускании пружинит обратно. */
    @SuppressLint("ClickableViewAccessibility")
    public static void pressable(View v) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.animate().cancel();
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(110).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().cancel();
                    spring(view, 1f);
                    break;
            }
            return false; // клик обрабатывается дальше как обычно
        });
    }

    public static void spring(View v, float to) {
        SpringForce f = new SpringForce(to)
                .setStiffness(SpringForce.STIFFNESS_MEDIUM)
                .setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
        new SpringAnimation(v, DynamicAnimation.SCALE_X).setSpring(f).start();
        new SpringAnimation(v, DynamicAnimation.SCALE_Y).setSpring(f).start();
    }

    /** Галочка, сердечко: резко уменьшить и отпустить пружиной. */
    public static void pop(View v) {
        v.setScaleX(0.6f);
        v.setScaleY(0.6f);
        spring(v, 1f);
    }

    /** Цифра «набегает» от 0 до значения. */
    public static void countUp(TextView t, int to) {
        ValueAnimator a = ValueAnimator.ofInt(0, to);
        a.setDuration(700);
        a.setInterpolator(new DecelerateInterpolator(2f));
        a.addUpdateListener(x -> t.setText(String.valueOf(x.getAnimatedValue())));
        a.start();
    }

    /** Плавное появление снизу с задержкой (для каскада). */
    public static void rise(View v, long delay) {
        v.setAlpha(0f);
        v.setTranslationY(v.getResources().getDisplayMetrics().density * 24);
        v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(520)
                .setInterpolator(new DecelerateInterpolator(2.2f)).start();
    }

    /** Уезжает вправо и исчезает, потом выполняется действие (удаление строки). */
    public static void swipeOut(View v, Runnable end) {
        v.animate().translationX(v.getWidth() * 0.3f).alpha(0f).setDuration(260).withEndAction(end).start();
    }
}
