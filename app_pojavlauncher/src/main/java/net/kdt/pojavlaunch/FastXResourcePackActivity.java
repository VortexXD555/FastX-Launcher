package net.kdt.pojavlaunch;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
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
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));
        root.setBackgroundColor(0xFF101713);

        TextView title = new TextView(this);
        title.setText("FASTX  •  RESOURCE PACKS");
        title.setTextColor(0xFF00E676);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView hint = new TextView(this);
        hint.setText("Import .zip packs into your Minecraft resourcepacks folder. Enable them in Minecraft: Options → Resource Packs.");
        hint.setTextColor(0xFFE0E8E2);
        hint.setTextSize(14);
        root.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        Button add = new Button(this);
        add.setText("＋  IMPORT RESOURCE PACK (.ZIP)");
        add.setOnClickListener(v -> importPack.launch(new String[]{"application/zip", "application/octet-stream"}));
        root.addView(add, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView heading = new TextView(this);
        heading.setText("INSTALLED PACKS");
        heading.setTextColor(0xFF00E676);
        heading.setTextSize(16);
        heading.setPadding(0, dp(18), 0, dp(8));
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button close = new Button(this);
        close.setText("BACK");
        close.setOnClickListener(v -> finish());
        root.addView(close, new LinearLayout.LayoutParams(-1, dp(48)));
        setContentView(root);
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
            empty.setText("No resource packs imported yet.");
            empty.setTextColor(0xFFB8C7BD);
            empty.setPadding(0, dp(12), 0, dp(12));
            list.addView(empty);
            return;
        }
        Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        for (File file : files) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(6), 0, dp(6));
            TextView name = new TextView(this);
            name.setText(file.getName());
            name.setTextColor(0xFFFFFFFF);
            name.setTextSize(14);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            Button remove = new Button(this);
            remove.setText("REMOVE");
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
            list.addView(row);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
