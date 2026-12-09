
package com.yacine.francokeyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.util.TypedValue;

public class FrancoInputMethodService extends InputMethodService {

    private boolean numbersMode = false;

    private final String[][] letters = {
        {"ض:d","ص:s","ث:th","ق:9","ف:f","غ:gh","ع:3","ه:h","خ:5"},
        {"ش:ch","س:s","ي:y","ب:b","ل:l","ا:a","ت:t","ن:n","م:m"},
        {"ك:k","ط:6","ئ:2","ء:2","ؤ:2","ر:r","لا:la","ى:a","ة:a"},
        {"و:w","ز:z","ظ:dh","د:d","ذ:dh","ج:dj","ح:7"}
    };

    private final String[][] numbers = {
        {"1:1","2:2","3:3","4:4","5:5"},
        {"6:6","7:7","8:8","9:9","0:0"},
        {"@: @","#:#","!:!","?:?",".:."}
    };

    @Override
    public View onCreateInputView() {
        return buildKeyboard();
    }

    private View buildKeyboard() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(3), dp(5), dp(3), dp(5));
        root.setBackgroundColor(Color.rgb(30, 33, 40));

        String[][] active = numbersMode ? numbers : letters;

        for (String[] row : active) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);

            for (String item : row) {
                String[] pair = item.split(":", 2);
                addKey(line, pair[0], pair[1]);
            }

            root.addView(line, new LinearLayout.LayoutParams(-1, dp(49)));
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        addAction(bottom, numbersMode ? "ABC" : "?123", () -> {
            numbersMode = !numbersMode;
            setInputView(buildKeyboard());
        }, 1.2f);

        addAction(bottom, "⌫", () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        }, 1f);

        addAction(bottom, "مسافة", () -> commit(" "), 2.8f);

        addAction(bottom, "↵", () -> commit("\n"), 1f);

        addAction(bottom, "إخفاء", () -> requestHideSelf(0), 1.2f);

        root.addView(bottom, new LinearLayout.LayoutParams(-1, dp(51)));

        return root;
    }

    private void addKey(LinearLayout row, String label, String output) {
        Button button = makeButton(label);
        button.setOnClickListener(v -> commit(output));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, -1, 1f);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(button, params);
    }

    private void addAction(LinearLayout row, String label,
                           Runnable action, float weight) {
        Button button = makeButton(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        button.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, -1, weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(button, params);
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        button.setPadding(dp(1), 0, dp(1), 0);
        button.setBackgroundTintList(
            ColorStateList.valueOf(Color.rgb(65, 76, 94))
        );
        return button;
    }

    private void commit(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(value, 1);
    }

    private int dp(int value) {
        return (int) (
            value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
