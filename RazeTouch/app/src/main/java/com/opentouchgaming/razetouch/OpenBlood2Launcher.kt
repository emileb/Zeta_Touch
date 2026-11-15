package com.opentouchgaming.razetouch

import android.app.Activity
import androidx.core.util.Pair
import com.opentouchgaming.androidcore.AppInfo
import com.opentouchgaming.androidcore.DebugLog
import com.opentouchgaming.androidcore.GameEngine
import com.opentouchgaming.androidcore.SubGame
import com.opentouchgaming.androidcore.Utils
import com.opentouchgaming.androidcore.common.GameLauncherInterface
import java.io.File

// Blood II: The Chosen (OpenBlood2, LithTech rebuild).
class OpenBlood2Launcher : GameLauncherInterface
{
    private val log = DebugLog(DebugLog.Module.CONTROLS, "OpenBlood2Launcher")

    val SUB_DIR = "BLOOD2"

    val WEAPON_WHEEL_NBR = 10

    override fun updateSubGames(engine: GameEngine, availableSubGames: ArrayList<SubGame>)
    {
        log.log(DebugLog.Level.D, "updateSubGames")

        availableSubGames.clear()

        File(runDirectory).mkdirs()

        SubGame.addGame(availableSubGames, runDirectory, secondaryDirectory, "$SUB_DIR.", "", 0, WEAPON_WHEEL_NBR,
                arrayOf("BLOOD2.REZ"), R.drawable.openblood2, "Blood II: The Chosen",
                "Copy your Blood II folder contents (BLOOD2.REZ, ...) to:", "Put your Blood II files here.txt")

        // The expansion is installed into the same folder as the base game.
        SubGame.addGame(availableSubGames, runDirectory, secondaryDirectory, "$SUB_DIR.nightmares", "", 0, WEAPON_WHEEL_NBR,
                arrayOf("BLOOD2.REZ", "BLOOD2NM.REZ"), R.drawable.openblood2, "The Nightmare Levels",
                "Copy Blood II with The Nightmare Levels (BLOOD2NM.REZ) to:", "Put your Blood II files here.txt")
                .setExtraArgs("--nightmares")

        SubGame.addGame(availableSubGames, runDirectory, secondaryDirectory, "$SUB_DIR.demo", "demo", 0, WEAPON_WHEEL_NBR,
                arrayOf("demo/B2DEMO.REZ"), R.drawable.openblood2, "Blood II demo",
                "Copy the 1998 Blood II demo (B2DEMO.REZ, ...) to:", "Put the Blood II demo files here.txt")
                .setExtraArgs("--demo")

        for (game in availableSubGames)
        {
            if (game.name != null && game.rootPath != null)
            {
                game.load(AppInfo.getContext())
            }
        }
    }

    override fun getRunDirectory(): String
    {
        return AppInfo.getAppDirectory() + "/$SUB_DIR"
    }

    override fun getSecondaryDirectory(): String?
    {
        val secFolder = AppInfo.getAppSecDirectory()

        return if (secFolder != null) "$secFolder/$SUB_DIR" else null
    }

    override fun getQuickCommandsDirectory(subGame: SubGame): Pair<String, String>
    {
        val commonPath = AppInfo.getUserFiles() + "/QC"
        val modPath = "$commonPath/$SUB_DIR"
        return Pair(commonPath, modPath)
    }

    override fun getArgs(engine: GameEngine, subGame: SubGame): String
    {
        // Absolute: SAFFAL matches SAF-backed storage by literal path prefix.
        return if (subGame.rootPath != null) " --data-dir " + Utils.quoteString(subGame.fullPath) else ""
    }

    override fun checkForDownloads(activity: Activity, engine: GameEngine, subGame: SubGame): Boolean
    {
        return false
    }
}
