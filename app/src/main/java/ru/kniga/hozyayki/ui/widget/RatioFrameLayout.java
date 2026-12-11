package ru.kniga.hozyayki.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/** Контейнер, у которого высота = ширина × 1.43 (карточки рецептов 3:4.3). */
public class RatioFrameLayout extends FrameLayout {
    private static final float RATIO = 1.43f;

    public RatioFrameLayout(Context c) { super(c); }
    public RatioFrameLayout(Context c, AttributeSet a) { super(c, a); }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec((int) (w * RATIO), MeasureSpec.EXACTLY));
    }
}
