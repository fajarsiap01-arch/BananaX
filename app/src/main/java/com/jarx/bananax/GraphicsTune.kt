package com.jarx.bananax

import android.content.Context

object GraphicsTune {
    fun applyLowEnd(ctx: Context): String {
        val cmds = listOf(
            "settings put global low_power 1",
            "settings put system screen_brightness_mode 0",
            "settings put global window_animation_scale 0.5",
            "settings put global transition_animation_scale 0.5",
            "settings put global animator_duration_scale 0.5",
            "settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax",
            "settings put global angle_gl_driver_selection_values system",
            "settings put global game_driver_all_apps 0",
            "setprop debug.hwui.renderer opengl",
            "setprop debug.egl.hw 1",
            "setprop debug.sf.hw 1"
        )
        val sb = StringBuilder()
        for (c in cmds) {
            sb.append(ShizukuManager.execShell(c)).append("\n")
        }
        return "Grafik low-end + ANGLE system applied"
    }
}