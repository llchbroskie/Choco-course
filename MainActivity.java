package ru.chocokurs.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    static final int BG = 0xFF2B1710, TILE = 0xFF5C3420, EDGE = 0xFF7A4A30,
            FOIL = 0xFFF2C14E, MILK = 0xFFFFF1E0;
    static final String[] SIGNS = {"$", "¥", "₽", "₸", "₪", "¢", "€", "£", "₩"};
    // Сколько единиц валюты в 1 долларе (примерно, декабрь 2026)
    static final double[] PER_USD = {1, 161.2, 82.8, 470, 3.32, 100, 0.921, 0.767, 1325};

    // картинка кнопки языка (нарисована в ibis)
    static final String LANG_ICON = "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";
    boolean en;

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
        en = prefs.getBoolean("en", false);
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
        tab1 = text("", 17);
        tab2 = text("", 17);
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
        ImageView lang = new ImageView(this);
        byte[] png = Base64.decode(LANG_ICON, Base64.DEFAULT);
        lang.setImageBitmap(BitmapFactory.decodeByteArray(png, 0, png.length));
        lang.setContentDescription("RU / ENG");
        lang.setOnClickListener(v -> {
            en = !en;
            prefs.edit().putBoolean("en", en).apply();
            render();
        });
        root.addView(lang, new LinearLayout.LayoutParams(dp(56), dp(56)));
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

        tab1.setText(t("Калькулятор", "Calculator"));
        tab2.setText(t("Цена шоколадки", "Chocolate price"));

        double choc = num(price);
        if (priceTab) {
            top.setText(t("1 шок. = ", "1 choc. = ") + show(price) + " $");
            result.setText(choc > 0 ? "" : t("Шоколадка не может быть бесплатной", "Chocolate can't be free"));
        } else {
            String sign = SIGNS[currency];
            top.setText(show(amount) + " " + sign);
            if (choc <= 0) choc = num(prefs.getString("price", "1.50"));
            double count = num(amount) / PER_USD[currency] / choc;
            double whole = Math.floor(count + 1e-9);
            double change = Math.max(0, num(amount) - whole * choc * PER_USD[currency]);
            boolean pi = Math.abs(choc - 3.14) < 1e-9;
            String wholeText = String.format(Locale.FRANCE, "%.0f", whole);
            String changeText = fmt(change) + " " + sign;
            String larp = num(amount) == 333 ? t("ларп ", "larp ") : "";
            if (!amount.isEmpty() && num(amount) == 0) {
                result.setText(t("бомж", "hobo"));
            } else if (pi) {
                result.setText("= " + fmt(count) + t(" круглых ", " round ") + larp + t("шок.", "choc.")
                        + "\n\n" + wholeText + t(" к. ", " r. ") + larp + t("шок.\n(сдача: ", "choc.\n(change: ")
                        + changeText + ")");
            } else {
                result.setText("= " + fmt(count) + " " + larp + t("шок.", "choc.")
                        + "\n\n" + t("Целых: ", "Whole: ") + wholeText
                        + "\n" + t("Сдача: ", "Change: ") + changeText);
            }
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

    String t(String ru, String eng) {
        return en ? eng : ru;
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
