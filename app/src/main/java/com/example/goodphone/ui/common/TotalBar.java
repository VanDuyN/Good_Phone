package com.example.goodphone.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A total with its button beside it, or below it when large text leaves too little room. */
public class TotalBar extends LinearLayout {
    public TotalBar(@NonNull Context context, @Nullable AttributeSet attributes) {
        super(context, attributes);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int room = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
        arrange(neededWidth() > room);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private int neededWidth() {
        int free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        int needed = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            child.measure(free, free);
            needed += child.getMeasuredWidth();
        }
        return needed;
    }

    /** The first child takes the spare width of a row; stacked, each child has a row. */
    private void arrange(boolean stacked) {
        setOrientation(stacked ? VERTICAL : HORIZONTAL);
        for (int i = 0; i < getChildCount(); i++) {
            LayoutParams params = (LayoutParams) getChildAt(i).getLayoutParams();
            boolean fillsRow = !stacked && i == 0;
            params.weight = fillsRow ? 1 : 0;
            params.width = stacked ? LayoutParams.MATCH_PARENT
                    : fillsRow ? 0 : LayoutParams.WRAP_CONTENT;
        }
    }
}
