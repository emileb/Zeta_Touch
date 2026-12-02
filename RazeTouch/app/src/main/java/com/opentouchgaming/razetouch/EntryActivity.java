package com.opentouchgaming.razetouch;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.opentouchgaming.androidcore.AboutDialog;
import com.opentouchgaming.androidcore.AppInfo;
import com.opentouchgaming.androidcore.AppSettings;
import com.opentouchgaming.androidcore.DebugLog;
import com.opentouchgaming.androidcore.GD;
import com.opentouchgaming.androidcore.GameEngine;
import com.opentouchgaming.androidcore.ScopedStorage;
import com.opentouchgaming.androidcore.Utils;
import com.opentouchgaming.androidcore.controls.GamepadDefinitions;
import com.opentouchgaming.androidcore.ui.OptionsDialogKt;
import com.opentouchgaming.androidcore.ui.ScopedStorageDialog;
import com.opentouchgaming.androidcore.ui.ScopedStorageFirstTimeDialog;
import com.opentouchgaming.androidcore.ui.StorageConfigDialog;
import com.opentouchgaming.androidcore.ui.UserFilesDialog;
import com.opentouchgaming.androidcore.ui.tutorial.Tutorial;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsOpenBlood2;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsEDuke32_AMC;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsEDuke32_AWOL;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsEDuke32_Duke;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsEDuke32_IonFury;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsEDuke32_NBlood;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsEDuke32_RedNukem;
import com.opentouchgaming.razetouch.engineoptions.EngineOptionsRaze;

import java.util.ArrayList;
import java.util.List;


public class EntryActivity extends FragmentActivity
{
    static DebugLog log;

    // Shown until the user grants 'All files access' (Android 11+)
    private AlertDialog allFilesAccessDialog = null;

    static
    {
        log = new DebugLog(DebugLog.Module.APP, "EntryActivity");
    }

