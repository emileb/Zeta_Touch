package com.opentouchgaming.razetouch;

import static com.opentouchgaming.androidcore.DebugLog.Level.D;

import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.core.util.Pair;

import com.opentouchgaming.androidcore.AppInfo;
import com.opentouchgaming.androidcore.DebugLog;
import com.opentouchgaming.androidcore.EngineOptionsInterface;
import com.opentouchgaming.androidcore.GameEngine;
import com.opentouchgaming.androidcore.ServerAPI;
import com.opentouchgaming.androidcore.Utils;
import com.opentouchgaming.androidcore.common.LaunchIntent;
import com.opentouchgaming.androidcore.common.MainFragment;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsOpenBlood2;

import java.io.File;


public class LauncherFragment extends MainFragment
{
    static DebugLog log;

    static
    {
        log = new DebugLog(DebugLog.Module.GAMEFRAGMENT, "LauncherFragment");
    }

    DukeLauncher dukeLauncher;
    SwLauncher swLauncher;
    BloodLauncher bloodLauncher;
    RedneckLauncher redneckLauncher;
    NamLauncher namLauncher;
    Ww2giLauncher ww2giLauncher;
    PowerslaveLauncher powerslaveLauncher;
    IonFuryLauncher ionfuryLauncher;
    EDuke32Launcher edukeLauncher;
    AWOLLauncher awolLauncher;
    AMCLauncher amcLauncher;
    NBloodLauncher nbloodLauncher;
    RedNukemLauncher rednukemLauncher;
    OpenBlood2Launcher openBlood2Launcher;

