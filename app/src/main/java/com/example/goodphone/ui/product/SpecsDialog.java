package com.example.goodphone.ui.product;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.ui.common.Dialogs;

/** The full specification table. */
final class SpecsDialog {
    private SpecsDialog() {
    }

    static void show(@NonNull Context context, @NonNull ProductSpecs specs) {
        Dialog dialog = Dialogs.create(context, R.layout.dialog_tskthuat);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
        }
        set(dialog, R.id.tv_Screen_Size_T, specs.screenSize);
        set(dialog, R.id.tv_Screen_Technology_T, specs.screenTechnology);
        set(dialog, R.id.tv_Screen_Feature_T, specs.screenFeature);
        set(dialog, R.id.tv_Rear_Camera_T, specs.rearCamera);
        set(dialog, R.id.tv_Rear_Video_T, specs.rearVideo);
        set(dialog, R.id.tv_Front_Camera_T, specs.frontCamera);
        set(dialog, R.id.tv_Font_Video_T, specs.frontVideo);
        set(dialog, R.id.tv_Chipset_T, specs.chipset);
        set(dialog, R.id.tv_Ram_T, specs.ram);
        set(dialog, R.id.tv_Rom_T, specs.rom);
        set(dialog, R.id.tv_Pin_T, specs.battery);
        set(dialog, R.id.tv_Charging_T, specs.charger);
        set(dialog, R.id.tv_Operating_System_T, specs.operatingSystem);
        set(dialog, R.id.tv_Network_T, specs.network);
        set(dialog, R.id.tv_Wifi_T, specs.wifi);
        set(dialog, R.id.tv_Bluetooth_T, specs.bluetooth);
        set(dialog, R.id.tv_GPS_T, specs.gps);
        set(dialog, R.id.tv_Waterproof_T, specs.waterproof);
        set(dialog, R.id.tv_Sound, specs.audio);
        dialog.findViewById(R.id.btn_Close).setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }

    private static void set(Dialog dialog, @IdRes int id, String value) {
        ((TextView) dialog.findViewById(id)).setText(orDash(value));
    }

    static String orDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }
}
