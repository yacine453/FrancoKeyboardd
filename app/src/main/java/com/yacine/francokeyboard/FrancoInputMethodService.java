
package com.yacine.francokeyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FrancoInputMethodService extends InputMethodService {

    private LinearLayout root;
    private boolean numbers = false;

    private final String[][] rows = {
        {"ض:d","ص:s","ث:th","ق:9","ف:f","غ:gh","ع:3","ه:h","خ:5","ح:7","ج:dj"},
        {"ش:ch","س:s","ي:y","ب:b","ل:l","ا:a","ت:t","ن:n","م:m","ك:k","ط:6"},
        {"ذ:dh","ء:2","ؤ:2","ر:r","ى:a","ة:a","و:w","ز:z","ظ:dh","د:d"}
    };

    private final int cyan = Color.rgb(0, 210, 225);
    private final int white = Color.WHITE;

    @Override
    public View onCreateInputView() {
        return createKeyboard();
    }

    private View createKeyboard() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.setPadding(dp(5), dp(7), dp(5), dp(8));
        root.setBackgroundColor(Color.rgb(5, 5, 6));

        createTopBar();

        if (!numbers) {
            createLetterRow(rows[0], false);
            createLetterRow(rows[1], false);
            createLetterRow(rows[2], true);
        } else {
            createLetterRow(new String[]{
                "1:1","2:2","3:3","4:4","5:5",
                "6:6","7:7","8:8","9:9","0:0"
            }, false);

            createLetterRow(new String[]{
                "@:@","#:#","!:!","?:?",
                "-:-","/:/","(:(","):)","+:+","=:="
            }, false);
        }

        createBottomBar();

        return root;
    }

    private void createTopBar() {

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setBackground(round(Color.rgb(25, 27, 30), 40));
        bar.setPadding(dp(4), dp(5), dp(4), dp(5));

        addTopButton(bar, "⚙", () -> {});
        addTopButton(bar, "GIF", () -> {});
        addTopButton(bar, "☺", () -> commit("🙂"));
        addTopButton(bar, "ع", () -> {});
        addTopButton(bar, "En", () -> {});
        addTopButton(bar, "🌐", () -> {});

        root.addView(bar, new LinearLayout.LayoutParams(
            -1, dp(65)
        ));
    }

    private void addTopButton(
        LinearLayout bar,
        String label,
        Runnable action
    ) {

        TextView button = text(label, 16, white);
        button.setGravity(Gravity.CENTER);
        button.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, 1);

        p.setMargins(dp(2), 0, dp(2), 0);
        bar.addView(button, p);
    }

    private void createLetterRow(
        String[] letters,
        boolean delete
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);

        for (String item : letters) {

            String[] pair = item.split(":", 2);

            String arabic = pair[0];
            String franco = pair[1];

            LinearLayout key = makeKey(arabic, franco);

            key.setOnClickListener(v -> commit(franco));

            addWeighted(row, key, 1f);
        }

        if (delete) {

            TextView back = text("⌫", 27, cyan);
            back.setGravity(Gravity.CENTER);
            back.setBackground(
                round(Color.rgb(28, 30, 34), 50)
            );

            back.setOnClickListener(v -> {

                InputConnection ic =
                    getCurrentInputConnection();

                if (ic != null) {
                    ic.deleteSurroundingText(1, 0);
                }
            });

            addWeighted(row, back, 1.35f);
        }

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(88));

        p.setMargins(0, dp(4), 0, dp(4));

        root.addView(row, p);
    }

    private LinearLayout makeKey(
        String arabic,
        String franco
    ) {

        LinearLayout holder = new LinearLayout(this);
        holder.setOrientation(LinearLayout.VERTICAL);
        holder.setGravity(Gravity.CENTER);
        holder.setBackground(
            round(Color.rgb(34, 36, 40), 9)
        );

        TextView small = text(franco, 14, cyan);
        small.setGravity(Gravity.TOP | Gravity.END);
        small.setPadding(0, dp(2), dp(5), 0);

        TextView large = text(arabic, 29, white);
        large.setGravity(Gravity.CENTER);

        holder.addView(small,
            new LinearLayout.LayoutParams(-1, dp(24))
        );

        holder.addView(large,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        return holder;
    }

    private void createBottomBar() {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        addBottom(row, "@?!", 1f,
            () -> commit("@?!"));

        addBottom(row, numbers ? "ABC" : "123", 1f, () -> {
            numbers = !numbers;
            setInputView(createKeyboard());
        });

        addBottom(row, "،", 0.8f,
            () -> commit("،"));

        addBottom(row, "مسافة", 3.3f,
            () -> commit(" "));

        addBottom(row, ".", 0.8f,
            () -> commit("."));

        addBottom(row, "↵", 1.5f,
            () -> commit("\n"));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(78));

        p.setMargins(0, dp(5), 0, 0);

        root.addView(row, p);
    }

    private void addBottom(
        LinearLayout row,
        String label,
        float weight,
        Runnable action
    ) {

        TextView key = text(label, 19, cyan);
        key.setGravity(Gravity.CENTER);
        key.setBackground(
            round(Color.rgb(32, 35, 40), 40)
        );

        key.setOnClickListener(v -> action.run());

        addWeighted(row, key, weight);
    }

    private void addWeighted(
        LinearLayout row,
        View view,
        float weight
    ) {

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, weight);

        p.setMargins(dp(2), dp(2), dp(2), dp(2));

        row.addView(view, p);
    }

    private TextView text(
        String value,
        int size,
        int color
    ) {

        TextView t = new TextView(this);

        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT);

        return t;
    }

    private GradientDrawable round(
        int color,
        int radius
    ) {

        GradientDrawable d = new GradientDrawable();

        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), Color.rgb(65, 68, 74));

        return d;
    }

    private void commit(String value) {

        InputConnection ic = getCurrentInputConnection();

        if (ic != null) {
            ic.commitText(value, 1);
        }
    }

    private int dp(int value) {

        return (int) (
            value *
            getResources().getDisplayMetrics().density
            + 0.5f
        );
    }
}