    static
    {
        Tutorial tut;
        tut = new Tutorial("Using the Custom touch buttons.", "ic_tut_custom");
        tut.addScreen(new Tutorial.Screen("Press the touch settings button.", "", "http://opentouchgaming.com/tutorial/delta/custom_cog.png"));
        tut.addScreen(new Tutorial.Screen("Press the touch options button.", "", "http://opentouchgaming.com/tutorial/delta/custom_sliders.png"));
        tut.addScreen(new Tutorial.Screen("Press the 'Hide/Show' button.", "", "http://opentouchgaming.com/tutorial/delta/custom_hideshow.png"));
        tut.addScreen(new Tutorial.Screen("Enable the 'Show custom' button. This adds a new button to the game touch controls.", "",
                "http://opentouchgaming.com/tutorial/delta/custom_enablecustom.png"));
        tut.addScreen(new Tutorial.Screen("Press the new button to show the custom controls. Press the touch settings button to edit and move them.", "",
                "http://opentouchgaming.com/tutorial/delta/custom_showcustom.png"));
        tut.addScreen(new Tutorial.Screen("To assign them go to 'Options -> Customise Controls' and select the action.", "",
                "http://opentouchgaming.com/tutorial/delta/custom_controloptions.png"));
        tut.addScreen(new Tutorial.Screen("Press a custom button to assign. Slide from the centre of the 'Quad-buttons' up, down, left or right. ", "",
                "http://opentouchgaming.com/tutorial/delta/custom_assign.png"));
        AppInfo.tutorials.add(tut);

        tut = new Tutorial("Using the console/keyboard", "ic_tut_keyboard");
        tut.addScreen(new Tutorial.Screen("Start a new game and press the 'cog' to edit the touch controls", "",
                "http://opentouchgaming.com/tutorial/quad/keyboard_1.png"));
        tut.addScreen(new Tutorial.Screen("Press the 'sliders' button", "", "http://opentouchgaming.com/tutorial/quad/keyboard_2.png"));
        tut.addScreen(new Tutorial.Screen("Press 'Hide/Show buttons'", "", "http://opentouchgaming.com/tutorial/quad/keyboard_3.png"));
        tut.addScreen(new Tutorial.Screen("Enable the Keyboard button", "", "http://opentouchgaming.com/tutorial/quad/keyboard_4.png"));
        tut.addScreen(new Tutorial.Screen("Enable the Console button", "", "http://opentouchgaming.com/tutorial/quad/keyboard_5.png"));
        AppInfo.tutorials.add(tut);

        tut = new Tutorial("Enable the gyroscope", "ic_tut_gyro");
        tut.addScreen(new Tutorial.Screen("Go to the menu of the game and press the 'gyro' button in the top right", "",
                "http://opentouchgaming.com/tutorial/quad/gyro_1.png"));
        tut.addScreen(new Tutorial.Screen("Enable the gyroscope. Remember your device needs to have the gyroscope hardware to enable this feature", "",
                "http://opentouchgaming.com/tutorial/quad/gyro_2.png"));
        AppInfo.tutorials.add(tut);

        tut = new Tutorial("Using Quick Commands", "ic_baseline_star_border");
        tut.addScreen(new Tutorial.Screen("Start a new game and press the 'cog' to edit the touch controls", "",
                "http://opentouchgaming.com/tutorial/quad/quick_cmd_1.png"));
        tut.addScreen(new Tutorial.Screen("Press the 'sliders' button", "", "http://opentouchgaming.com/tutorial/quad/quick_cmd_2.png"));
        tut.addScreen(new Tutorial.Screen("Press 'Hide/Show buttons'", "", "http://opentouchgaming.com/tutorial/quad/quick_cmd_3.png"));
        tut.addScreen(new Tutorial.Screen("Enable 'Quick Commands'", "", "http://opentouchgaming.com/tutorial/quad/quick_cmd_4.png"));
        tut.addScreen(new Tutorial.Screen("Tap the Quick Commands button to show", "", "http://opentouchgaming.com/tutorial/quad/quick_cmd_5.png"));
        tut.addScreen(new Tutorial.Screen("Add new commands by pressing the add button", "", "http://opentouchgaming.com/tutorial/quad/quick_cmd_6.png"));
        AppInfo.tutorials.add(tut);

        String[] razeVersions = {"1.3.1", "1.5.0", "1.11.0"};
        String[][] razeLoad = {{"touchcontrols", "openal", "zmusic", "raze"}, {"touchcontrols", "openal", "zmusic", "raze_1.5"},
                {"touchcontrols", "openal", "zmusic", "raze_dev"}};

        AppInfo.gameEngines = new GameEngine[]{
                // Its own row at the top: neither EDuke32 nor Raze. arm64-only, SDL3 (app3000) and Vulkan
                new GameEngine(GameEngine.Engine.OPENBLOOD2, 8, "Blood II", "openblood2", "", new String[]{"0.7.0"},
                        new String[][]{{"touchcontrols", "openblood2"}}, "",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.openblood2, 0, 0x008a0b0b, R.drawable.eduke_button_bg_foucable,
                        EngineOptionsOpenBlood2.class),

                new GameEngine(GameEngine.Engine.EDUKE32_AMC, 0, "AMC", "amc", "", new String[]{"5.2"},
                        new String[][]{{"touchcontrols", "GL4ES", "openal", "amc_dev"}}, " ", GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH),
                        R.drawable.amctc, R.drawable.amctc, 0x00061cad, R.drawable.eduke_button_bg_foucable, EngineOptionsEDuke32_AMC.class),

                new GameEngine(GameEngine.Engine.EDUKE32_AWOL, 0, "A.W.O.L", "awol", "", new String[]{"stable"},
                        new String[][]{{"touchcontrols", "GL4ES", "openal", "awol"}}, " ", GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH),
                        R.drawable.awol, R.drawable.awol_background, 0x0077481d, R.drawable.eduke_button_bg_foucable, EngineOptionsEDuke32_AWOL.class),


                new GameEngine(GameEngine.Engine.EDUKE32, 2, "Eduke32", "duke3d", "", new String[]{"stable", "dev"},
                        new String[][]{{"touchcontrols", "GL4ES", "openal", "eduke32"}, {"touchcontrols", "GL4ES", "openal", "eduke32_dev"}}, " ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.dn3d_eduke, 0, 0x002f7fad, R.drawable.eduke_button_bg_foucable,
                        EngineOptionsEDuke32_Duke.class),

                new GameEngine(GameEngine.Engine.EDUKE32_IONFURY, 2, "Ion fury", "ionfury", "", new String[]{"dev"},
                        new String[][]{{"touchcontrols", "GL4ES", "openal", "eduke32_dev"}}, " ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.ionfury, 0, 0x002006e0, R.drawable.eduke_button_bg_foucable,
                        EngineOptionsEDuke32_IonFury.class),

                new GameEngine(GameEngine.Engine.EDUKE32_NBLOOD, 3, "NBLOOD", "nblood", "", new String[]{"r14388"},
                        new String[][]{{"touchcontrols", "GL4ES", "openal", "nblood_dev"}}, " ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.nblood, 0, 0x00d20829, R.drawable.eduke_button_bg_foucable,
                        EngineOptionsEDuke32_NBlood.class),

