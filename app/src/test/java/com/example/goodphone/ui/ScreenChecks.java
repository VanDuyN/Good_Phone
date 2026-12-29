package com.example.goodphone.ui;

import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/** What a person would call broken when looking at a screen: text or controls that are cut off. */
final class ScreenChecks {
    private ScreenChecks() {
    }

    /** One line per piece of text or control that is partly outside its parent. */
    static List<String> cutOff(@NonNull View root) {
        List<String> found = new ArrayList<>();
        collect(root, found);
        return found;
    }

    @Nullable
    static TextView textView(@NonNull View root, @NonNull String text) {
        if (root instanceof TextView && root.isShown()
                && text.contentEquals(((TextView) root).getText())) {
            return (TextView) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = textView(group.getChildAt(i), text);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private static void collect(View view, List<String> found) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        boolean hasText = view instanceof TextView && ((TextView) view).length() > 0;
        if (hasText || view.isClickable()) {
            String problem = hasText ? cutText((TextView) view) : null;
            if (problem == null) {
                problem = outside(view);
            }
            if (problem != null) {
                found.add(name(view) + ": " + problem);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collect(group.getChildAt(i), found);
            }
        }
    }

    @Nullable
    private static String cutText(TextView view) {
        Layout layout = view.getLayout();
        if (layout == null || view instanceof EditText || view.getEllipsize() != null) {
            return null;
        }
        int lines = Math.min(layout.getLineCount(), view.getMaxLines());
        if (lines < layout.getLineCount()) {
            return "shows " + lines + " of " + layout.getLineCount() + " lines";
        }
        // Accents and descenders have spare room in the line, so a sliver is not visible.
        int room = view.getHeight() - view.getCompoundPaddingTop()
                - view.getCompoundPaddingBottom();
        int needed = layout.getHeight();
        return needed - room > needed / 6 ? "text needs " + needed + "px, has " + room : null;
    }

    /** Walks up while the view must fit; a scrolling parent may show part of it. */
    @Nullable
    private static String outside(View view) {
        int slack = Math.round(2 * view.getResources().getDisplayMetrics().density);
        int left = 0;
        int top = 0;
        boolean across = true;
        boolean down = true;
        View current = view;
        while (current.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) current.getParent();
            left += current.getLeft() - parent.getScrollX();
            top += current.getTop() - parent.getScrollY();
            across &= !scrolls(parent, true);
            down &= !scrolls(parent, false);
            if (across && (left < -slack
                    || left + view.getWidth() > parent.getWidth() + slack)) {
                return "x " + left + ".." + (left + view.getWidth()) + " in " + parent.getWidth();
            }
            if (down && (top < -slack
                    || top + view.getHeight() > parent.getHeight() + slack)) {
                return "y " + top + ".." + (top + view.getHeight()) + " in " + parent.getHeight();
            }
            current = parent;
        }
        return null;
    }

    private static boolean scrolls(View parent, boolean across) {
        return across
                ? parent.canScrollHorizontally(1) || parent.canScrollHorizontally(-1)
                : parent.canScrollVertically(1) || parent.canScrollVertically(-1);
    }

    private static String name(View view) {
        String id = view.getId() == View.NO_ID ? view.getClass().getSimpleName()
                : view.getResources().getResourceEntryName(view.getId());
        return view instanceof TextView ? id + " \"" + ((TextView) view).getText() + "\"" : id;
    }
}
