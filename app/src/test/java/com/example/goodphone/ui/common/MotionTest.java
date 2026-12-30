package com.example.goodphone.ui.common;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;

import com.example.goodphone.R;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;
import org.robolectric.util.ReflectionHelpers.ClassParameter;

import java.util.concurrent.TimeUnit;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MotionTest {
    private Activity screen;
    private View view;

    @Before
    public void showAView() {
        screen = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout parent = new FrameLayout(screen);
        view = new View(screen);
        parent.addView(view);
        screen.setContentView(parent);
        looper().idle();
    }

    @After
    public void turnAnimationsBackOn() {
        scaleAnimations(1f);
    }

    @Test
    public void withAnimationsOffEverythingIsAtItsEndAtOnce() {
        scaleAnimations(0f);
        assertFalse(Motion.isOn(screen));

        view.setVisibility(View.GONE);
        Motion.reveal(view);
        assertEquals(View.VISIBLE, view.getVisibility());
        assertAtRest();
        Motion.pop(view);
        Motion.showPhoto(view);
        assertAtRest();
        Motion.glow(view, R.color.brand_soft);
        assertNull(view.getBackground());
        Motion.dismiss(view);
        assertEquals(View.GONE, view.getVisibility());
    }

    @Test
    public void withAnimationsOnEverythingComesToRest() {
        assertTrue(Motion.isOn(screen));
        view.setVisibility(View.GONE);
        Motion.reveal(view);
        assertEquals(0f, view.getAlpha(), 0f);
        Motion.glow(view, R.color.brand_soft);
        assertNotNull(view.getBackground());
        finish();
        assertAtRest();
        assertNull(view.getBackground());

        Motion.pop(view);
        assertEquals(0.96f, view.getScaleX(), 0.001f);
        finish();
        assertAtRest();
    }

    @Test
    public void contentThatIsAlreadyThereDoesNotFade() {
        Motion.reveal(view);
        assertAtRest();
    }

    @Test
    public void aViewShownAgainWhileItLeavesStays() {
        Motion.dismiss(view);
        assertEquals("still leaving", View.VISIBLE, view.getVisibility());
        Motion.settle(view);
        finish();
        assertEquals(View.VISIBLE, view.getVisibility());
        assertAtRest();

        Motion.dismiss(view);
        finish();
        assertEquals(View.GONE, view.getVisibility());
        assertAtRest();
    }

    private void assertAtRest() {
        assertEquals(1f, view.getAlpha(), 0f);
        assertEquals(1f, view.getScaleX(), 0f);
        assertEquals(1f, view.getScaleY(), 0f);
    }

    private static void scaleAnimations(float scale) {
        ReflectionHelpers.callStaticMethod(ValueAnimator.class, "setDurationScale",
                ClassParameter.from(float.class, scale));
    }

    private static void finish() {
        looper().idleFor(1, TimeUnit.SECONDS);
    }

    private static ShadowLooper looper() {
        return Shadows.shadowOf(Looper.getMainLooper());
    }
}