    public LauncherFragment()
    {
        super();
        log.log(D, "New instant created!");
        noLicCheck = true;
    }


    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        dukeLauncher = new DukeLauncher();
        swLauncher = new SwLauncher();
        bloodLauncher = new BloodLauncher();
        redneckLauncher = new RedneckLauncher();
        namLauncher = new NamLauncher();
        ww2giLauncher = new Ww2giLauncher();
        powerslaveLauncher = new PowerslaveLauncher();
        ionfuryLauncher = new IonFuryLauncher();
        edukeLauncher = new EDuke32Launcher();
        awolLauncher = new AWOLLauncher();
        amcLauncher = new AMCLauncher();
        nbloodLauncher = new NBloodLauncher();
        rednukemLauncher = new RedNukemLauncher();
        openBlood2Launcher = new OpenBlood2Launcher();
    }


    public void setLauncher()
    {
        switch (AppInfo.currentEngine.engine)
        {
            case RAZE_DUKE:
                launcher = dukeLauncher;
                break;
            case RAZE_SW:
                launcher = swLauncher;
                break;
            case RAZE_BLOOD:
                launcher = bloodLauncher;
                break;
            case RAZE_REDNECK:
                launcher = redneckLauncher;
                break;
            case RAZE_NAM:
                launcher = namLauncher;
                break;
            case RAZE_WW2GI:
                launcher = ww2giLauncher;
                break;
            case RAZE_POWERSLAVE:
                launcher = powerslaveLauncher;
                break;
            case EDUKE32_IONFURY:
                launcher = ionfuryLauncher;
                break;
            case EDUKE32:
                launcher = edukeLauncher;
                break;
            case EDUKE32_AWOL:
                launcher = awolLauncher;
                break;
            case EDUKE32_AMC:
                launcher = amcLauncher;
                break;
            case EDUKE32_NBLOOD:
                launcher = nbloodLauncher;
                break;
            case EDUKE32_REDNUKEM:
                launcher = rednukemLauncher;
                break;
            case OPENBLOOD2:
                launcher = openBlood2Launcher;
                break;
        }
    }


    public void launchGame(final GameEngine engine, boolean download, final String multiplayerArgs)
    {
        final String rootPath = launcher.getRunDirectory(selectedSubGame);

        // Check if needed to download
        if (selectedSubGame.getDownloadFilename() != null)
        {
            // Refresh the game list when download is complete
            ServerAPI.Callback cb = new ServerAPI.Callback()
            {
                @Override
                public void callback(boolean complete)
                {
                    refreshSubGames();
                    selectSubGame(engineData.selectedSubGamePos);
                }
            };

            Utils.showDownloadDialog(getActivity(),
                                     "Download " + selectedSubGame.getDownloadFilename() + "?",
                                     selectedSubGame.getDownloadPath(),
                                     selectedSubGame.getDownloadFilename(),
                                     80 * 1024 * 1024,
                                     cb);
            return;
        }

        // Check if not installed yet
        if (selectedSubGame.getName() == null)
        {
            return;
        }

        if (engine.engine == GameEngine.Engine.OPENBLOOD2 && !openBlood2Supported())
            return;

        // Check for engine specific downloads or issues
        if (download)
        {
            if (launcher.checkForDownloads(getActivity(), AppInfo.currentEngine, selectedSubGame))
                return;
        }

        // Build args
        EngineOptionsInterface.RunInfo runInfo = engine.engineOptions.getRunInfo(selectedVersion);

        String args = engine.args + " ";
        args += runInfo.args + " ";

        Utils.copyAsset(getActivity(), "raze.pk3", AppInfo.getResFiles());
        Utils.copyAsset(getActivity(), "raze_1.5.pk3", AppInfo.getResFiles());
        Utils.copyAsset(getActivity(), "raze_dev.pk3", AppInfo.getResFiles());

        File sf2 = new File(AppInfo.getAppDirectory() + "/NBLOOD/soundfont.sf2");
        if (!sf2.exists())
        {
            Utils.copyAsset(getActivity(), "raze.sf2", AppInfo.getResFiles());
            Utils.copyAsset(getActivity(), "raze.sf2", AppInfo.getAppDirectory() + "/EDUKE32", "soundfont.sf2");
            Utils.copyAsset(getActivity(), "raze.sf2", AppInfo.getAppDirectory() + "/NBLOOD", "soundfont.sf2");
        }

        // Duke 64's widescreen HUD, found by the engine in its user folder
        if (engine.engine == GameEngine.Engine.EDUKE32_REDNUKEM)
            Utils.copyAsset(getActivity(), "dn64widescreen.pk3", AppInfo.getUserFiles() + "/rednukem/duke64");

        // OpenBlood2 rejects unknown arguments; it gets its data folder from --data-dir
        if (engine.engine != GameEngine.Engine.OPENBLOOD2)
        {
            if (selectedSubGame.isRunFromHere())
            {
                args += " -secondary_path " + selectedSubGame.getFullPath();
            }
            else
            {
                if (launcher.getSecondaryDirectory() != null)
                    args += " -secondary_path " + launcher.getSecondaryDirectory();
            }
        }

        // Data folder for the engine to use instead of the CWD, which can't be a SAF folder
        if (engine.engine == GameEngine.Engine.EDUKE32 || engine.engine == GameEngine.Engine.EDUKE32_NBLOOD ||
            engine.engine == GameEngine.Engine.EDUKE32_REDNUKEM)
            args += " -game_path " + (selectedSubGame.isRunFromHere() ? selectedSubGame.getFullPath() : selectedSubGame.getRootPath());

        args += argsFinal;

        // Save history
        engineData.addArgsHistory();

        // Create Intent. All the Raze/EDuke32-family engines are SDL2 (app2012).
        Intent intent;

        if (runInfo.sdlVersion == 3)
        {
            intent = new Intent(getActivity(), org.libsdl.app3000.SDLActivity.class);
        }
        else
        {
            intent = new Intent(getActivity(), org.libsdl.app2012.SDLActivity.class);
        }

        intent.setAction(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        intent.putExtra("load_libs", engine.loadLibs[selectedVersion]);
        intent.putExtra("log_filename", engine.getLogFilename());
        intent.putExtra("game_path", rootPath);
        intent.putExtra("args", args);

        Pair<String, String> quickCommandPaths = launcher.getQuickCommandsDirectory(selectedSubGame);
        int wheelNbr = selectedSubGame.getWheelNbr();
        LaunchIntent.populateIntent(getActivity(), intent, engine.engineOptions, runInfo, selectedSubGame.getGameType(), wheelNbr, quickCommandPaths);

        log.log(D, "Intent = " + intent);

        openBlood2AutoLaunch = engine.engine == GameEngine.Engine.OPENBLOOD2 &&
                               EngineOptionsOpenBlood2.Companion.renderer(getActivity()) == EngineOptionsOpenBlood2.RENDERER_AUTO
                               ? System.currentTimeMillis() : 0;

        startActivity(intent);
    }

    // When Blood II was started on Auto; the engine writes vulkan_failed.txt if Vulkan fails.
    private long openBlood2AutoLaunch = 0;

    @Override
    public void onResume()
    {
        super.onResume();

        // Vulkan failed on Auto: the engine recorded it and closed; start again, now on OpenGL ES.
        if (openBlood2AutoLaunch != 0)
        {
            File marker = new File(AppInfo.getUserFiles() + "/openblood2/vulkan_failed.txt");
            boolean failed = marker.lastModified() >= openBlood2AutoLaunch - 2000; // Coarse file times.
            openBlood2AutoLaunch = 0;
            if (failed && AppInfo.currentEngine != null && AppInfo.currentEngine.engine == GameEngine.Engine.OPENBLOOD2)
            {
                Toast.makeText(getActivity(), "Vulkan failed on this device: restarting Blood II with OpenGL ES", Toast.LENGTH_LONG).show();
                launchGame(AppInfo.currentEngine, false, "");
            }
        }
    }

    // OpenBlood2 is arm64-only and renders with Vulkan or OpenGL ES 3.1 through SDL_GPU
    private boolean openBlood2Supported()
    {
        String problem = null;
        boolean vulkan = getActivity().getPackageManager().hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x400000);
        ActivityManager am = (ActivityManager) getActivity().getSystemService(Context.ACTIVITY_SERVICE);
        boolean gles31 = am.getDeviceConfigurationInfo().reqGlEsVersion >= 0x30001;
        int renderer = EngineOptionsOpenBlood2.Companion.renderer(getActivity());

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O)
            problem = "Blood II needs Android 8.0 or newer.";
        else if (!android.os.Process.is64Bit())
            problem = "Blood II needs a 64-bit (arm64) device.";
        else if (renderer == EngineOptionsOpenBlood2.RENDERER_VULKAN && !vulkan)
            problem = "This device has no Vulkan. Set the Blood II renderer to Auto or OpenGL ES 3.";
        else if (!vulkan && !gles31)
            problem = "Blood II needs a GPU with Vulkan or OpenGL ES 3.1.";

        if (problem != null)
        {
            new AlertDialog.Builder(getActivity()).setTitle("Blood II").setMessage(problem).setPositiveButton("OK", null).show();
            return false;
        }
        return true;
    }

    public View getExtraOptions()
    {
        return null;
    }
}
