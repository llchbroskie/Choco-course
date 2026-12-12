package ru.chocokurs.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    static final int BG = 0xFF2B1710, TILE = 0xFF5C3420, EDGE = 0xFF7A4A30,
            FOIL = 0xFFF2C14E, MILK = 0xFFFFF1E0;
    static final String[] SIGNS = {"$", "¥", "₽", "₸", "₪", "¢", "€", "£", "₩"};
    // Сколько единиц валюты в 1 долларе (примерно, декабрь 2026)
    static final double[] PER_USD = {1, 161.2, 82.8, 470, 3.32, 100, 0.921, 0.767, 1325};

    String amount = "", price = "1.50";
    int currency = 0;
    boolean priceTab, currencyKeys;
    boolean freshPrice = true;
    SharedPreferences prefs;
    LinearLayout keys;
    TextView tab1, tab2, top, result;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getPreferences(MODE_PRIVATE);
        price = prefs.getString("price", "1.50");
        if (state != null) {
            amount = state.getString("amount", "");
            currency = state.getInt("currency");
        }
        getWindow().getDecorView().setBackgroundColor(BG);

        LinearLayout root = column();
        root.setOnApplyWindowInsetsListener((v, i) -> {
            v.setPadding(dp(12), i.getSystemWindowInsetTop() + dp(8),
                    dp(12), i.getSystemWindowInsetBottom() + dp(8));
            return i;
        });
        LinearLayout tabs = new LinearLayout(this);
        tab1 = text("Калькулятор", 17);
        tab2 = text("Цена шоколадки", 17);
        tab1.setOnClickListener(v -> openTab(false));
        tab2.setOnClickListener(v -> openTab(true));
        tabs.addView(tab1, new LinearLayout.LayoutParams(0, dp(48), 1));
        tabs.addView(tab2, new LinearLayout.LayoutParams(0, dp(48), 1));
        root.addView(tabs);

        top = text("", 40);
        result = text("", 22);
        result.setTextColor(FOIL);
        root.addView(top, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(result, new LinearLayout.LayoutParams(-1, 0, 2));
        keys = column();
        root.addView(keys, new LinearLayout.LayoutParams(-1, 0, 4));
        setContentView(root);
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("amount", amount);
        out.putInt("currency", currency);
    }

    void openTab(boolean isPrice) {
        priceTab = isPrice;
        currencyKeys = false;
        freshPrice = true;
        render();
    }

    void press(String k) {
        if (k.equals("⇄")) {
            currencyKeys = !currencyKeys;
        } else if (currencyKeys && !k.equals("⌫")) {
            for (int i = 0; i < SIGNS.length; i++)
                if (SIGNS[i].equals(k)) currency = i;
            currencyKeys = false;
        } else {
            String s = priceTab ? price : amount;
            // первая цифра на вкладке цены заменяет старую цену
            if (priceTab && freshPrice && !k.equals("⌫")) s = "";
            freshPrice = false;
            if (k.equals("⌫")) {
                if (!s.isEmpty()) s = s.substring(0, s.length() - 1);
            } else if (k.equals(",")) {
                if (!s.contains(".")) s = (s.isEmpty() ? "0" : s) + ".";
            } else {
                int dot = s.indexOf('.');
                boolean full = s.length() >= 12 || (dot >= 0 && s.length() - dot > 2);
                if (!full) s = s.equals("0") ? k : s + k;
            }
            if (priceTab) {
                price = s;
                if (num(s) > 0) prefs.edit().putString("price", s).apply();
            } else {
                amount = s;
            }
        }
        render();
    }

    void render() {
        tab1.setTextColor(priceTab ? MILK : FOIL);
        tab2.setTextColor(priceTab ? FOIL : MILK);
        tab1.setTypeface(null, priceTab ? Typeface.NORMAL : Typeface.BOLD);
        tab2.setTypeface(null, priceTab ? Typeface.BOLD : Typeface.NORMAL);

        double choc = num(price);
        if (priceTab) {
            top.setText("1 шок. = " + show(price) + " $");
            result.setText(choc > 0 ? "" : "Шоколадка не может быть бесплатной");
        } else {
            String sign = SIGNS[currency];
            top.setText(show(amount) + " " + sign);
            if (choc <= 0) choc = num(prefs.getString("price", "1.50"));
            double count = num(amount) / PER_USD[currency] / choc;
            double whole = Math.floor(count + 1e-9);
            double change = Math.max(0, num(amount) - whole * choc * PER_USD[currency]);
            result.setText("= " + fmt(count) + " шок.\n\nЦелых: "
                    + String.format(Locale.FRANCE, "%.0f", whole)
                    + "\nСдача: " + fmt(change) + " " + sign);
        }
        buildKeys();
    }

    void buildKeys() {
        keys.removeAllViews();
        boolean signs = currencyKeys && !priceTab;
        for (int r = 0; r < 3; r++) {
            String[] row = new String[3];
            for (int c = 0; c < 3; c++)
                row[c] = signs ? SIGNS[r * 3 + c] : String.valueOf(r * 3 + c + 1);
            addRow(row);
        }
        if (priceTab) addRow(",", "0", "⌫");
        else if (signs) addRow("⇄", "⌫");
        else addRow("⇄", ",", "0", "⌫");
    }

    // клавиши выглядят как дольки плитки шоколада
    void addRow(String... labels) {
        LinearLayout row = new LinearLayout(this);
        for (String label : labels) {
            Button b = new Button(this);
            b.setText(label);
            b.setTextSize(26);
            b.setAllCaps(false);
            b.setTextColor(MILK);
            GradientDrawable tile = new GradientDrawable();
            tile.setColor(TILE);
            tile.setCornerRadius(dp(8));
            tile.setStroke(dp(4), EDGE);
            b.setBackground(tile);
            b.setStateListAnimator(null);
            b.setOnClickListener(v -> press(label));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
            p.setMargins(dp(2), dp(2), dp(2), dp(2));
            row.addView(b, p);
        }
        keys.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    static double num(String s) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return 0; }
    }

    static String show(String s) {
        return s.isEmpty() ? "0" : s.replace('.', ',');
    }

    static String fmt(double d) {
        return String.format(Locale.FRANCE, "%.2f", d);
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(MILK);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
