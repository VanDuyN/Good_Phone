package com.example.goodphone.ui.product;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.databinding.DialogSpecsBinding;
import com.example.goodphone.ui.common.Dialogs;

/** The full specification table. */
final class SpecsDialog {
    private SpecsDialog() {
    }

    static void show(@NonNull Context context, @NonNull ProductSpecs specs) {
        Dialog dialog = Dialogs.create(context);
        DialogSpecsBinding views = Dialogs.setContent(dialog, DialogSpecsBinding::inflate);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
        }
        set(views.tvScreenSizeT, specs.screenSize);
        set(views.tvScreenTechnologyT, specs.screenTechnology);
        set(views.tvScreenFeatureT, specs.screenFeature);
        set(views.tvRearCameraT, specs.rearCamera);
        set(views.tvRearVideoT, specs.rearVideo);
        set(views.tvFrontCameraT, specs.frontCamera);
        set(views.tvFontVideoT, specs.frontVideo);
        set(views.tvChipsetT, specs.chipset);
        set(views.tvRamT, specs.ram);
        set(views.tvRomT, specs.rom);
        set(views.tvPinT, specs.battery);
        set(views.tvChargingT, specs.charger);
        set(views.tvOperatingSystemT, specs.operatingSystem);
        set(views.tvNetworkT, specs.network);
        set(views.tvWifiT, specs.wifi);
        set(views.tvBluetoothT, specs.bluetooth);
        set(views.tvGPST, specs.gps);
        set(views.tvWaterproofT, specs.waterproof);
        set(views.tvSound, specs.audio);
        views.btnClose.setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }

    private static void set(TextView view, String value) {
        view.setText(orDash(value));
    }

    static String orDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }
}
