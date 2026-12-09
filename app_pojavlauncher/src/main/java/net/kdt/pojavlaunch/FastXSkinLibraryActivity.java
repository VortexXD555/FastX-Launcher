package net.kdt.pojavlaunch;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;

public class FastXSkinLibraryActivity extends BaseActivity {
    private static final int GREEN = Color.rgb(0, 230, 118);
    private static final int BG = Color.rgb(7, 15, 11);
    private static final int CARD = Color.rgb(16, 31, 22);
    private LinearLayout list;
    private File directory;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        directory = new File(getFilesDir(), "fastx_skins");
        if (!directory.exists()) directory.mkdirs();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(14));
        root.setBackgroundColor(BG);
        LinearLayout leftPanel = new LinearLayout(this);
        leftPanel.setOrientation(LinearLayout.VERTICAL);
        leftPanel.setPadding(0, 0, dp(16), 0);
        LinearLayout rightPanel = new LinearLayout(this);
        rightPanel.setOrientation(LinearLayout.VERTICAL);
        root.addView(leftPanel, new LinearLayout.LayoutParams(0, -1, 0.38f));
        root.addView(rightPanel, new LinearLayout.LayoutParams(0, -1, 0.62f));

        TextView brand = new TextView(this);
        brand.setText("FASTX  /  PLAYER COSMETICS");
        brand.setTextColor(GREEN);
        brand.setTextSize(12);
        brand.setLetterSpacing(0.12f);
        leftPanel.addView(brand);

        TextView title = new TextView(this);
        title.setText("Skin Studio");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(null, 1);
        title.setPadding(0, dp(5), 0, dp(4));
        leftPanel.addView(title);

        TextView note = new TextView(this);
        note.setText("Import and preview your Minecraft PNG skins. Saved skins stay on this device.");
        note.setTextColor(0xFFB8C8BE);
        note.setTextSize(14);
        note.setPadding(0, 0, 0, dp(14));
        leftPanel.addView(note);

        Button add = makeButton("＋  IMPORT SKIN PNG");
        add.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.setType("image/png");
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(pick, 71);
        });
        leftPanel.addView(add, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView section = new TextView(this);
        section.setText("YOUR SKINS");
        section.setTextColor(GREEN);
        section.setTextSize(13);
        section.setTypeface(null, 1);
        section.setPadding(0, dp(20), 0, dp(10));
        rightPanel.addView(section);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        rightPanel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button back = makeButton("BACK TO LAUNCHER");
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-1, dp(48));
        backParams.topMargin = dp(10);
        leftPanel.addView(back, backParams);

        setContentView(root);
        animateIn(root);
        refresh();
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setBackground(background(GREEN, dp(12)));
        button.setElevation(dp(3));
        return button;
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private void animateIn(View view) {
        view.setAlpha(0f);
        view.setTranslationY(dp(14));
        view.animate().alpha(1f).translationY(0f).setDuration(280)
                .setInterpolator(new DecelerateInterpolator()).start();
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
            if (!((opts.outWidth == 64 && (opts.outHeight == 64 || opts.outHeight == 32)) ||
                    (opts.outWidth == 128 && opts.outHeight == 128))) {
                throw new IllegalArgumentException("Use a 64x64 or 64x32 Minecraft skin PNG");
            }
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
            Toast.makeText(this, "Could not import skin: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void refresh() {
        list.removeAllViews();
        File[] files = directory.listFiles((dir, name) -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".png"));
        if (files == null || files.length == 0) {
            TextView empty = new TextView(this);
            empty.setText("No skins yet\nImport a PNG to build your collection.");
            empty.setTextColor(0xFFB8C8BE);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(34), 0, dp(34));
            empty.setBackground(background(CARD, dp(16)));
            list.addView(empty);
            return;
        }
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (File file : files) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(8), dp(10));
            row.setBackground(background(CARD, dp(14)));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.bottomMargin = dp(9);

            ImageView preview = new ImageView(this);
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) preview.setImageBitmap(bitmap);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            row.addView(preview, new LinearLayout.LayoutParams(dp(58), dp(58)));

            TextView name = new TextView(this);
            name.setText(file.getName());
            name.setTextColor(Color.WHITE);
            name.setTextSize(13);
            name.setPadding(dp(12), 0, dp(6), 0);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));

            Button remove = new Button(this);
            remove.setText("DELETE");
            remove.setTextSize(11);
            remove.setTextColor(Color.WHITE);
            remove.setAllCaps(false);
            remove.setBackground(background(0xFF294434, dp(10)));
            remove.setOnClickListener(v -> {
                if (file.delete()) refresh();
                else Toast.makeText(this, "Could not delete skin", Toast.LENGTH_SHORT).show();
            });
            row.addView(remove, new LinearLayout.LayoutParams(-2, dp(44)));
            list.addView(row, rowParams);
            animateIn(row);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
