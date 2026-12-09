package net.kdt.pojavlaunch;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Comparator;

import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;

/** FastX resource-pack import and local pack manager. */
public class FastXResourcePackActivity extends AppCompatActivity {
    private LinearLayout list;
    private File packsDir;

    private final ActivityResultLauncher<String[]> importPack =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::copyPack);

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        packsDir = new File(Tools.getGameDirPath(LauncherProfiles.getCurrentProfile()), "resourcepacks");
        if (!packsDir.exists()) packsDir.mkdirs();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(14));
        root.setBackgroundColor(0xFF070F0B);
        LinearLayout leftPanel = new LinearLayout(this);
        leftPanel.setOrientation(LinearLayout.VERTICAL);
        leftPanel.setPadding(0, 0, dp(16), 0);
        LinearLayout rightPanel = new LinearLayout(this);
        rightPanel.setOrientation(LinearLayout.VERTICAL);
        root.addView(leftPanel, new LinearLayout.LayoutParams(0, -1, 0.38f));
        root.addView(rightPanel, new LinearLayout.LayoutParams(0, -1, 0.62f));

        TextView title = new TextView(this);
        title.setText("FASTX  /  LIBRARY");
        title.setTextColor(0xFF00E676);
        title.setTextSize(13);
        title.setLetterSpacing(0.12f);
        title.setGravity(Gravity.CENTER_VERTICAL);
        leftPanel.addView(title, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView hint = new TextView(this);
        hint.setText("Resource Pack Studio");
        hint.setTypeface(null, 1);
        hint.setTextColor(0xFFE0E8E2);
        hint.setTextSize(26);
        leftPanel.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        Button add = new Button(this);
        add.setText("＋  IMPORT RESOURCE PACK");
        add.setAllCaps(false);
        add.setTextColor(Color.WHITE);
        add.setBackground(pill(0xFF00C968));
        add.setElevation(dp(3));
        add.setOnClickListener(v -> importPack.launch(new String[]{"application/zip", "application/octet-stream"}));
        leftPanel.addView(add, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView heading = new TextView(this);
        heading.setText("INSTALLED PACKS  •  ZIP");
        heading.setTextColor(0xFF00E676);
        heading.setTextSize(16);
        heading.setPadding(0, dp(18), 0, dp(8));
        rightPanel.addView(heading);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        rightPanel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button close = new Button(this);
        close.setText("BACK TO LAUNCHER");
        close.setAllCaps(false);
        close.setTextColor(Color.WHITE);
        close.setBackground(pill(0xFF183A28));
        close.setOnClickListener(v -> finish());
        leftPanel.addView(close, new LinearLayout.LayoutParams(-1, dp(48)));
        setContentView(root);
        root.setAlpha(0f);
        root.setTranslationY(dp(14));
        root.animate().alpha(1f).translationY(0f).setDuration(280).setInterpolator(new DecelerateInterpolator()).start();
        refresh();
    }

    private void copyPack(Uri uri) {
        if (uri == null) return;
        String name = displayName(uri);
        if (name == null || !name.toLowerCase(java.util.Locale.ROOT).endsWith(".zip")) {
            Toast.makeText(this, "Please choose a .zip resource pack", Toast.LENGTH_LONG).show();
            return;
        }
        File target = new File(packsDir, new File(name).getName());
        if (target.exists()) {
            Toast.makeText(this, "A pack with this name already exists", Toast.LENGTH_LONG).show();
            return;
        }
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(target)) {
            if (in == null) throw new java.io.IOException("Cannot read selected file");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            Toast.makeText(this, "Resource pack imported", Toast.LENGTH_SHORT).show();
            refresh();
        } catch (Exception e) {
            if (target.exists()) target.delete();
            Toast.makeText(this, "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String displayName(Uri uri) {
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int index = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) return c.getString(index);
            }
        } catch (Exception ignored) {}
        return uri.getLastPathSegment();
    }

    private void refresh() {
        list.removeAllViews();
        File[] files = packsDir.listFiles((dir, name) -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".zip"));
        if (files == null || files.length == 0) {
            TextView empty = new TextView(this);
            empty.setText("No packs yet\\nImport a ZIP to build your collection.");
            empty.setTextColor(0xFFB8C7BD);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(28), 0, dp(28));
            empty.setBackground(pill(0xFF101F16));
            list.addView(empty);
            return;
        }
        Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        for (File file : files) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(8), dp(8), dp(8));
            row.setBackground(pill(0xFF101F16));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.bottomMargin = dp(8);
            TextView name = new TextView(this);
            name.setText(file.getName());
            name.setTextColor(0xFFFFFFFF);
            name.setTextSize(14);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            Button remove = new Button(this);
            remove.setText("REMOVE");
            remove.setAllCaps(false);
            remove.setTextColor(Color.WHITE);
            remove.setBackground(pill(0xFF294434));
            remove.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Remove resource pack?")
                    .setMessage(file.getName())
                    .setNegativeButton("CANCEL", null)
                    .setPositiveButton("REMOVE", (d, w) -> {
                        if (file.delete()) Toast.makeText(this, "Pack removed", Toast.LENGTH_SHORT).show();
                        else Toast.makeText(this, "Could not remove pack", Toast.LENGTH_SHORT).show();
                        refresh();
                    }).show());
            row.addView(remove, new LinearLayout.LayoutParams(-2, dp(48)));
            list.addView(row, rowParams);
            row.setAlpha(0f);
            row.setTranslationY(dp(8));
            row.animate().alpha(1f).translationY(0f).setDuration(220).setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    private GradientDrawable pill(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(14));
        return d;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