                new GameEngine(GameEngine.Engine.EDUKE32_REDNUKEM, 3, "RedNukem", "rednukem", "", new String[]{"r14388"},
                        new String[][]{{"touchcontrols", "GL4ES", "openal", "rednukem"}}, " ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.rednukem, 0, 0x008f6407, R.drawable.eduke_button_bg_foucable,
                        EngineOptionsEDuke32_RedNukem.class),


                new GameEngine(GameEngine.Engine.RAZE_DUKE, 4, "Duke Nukem 3D", "duke3d_raze", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.dn3d, 0, 0x00d1bd10, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),

                new GameEngine(GameEngine.Engine.RAZE_SW, 4, "Shadow Warrior", "shadow_warrior", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.sw, 0, 0x00dad9d2, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),

                new GameEngine(GameEngine.Engine.RAZE_BLOOD, 5, "Blood", "blood", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.blood, 0, 0x00d20829, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),

                new GameEngine(GameEngine.Engine.RAZE_REDNECK, 5, "Redneck Rampage", "redneck", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.redneck, 0, 0x008f6407, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),

                new GameEngine(GameEngine.Engine.RAZE_NAM, 6, "NAM", "nam", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.nam, 0, 0x00428747, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),

                new GameEngine(GameEngine.Engine.RAZE_POWERSLAVE, 6, "Powerslave", "powerslave", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.ps, 0, 0x0008dfdc, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),

