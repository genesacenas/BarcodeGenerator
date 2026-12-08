package com.bainamigo.barcodegen;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;

public class MainActivity extends Activity {

    private EditText input;
    private ImageView preview;
    private Bitmap current;
    private String currentText;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable box(int fill, int stroke, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(40), dp(20), dp(20));
        root.setBackgroundColor(Color.parseColor("#EEF0FF"));

        TextView title = new TextView(this);
        title.setText("Barcode Generator");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#111827"));
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        // Input row
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
        rowLp.topMargin = dp(20);
        root.addView(row, rowLp);

        input = new EditText(this);
        input.setText("PRD-1001");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setTextColor(Color.parseColor("#111827"));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setBackground(box(Color.WHITE, Color.parseColor("#C7CBE0"), 8));
        row.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));

        Button gen = new Button(this);
        gen.setText("Generate");
        gen.setAllCaps(false);
        gen.setTextColor(Color.WHITE);
        gen.setBackground(box(Color.parseColor("#4F2BD9"), 0, 8));
        LinearLayout.LayoutParams genLp = new LinearLayout.LayoutParams(-2, dp(46));
        genLp.leftMargin = dp(10);
        row.addView(gen, genLp);

        // Preview card
        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setPadding(dp(8), dp(8), dp(8), dp(8));
        preview.setBackground(box(Color.WHITE, Color.parseColor("#E0E3F2"), 12));
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(-1, -2);
        pLp.topMargin = dp(16);
        root.addView(preview, pLp);

        // Action row
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(-1, -2);
        aLp.topMargin = dp(16);
        root.addView(actions, aLp);

        Button dl = outlineButton("Download PNG");
        Button cp = outlineButton("Copy");
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(46), 1f);
        l1.rightMargin = dp(6);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, dp(46), 1f);
        l2.leftMargin = dp(6);
        actions.addView(dl, l1);
        actions.addView(cp, l2);

        setContentView(root);

        gen.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { generate(); }
        });
        dl.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { savePng(); }
        });
        cp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { copyValue(); }
        });

        generate();
    }

    private Button outlineButton(String label) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor("#111827"));
        btn.setBackground(box(Color.WHITE, Color.parseColor("#9CA3AF"), 8));
        return btn;
    }

    private void generate() {
        String value = input.getText().toString().trim();
        if (value.length() == 0) {
            toast("Enter a value first");
            return;
        }
        if (!Code128.isValid(value)) {
            toast("Use standard keyboard characters only");
            return;
        }
        current = BarcodeRenderer.render(value, 4, 220);
        currentText = value;
        preview.setImageBitmap(current);

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    private void savePng() {
        if (current == null) { toast("Generate a barcode first"); return; }
        try {
            String name = "barcode_" + currentText.replaceAll("[^A-Za-z0-9_-]", "_")
                    + "_" + System.currentTimeMillis() + ".png";
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Barcodes");
            ContentResolver cr = getContentResolver();
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("insert failed");
            OutputStream os = cr.openOutputStream(uri);
            current.compress(Bitmap.CompressFormat.PNG, 100, os);
            os.close();
            toast("Saved to Pictures/Barcodes");
        } catch (Exception e) {
            toast("Save failed: " + e.getMessage());
        }
    }

    private void copyValue() {
        if (currentText == null) { toast("Generate a barcode first"); return; }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("barcode", currentText));
        toast("Copied: " + currentText);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
