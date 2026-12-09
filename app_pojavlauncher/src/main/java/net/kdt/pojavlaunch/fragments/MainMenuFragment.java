package net.kdt.pojavlaunch.fragments;

import static net.kdt.pojavlaunch.Tools.openPath;
import static net.kdt.pojavlaunch.Tools.shareLog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.mcVersionSpinner;

import net.kdt.pojavlaunch.CustomControlsActivity;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private mcVersionSpinner mVersionSpinner;

    public MainMenuFragment(){
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button mNewsButton = view.findViewById(R.id.news_button);
        Button mDiscordButton = view.findViewById(R.id.discord_button);
        Button mCustomControlButton = view.findViewById(R.id.custom_control_button);
        Button mResourcePackButton = view.findViewById(R.id.resourcepack_button);
        Button mModrinthModsButton = view.findViewById(R.id.modrinth_mods_button);
        Button mFabricInstallButton = view.findViewById(R.id.fabric_install_button);
        Button mSkinLibraryButton = view.findViewById(R.id.skin_library_button);
        Button mInstallJarButton = view.findViewById(R.id.install_jar_button);
        Button mShareLogsButton = view.findViewById(R.id.share_logs_button);
        Button mOpenDirectoryButton = view.findViewById(R.id.open_files_button);

        ImageButton mEditProfileButton = view.findViewById(R.id.edit_profile_button);
        Button mPlayButton = view.findViewById(R.id.play_button);
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);

        View header = view.findViewById(R.id.fastx_header);
        View tagline = view.findViewById(R.id.fastx_tagline);
        header.setAlpha(0f);
        header.setTranslationY(dp(10));
        header.animate().alpha(1f).translationY(0f).setDuration(420L).start();
        tagline.setAlpha(0f);
        tagline.animate().alpha(1f).setStartDelay(120L).setDuration(360L).start();

        View heroPanel = view.findViewById(R.id.fastx_hero_panel);
        heroPanel.setAlpha(0f);
        heroPanel.setTranslationY(dp(16));
        heroPanel.setScaleX(0.985f);
        heroPanel.setScaleY(0.985f);
        // Subtle perspective depth: keeps the home screen readable on a phone.
        heroPanel.setCameraDistance(dp(1400));
        heroPanel.setRotationX(2.0f);
        heroPanel.setRotationY(-1.4f);
        heroPanel.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .rotationX(2.0f).rotationY(-1.4f)
                .setStartDelay(90L).setDuration(420L).start();

        // FastX card styling and restrained staggered entrance.
        Button[] fastXMenuItems = {mNewsButton, mDiscordButton, mCustomControlButton,
                mResourcePackButton, mModrinthModsButton, mFabricInstallButton, mSkinLibraryButton,
                mInstallJarButton, mShareLogsButton, mOpenDirectoryButton};
        for (int i = 0; i < fastXMenuItems.length; i++) {
            Button item = fastXMenuItems[i];
            item.setBackground(fastXCard());
            item.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.975f).scaleY(0.975f).setDuration(90L).start();
                } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(150L).start();
                }
                return false;
            });
            item.setTextColor(Color.WHITE);
            item.setTextSize(14f);
            item.setAllCaps(false);
            item.setPadding(0, 0, dp(12), 0);
            item.setElevation(dp(5));
            item.setCameraDistance(dp(1400));
            item.setRotationX(1.5f);
            item.setRotationY((i % 2 == 0) ? -1.2f : 1.2f);
            item.setAlpha(0f);
            item.setTranslationY(24f);
            item.animate().alpha(1f).translationY(0f)
                    .rotationX(1.5f)
                    .rotationY((i % 2 == 0) ? -1.2f : 1.2f)
                    .setStartDelay(i * 35L).setDuration(280L).start();
        }

        mNewsButton.setOnClickListener(v -> Tools.openURL(requireActivity(), Tools.URL_HOME));
        mDiscordButton.setOnClickListener(v -> Tools.openURL(requireActivity(), getString(R.string.discord_invite)));
        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        mResourcePackButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), net.kdt.pojavlaunch.FastXResourcePackActivity.class)));
        mModrinthModsButton.setOnClickListener(v -> Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, null));
        mFabricInstallButton.setOnClickListener(v -> Tools.swapFragment(requireActivity(), FabricInstallFragment.class, FabricInstallFragment.TAG, null));
        mSkinLibraryButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), net.kdt.pojavlaunch.FastXSkinLibraryActivity.class)));
        mInstallJarButton.setOnClickListener(v -> runInstallerWithConfirmation(false));
        mInstallJarButton.setOnLongClickListener(v->{
            runInstallerWithConfirmation(true);
            return true;
        });
        mEditProfileButton.setOnClickListener(v -> mVersionSpinner.openProfileEditor(requireActivity()));

        mPlayButton.setAlpha(0f);
        mPlayButton.setTranslationY(dp(12));
        mPlayButton.animate().alpha(1f).translationY(0f).setStartDelay(180L).setDuration(360L).start();
        mPlayButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));

        mShareLogsButton.setOnClickListener((v) -> shareLog(requireContext()));

        mOpenDirectoryButton.setOnClickListener((v)-> {
            Tools.switchDemo(Tools.isDemoProfile(v.getContext())); // avoid switching accounts being able to access
            if(Tools.isDemoProfile(v.getContext())){
                Toast.makeText(v.getContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
                return;
            }

            openPath(v.getContext(), getCurrentProfileDirectory(), false);
        });


        mNewsButton.setOnLongClickListener((v)->{
            Tools.swapFragment(requireActivity(), GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
            return true;
        });
    }

    private GradientDrawable fastXCard() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(18, 38, 26));
        shape.setCornerRadius(dp(14));
        shape.setStroke(dp(1), Color.rgb(35, 68, 48));
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private File getCurrentProfileDirectory() {
        String currentProfile = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, null);
        if(!Tools.isValidString(currentProfile)) return new File(Tools.DIR_GAME_NEW);
        LauncherProfiles.load();
        MinecraftProfile profileObject = LauncherProfiles.mainProfileJson.profiles.get(currentProfile);
        if(profileObject == null) return new File(Tools.DIR_GAME_NEW);
        return Tools.getGameDirPath(profileObject);
    }

    @Override
    public void onResume() {
        super.onResume();
        mVersionSpinner.reloadProfiles();
    }

    private void runInstallerWithConfirmation(boolean isCustomArgs) {
        // avoid using custom installers to install a version
        if(Tools.isLocalProfile(requireContext()) || Tools.isDemoProfile(requireContext())){
            Toast.makeText(requireContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
            return;
        }

        if (ProgressKeeper.getTaskCount() == 0)
            Tools.installMod(requireActivity(), isCustomArgs);
        else
            Toast.makeText(requireContext(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
    }
}
