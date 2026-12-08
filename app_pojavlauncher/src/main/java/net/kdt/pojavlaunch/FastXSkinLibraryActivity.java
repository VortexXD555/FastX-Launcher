package net.kdt.pojavlaunch;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;

public class FastXSkinLibraryActivity extends BaseActivity {
    private LinearLayout list;
    private File directory;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        directory = new File(getFilesDir(), "fastx_skins");
        if (!directory.exists()) directory.mkdirs();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xFF101810);

        TextView title = new TextView(this);
        title.setText("FastX Skin Library");
        title.setTextColor(0xFF00E676);
        title.setTextSize(24);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("Import and keep PNG skin files here. This is a local library; applying skins to a Minecraft account is not included yet.");
        note.setTextColor(0xFFE0E0E0);
        note.setPadding(0, 12, 0, 16);
        root.addView(note);

        Button add = new Button(this);
        add.setText("Import skin PNG");
        add.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.setType("image/png");
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(pick, 71);
        });
        root.addView(add);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        setContentView(root);
        refresh();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 71 || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, opts);
            if (opts.outWidth <= 0 || opts.outHeight <= 0) throw new IllegalArgumentException("Invalid PNG image");
            try (InputStream copyIn = getContentResolver().openInputStream(uri)) {
                String name = "skin_" + System.currentTimeMillis() + ".png";
                File out = new File(directory, name);
                try (FileOutputStream output = new FileOutputStream(out)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = copyIn.read(buffer)) != -1) output.write(buffer, 0, count);
                }
            }
            Toast.makeText(this, "Skin saved to FastX library", Toast.LENGTH_SHORT).show();
            refresh();
        } catch (Exception e) {
            Toast.makeText(this, "Could not import PNG: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void refresh() {
        list.removeAllViews();
        File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (files == null || files.length == 0) {
            TextView empty = new TextView(this);
            empty.setText("No saved skins yet.");
            empty.setTextColor(0xFFFFFFFF);
            list.addView(empty);
            return;
        }
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (File file : files) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 12, 0, 12);
            TextView name = new TextView(this);
            name.setText(file.getName());
            name.setTextColor(0xFFFFFFFF);
            name.setTextSize(16);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            Button remove = new Button(this);
            remove.setText("Delete");
            remove.setOnClickListener(v -> {
                if (file.delete()) refresh();
                else Toast.makeText(this, "Could not delete skin", Toast.LENGTH_SHORT).show();
            });
            row.addView(remove);
            list.addView(row);
        }
    }
}