                new GameEngine(GameEngine.Engine.RAZE_WW2GI, 7, "World War II GI", "ww2gi", "", razeVersions, razeLoad, " +set cl_syncinput 1 ",
                        GamepadDefinitions.getDefinition(AppInfo.Apps.RAZE_TOUCH), R.drawable.ww2gi, 0, 0x00d6731c, R.drawable.raze_button_bg_foucable,
                        EngineOptionsRaze.class),};

        List<StorageConfigDialog.StorageExamples> examples = new ArrayList<>();
        examples.add(new StorageConfigDialog.StorageExamples("Duke Nukem 3D", "(DUKE3D.GRP):", StorageConfigDialog.PathLocation.BOTH, "/DUKE"));
        examples.add(new StorageConfigDialog.StorageExamples("Ion Fury", "(fury.grp, fury.grpinfo):", StorageConfigDialog.PathLocation.BOTH, "/IONFURY"));
        examples.add(new StorageConfigDialog.StorageExamples("A.W.O.L", "(awol.grp, awol.grpinfo, awol_customize.con, awol_mods.con):",
                StorageConfigDialog.PathLocation.BOTH, "/AWOL"));
        examples.add(new StorageConfigDialog.StorageExamples("BLOOD", "(BLOOD.RFF, tilesxxx.art, ...):", StorageConfigDialog.PathLocation.BOTH, "/BLOOD"));
        examples.add(new StorageConfigDialog.StorageExamples("Shadow Warrior", "(SW.GRP):", StorageConfigDialog.PathLocation.BOTH, "/SW"));

        examples.add(new StorageConfigDialog.StorageExamples("Redneck Rampage", "(All files):", StorageConfigDialog.PathLocation.BOTH, "/REDNECK"));
        examples.add(new StorageConfigDialog.StorageExamples("NAM", "(NAM.GRP, GAME.COM, NAM.RTS):", StorageConfigDialog.PathLocation.BOTH, "/NAM"));
        examples.add(new StorageConfigDialog.StorageExamples("World War II GI", "(WW2GI.GRP, PLATOONL.DAT, PLATOONL.DEF):", StorageConfigDialog.PathLocation.BOTH, "/WW2GI"));
        examples.add(new StorageConfigDialog.StorageExamples("Blood II", "(BLOOD2.REZ, ...):", StorageConfigDialog.PathLocation.BOTH, "/BLOOD2"));
        examples.add(new StorageConfigDialog.StorageExamples("Powerslave", "(STUFF.DAT):", StorageConfigDialog.PathLocation.BOTH, "/PS"));

        //examples.add(new StorageConfigDialog.StorageExamples("User files", "(config, saves etc):", StorageConfigDialog.PathLocation.PRIM, "/user_files"));

        AppInfo.storageExamples = examples;

        ScopedStorageDialog.Tutorial scopedTutorial = new ScopedStorageDialog.Tutorial();
        scopedTutorial.folder = "Device > OpenTouch > Zeta";
        scopedTutorial.items = new ArrayList<>();
        /*
        scopedTutorial.items.add(new Pair<>(R.drawable.ss_2, "Select where you want your files."));
        scopedTutorial.items.add(new Pair<>(R.drawable.ss_3, "Create (or select) the 'OpenTouch' folder."));
        scopedTutorial.items.add(new Pair<>(R.drawable.ss_4, "Create (or select) the 'Quad' folder."));
        scopedTutorial.items.add(new Pair<>(R.drawable.ss_5, "Check the path is correct and press 'USE THIS FOLDER'"));
        */
        AppInfo.scopedTutorial = scopedTutorial;

        AppInfo.userFilesEntries = new UserFilesDialog.UserFileEntryDescription[]{
                new UserFilesDialog.UserFileEntryDescription("AMC", "dev", R.drawable.awol, "amc"),
                new UserFilesDialog.UserFileEntryDescription("A.W.O.L", "dev", R.drawable.awol, "awol"),
                new UserFilesDialog.UserFileEntryDescription("EDuke32", "stable", R.drawable.dn3d_eduke, "eduke32"),
                new UserFilesDialog.UserFileEntryDescription("EDuke32", "dev", R.drawable.dn3d_eduke, "eduke32_dev"),
                new UserFilesDialog.UserFileEntryDescription("ION Fury", "v1.0", R.drawable.ionfury, "ionfury"),
                new UserFilesDialog.UserFileEntryDescription("ION Fury", "dev", R.drawable.ionfury, "ionfury_dev"),
                new UserFilesDialog.UserFileEntryDescription("NBlood", "", R.drawable.nblood, "nblood"),
                new UserFilesDialog.UserFileEntryDescription("RedNukem", "", R.drawable.rednukem, "rednukem"),
                new UserFilesDialog.UserFileEntryDescription("Raze", "1.3", R.drawable.raze, "raze"),
                new UserFilesDialog.UserFileEntryDescription("Raze", "1.5", R.drawable.raze, "raze_1.5"),
                new UserFilesDialog.UserFileEntryDescription("Raze", "dev", R.drawable.raze, "raze_dev"),
                new UserFilesDialog.UserFileEntryDescription("Mod setups", "", R.drawable.ic_baseline_file_copy, "loadouts"),
                new UserFilesDialog.UserFileEntryDescription("Gamepad setups", "", R.drawable.ic_baseline_file_copy, "gamepad"),
                new UserFilesDialog.UserFileEntryDescription("Touch layouts", "", R.drawable.ic_baseline_file_copy, "touch_layouts"),
                new UserFilesDialog.UserFileEntryDescription("Quick cmds", "", R.drawable.ic_baseline_file_copy, "QC"),};
    }

    final String key = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEArVTuCs3MUfRpivh5ETTzfgq+pdSHPfvWKKOsqLdyugv37TPWGfjHADzI+Ryst8qdObT9qEfKQXbd5PLC6+Lspl3" +
                       "/N8L+FXJO5tNSzcxDNr/gCXgR/vs+YiRpyuCJMNcuwPHfDIKdBmPaFxQAxSggdzoWfEmTXyaA1S8PZprT1GcOIB1scLUWpXPjzZeOTXwEzD20HWKeR" +
                       "+oG7PzFBAF85clKu5Y2bypoBcmnlpBl3nK2TdNJdESitxjS5CssRp5zBxYQ6BnMfDI1W8n2QCatFb+lAHcnhye/FB8" +
                       "/nA476b2WOw3VBkk5CspXhDNRom6dCMfP1HTxHrH6Q0LFh81SxQIDAQAB";
    final int MY_PERMISSIONS_REQUEST_SD_WRITE = 1;
    LauncherFragment mainFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        // App setup comes before super.onCreate: a LauncherFragment restored there builds its game launchers from it.
        AppInfo.website = "http://opentouchgaming.com/zeta-touch/";
        AppInfo.showRateButton = false;
        AppInfo.versionCheckKey = "zeta"; // non-null enables the online version check

        AboutDialog.aboutRes = R.raw.about;
        AppInfo.key = key;

        GD.init(getApplicationContext());

        AppSettings.reloadSettings(getApplication());

        // Off: scoped storage with SAF for secondary storage. On: 'All files access' for engines that still chdir into their data.
        // Must be set before setAppInfo().
        AppInfo.useAllFilesAccess = false;

        AppInfo.setAppInfo(getApplicationContext(), AppInfo.Apps.RAZE_TOUCH, "Zeta Touch", "Zeta", BuildConfig.APPLICATION_ID, "razelogs@opentouchgaming.com",
                false, R.drawable.raze, false, true);
        AppInfo.groupSimilarEngines = true; // Force group engines
        // Upgrade from the old legacy storage version on Android 11+: switch to scoped storage and ask for the folder again
        if (AppInfo.isScopedAllowed() && !AppInfo.isScopedEnabled())
        {
            log.log(DebugLog.Level.D, "Legacy storage on upgrade, forcing scoped storage. Old app_dir = " + AppSettings.getStringOption(getApplication(), "app_dir", null));
            AppInfo.setScoped(true);
            AppSettings.setBoolOption(getApplication(), "scoped_storage_permanent", true);
            AppSettings.setBoolOption(getApplication(), "scoped_first_show_done", false);
        }
        AppInfo.sidePanelImage = R.drawable.side_panel;

        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        Utils.setImmersionMode(this, getWindow(), OptionsDialogKt.LAUNCHER_HIDE_NAV_BAR);
        Utils.expandToCutout(this, getWindow(), OptionsDialogKt.LAUNCHER_EXPAND_INTO_NOTCH);

        setContentView(R.layout.activity_entry);

        Utils.setInsets(this, findViewById(R.id.activity_entry_top), false);

        // Check that the activity is using the layout version with
        // the fragment_container FrameLayout
        if (findViewById(R.id.fragment_container) != null)
        {
            // However, if we're being restored from a previous state,
            // then we don't need to do anything and should return or else
            // we could end up with overlapping fragments.
            if (savedInstanceState != null)
            {
                mainFragment = (LauncherFragment) getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                return;
            }

            // Create a new Fragment to be placed in the activity layout
            mainFragment = new LauncherFragment();

            // In case this activity was started with special instructions from an
            // Intent, pass the Intent's extras to the fragment as arguments
            mainFragment.setArguments(getIntent().getExtras());

            // Add the fragment to the 'fragment_container' FrameLayout
            getSupportFragmentManager().beginTransaction().add(R.id.fragment_container, mainFragment).commit();
        }

        // Android 10 and below use the old runtime storage permission. On Android 11+ it is
        // useless (auto-denied at target API 30+); 'All files access' is checked in onResume instead.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R)
        {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
            {

                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_SD_WRITE);

                log.log(DebugLog.Level.D, "Sending request");

            }
            else
            {
                // Permission has already been granted
                log.log(DebugLog.Level.D, "Permission already granted");
            }
        }
        else if (!AppInfo.useAllFilesAccess) // Ask once for the secondary storage folder, like the other apps
        {
            if (AppInfo.getAppSecDirectory() == null && !AppSettings.getBoolOption(getApplication(), "scoped_first_show_done", false))
            {
                new ScopedStorageFirstTimeDialog(this);
                AppSettings.setBoolOption(getApplication(), "scoped_first_show_done", true);
            }
        }
    }

    // Android 11+: the engines need 'All files access' for full native filesystem access.
    // It is a settings toggle rather than a runtime permission dialog, so send the user
    // to the settings screen and re-check every onResume until it is granted.
    private void checkAllFilesAccess()
    {
        if (!AppInfo.useAllFilesAccess || Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager())
        {
            if (allFilesAccessDialog != null)
            {
                allFilesAccessDialog.dismiss();
                allFilesAccessDialog = null;
            }
            return;
        }

        if (allFilesAccessDialog != null && allFilesAccessDialog.isShowing())
            return;

        allFilesAccessDialog = new AlertDialog.Builder(this).setTitle("Storage access needed")
                .setMessage("Zeta Touch needs 'All files access' so the game engines can access your game data.\n\n" +
                            "Please enable it for Zeta Touch on the next screen.")
                .setCancelable(false)
                .setPositiveButton("Open settings", (dialog, which) ->
                {
                    try
                    {
                        startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + getPackageName())));
                    }
                    catch (Exception e)
                    {
                        // Some devices do not implement the per-app screen, fall back to the global list
                        startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                    }
                }).show();
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);

        log.log(DebugLog.Level.D, "onActivityResult, requestCode = " + requestCode + " resultCode = " + resultCode);

        ScopedStorage.activityResult(this, requestCode, resultCode, data);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults)
    {
        switch (requestCode)
        {
            case MY_PERMISSIONS_REQUEST_SD_WRITE:
            {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                {
                    log.log(DebugLog.Level.D, "Permission granted");
                }
                else
                {
                    log.log(DebugLog.Level.D, "Permission denined");
                }

                return;
            }
        }
    }

    @Override
    public void onBackPressed()
    {
        if (mainFragment.onBackPressed())
        {
            // Fragment ate back button press
            return;
        }
        else
        {
            super.onBackPressed();
        }

        super.onBackPressed();
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event)
    {
        return mainFragment.onGenericMotionEvent(event);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event)
    {
        if (mainFragment.onKeyDown(keyCode, event))
        {
            return true;
        }
        else
        {
            return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    public void onResume()
    {
        super.onResume();
        checkAllFilesAccess();
    }


}
