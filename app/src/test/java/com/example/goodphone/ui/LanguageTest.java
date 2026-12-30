package com.example.goodphone.ui;

import static org.junit.Assert.assertEquals;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.LocaleList;

import androidx.test.core.app.ApplicationProvider;

import com.example.goodphone.R;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Which language the screens are in, for the languages the user has put in order. */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class)
public class LanguageTest {
    @Test
    public void vietnameseAlone() {
        assertEquals("Hủy đơn", cancelOrderIn("vi"));
        assertEquals("Hủy đơn", cancelOrderIn("vi-VN"));
    }

    @Test
    public void englishAlone() {
        assertEquals("Cancel order", cancelOrderIn("en-US"));
    }

    @Test
    public void vietnameseBeforeEnglish() {
        assertEquals("Hủy đơn", cancelOrderIn("vi,en"));
        assertEquals("Hủy đơn", cancelOrderIn("vi-VN,en-US"));
    }

    @Test
    public void englishBeforeVietnamese() {
        assertEquals("Cancel order", cancelOrderIn("en-US,vi-VN"));
    }

    /**
     * The unnamed resources are the English ones, so the Vietnamese ones are named as such. They
     * have to be: when both languages are set, Android 15 may take English over unnamed ones.
     * Robolectric looks at the first language only, so it cannot show that by itself.
     */
    @Test
    public void anotherLanguageGetsEnglish() {
        assertEquals("Cancel order", cancelOrderIn("fr-FR"));
    }

    private static String cancelOrderIn(String languages) {
        return in(languages).getString(R.string.order_cancel);
    }

    private static Context in(String languages) {
        Context app = ApplicationProvider.getApplicationContext();
        Configuration configuration = new Configuration(app.getResources().getConfiguration());
        configuration.setLocales(LocaleList.forLanguageTags(languages));
        return app.createConfigurationContext(configuration);
    }
}
