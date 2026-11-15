package com.opentouchgaming.razetouch.engineoptions

import android.app.Activity
import android.app.Dialog
import android.view.ViewGroup
import androidx.arch.core.util.Function
import com.opentouchgaming.androidcore.AppInfo
import com.opentouchgaming.androidcore.EngineOptionsInterface
import com.opentouchgaming.androidcore.EngineOptionsInterface.MultiplayerCallback
import com.opentouchgaming.androidcore.EngineOptionsInterface.RunInfo
import com.opentouchgaming.androidcore.GameEngine
import com.opentouchgaming.androidcore.ui.widgets.DeleteDataWidget
import com.opentouchgaming.androidcore.ui.widgets.GamepadConfigWidget
import com.opentouchgaming.razetouch.R
import com.opentouchgaming.razetouch.databinding.DialogOptionsOpenblood2Binding

class EngineOptionsOpenBlood2 : EngineOptionsInterface
{
    lateinit var binding: DialogOptionsOpenblood2Binding

    lateinit var dialog: Dialog

    val GAMEPAD_CONFIG_KEY = "openblood2_gamepad_config"

    override fun showDialog(activity: Activity, engine: GameEngine, version: Int, update: Function<Int, Void>?)
    {
        binding = DialogOptionsOpenblood2Binding.inflate(activity.layoutInflater)

        dialog = Dialog(activity, R.style.DialogEngineSettings)
        dialog.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        dialog.setTitle("Blood II options")
        dialog.setContentView(binding.root)
        dialog.setCanceledOnTouchOutside(true)
        dialog.setCancelable(true)

        GamepadConfigWidget(activity, binding.gamepadConfigSpinner.root, GAMEPAD_CONFIG_KEY)

        // The engine keeps preferences.cfg, controls.cfg, saves/ and logs/ in user_files/openblood2.
        DeleteDataWidget(
            activity, binding.deleteDataButton.root,
            "Delete all Blood II settings files?", arrayOf("/openblood2/"), arrayOf(".cfg"),
            "Delete all Blood II save games?", arrayOf("/openblood2/saves/"), arrayOf("")
        )

        dialog.show()
    }

    override fun getRunInfo(version: Int): RunInfo
    {
        val info = RunInfo()

        // Vulkan (SDL_GPU): touch controls draw on their own GLES surface view on top.
        info.glesVersion = 4
        info.touchSurfaceview = true

        // SDL3 engine: the app3000 SDL activity.
        info.sdlVersion = 3

        // Must be non-null: it is concatenated into the command line.
        info.args = " "

        info.gamepadConfig = GamepadConfigWidget.fetchValue(AppInfo.getContext(), GAMEPAD_CONFIG_KEY)

        return info
    }

    override fun hasMultiplayer(): Boolean
    {
        return false
    }

    override fun launchMultiplayer(ac: Activity, engine: GameEngine, version: Int, mainArgs: String, callback: MultiplayerCallback)
    {
    }
}
