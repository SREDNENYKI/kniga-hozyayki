package ru.kniga.hozyayki.ui.widget;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageView;

/**
 * Картинка блюда, обрезанная так, чтобы еда (она внизу фото) всегда была видна.
 * focusY: 0 — показывать верх, 1 — низ. zoom > 1 — приблизить (для маленьких миниатюр).
 */
public class DishImageView extends AppCompatImageView {
    private float focusY = 1f;
    private float zoom = 1f;

    public DishImageView(Context c) { super(c); init(); }
    public DishImageView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        setScaleType(ScaleType.MATRIX);
    }

    public void setFocus(float focusY, float zoom) {
        this.focusY = focusY;
        this.zoom = zoom;
        apply();
    }

    @Override
    public void setImageDrawable(Drawable d) {
        super.setImageDrawable(d);
        apply();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        apply();
    }

    private void apply() {
        Drawable d = getDrawable();
        int vw = getWidth(), vh = getHeight();
        if (d == null || vw == 0 || vh == 0 || d.getIntrinsicWidth() <= 0) return;
        float dw = d.getIntrinsicWidth(), dh = d.getIntrinsicHeight();
        float s = Math.max(vw / dw, vh / dh) * (zoom <= 0 ? 1f : zoom);
        Matrix m = new Matrix();
        m.setScale(s, s);
        m.postTranslate((vw - dw * s) / 2f, (vh - dh * s) * focusY);
        setImageMatrix(m);
    }
}
