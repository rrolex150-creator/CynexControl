package com.cynex.control;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView localIp;
    EditText serverName, serverIp, authPort, apiPort;

    int bg = Color.rgb(9, 15, 27);
    int card = Color.rgb(22, 34, 53);
    int blue = Color.rgb(37, 99, 235);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        createUI();
    }

    int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    void addSpace(int height) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    void createUI() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(25));
        root.setBackgroundColor(bg);
        scroll.addView(root);

        setContentView(scroll);

        TextView logo = text("CYNEX CONTROL", 25, Color.WHITE);
        logo.setTypeface(null, Typeface.BOLD);
        root.addView(logo);

        TextView subtitle = text(
            "METIN2 SERVER MANAGEMENT",
            11, Color.LTGRAY
        );
        root.addView(subtitle);

        addSpace(25);

        TextView title = text("SERVER DASHBOARD", 20, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        addSpace(12);

        localIp = text("TELEFON IP: ALGILANIYOR...", 15,
                Color.rgb(74, 222, 128));
        root.addView(localIp);

        Button refresh = button("IP ADRESİNİ YENİLE", blue);
        refresh.setOnClickListener(v -> detectIp());

        addSpace(25);

        TextView section = text("SUNUCU EKLE", 19, Color.WHITE);
        section.setTypeface(null, Typeface.BOLD);
        root.addView(section);

        serverName = field("Sunucu adı: Barbaros2");
        serverIp = field("Sunucu IP veya Domain");
        authPort = field("AUTH port: 30001");
        apiPort = field("Yönetim API port");

        Button save = button("SUNUCU PROFİLİNİ KAYDET",
                Color.rgb(22, 101, 52));
        save.setOnClickListener(v -> {
            String name = serverName.getText().toString().trim();
            String ip = serverIp.getText().toString().trim();
            String port = authPort.getText().toString().trim();
            String api = apiPort.getText().toString().trim();

            if (name.isEmpty() || ip.isEmpty()
                    || !validPort(port) || !validPort(api)) {
                Toast.makeText(this,
                    "Sunucu bilgilerini ve portları kontrol et.",
                    Toast.LENGTH_LONG).show();
                return;
            }

            getPreferences(MODE_PRIVATE).edit()
                .putString("server_name", name)
                .putString("server_ip", ip)
                .putString("auth_port", port)
                .putString("api_port", api)
                .apply();

            Toast.makeText(this,
                "Sunucu profili kaydedildi.",
                Toast.LENGTH_SHORT).show();
        });

        addSpace(25);

        TextView status = text("SERVİS DURUMU", 19, Color.WHITE);
        status.setTypeface(null, Typeface.BOLD);
        root.addView(status);

        addStatus("AUTH SERVER", "BAĞLANTI BEKLİYOR");
        addStatus("DATABASE", "BAĞLANTI BEKLİYOR");
        addStatus("GAME SERVER", "BAĞLANTI BEKLİYOR");

        addSpace(20);

        TextView footer = text(
            "CYNEX CONTROL v1.0\nSecure Server Management",
            11, Color.GRAY
        );
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        loadProfile();
        detectIp();
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setHintTextColor(Color.GRAY);
        e.setTextColor(Color.WHITE);
        e.setTextSize(14);
        e.setPadding(dp(14), dp(8), dp(14), dp(8));
        e.setBackgroundColor(card);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(55));
        p.bottomMargin = dp(12);
        root.addView(e, p);
        return e;
    }

    Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(color)
        );
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(52));
        p.bottomMargin = dp(12);
        root.addView(b, p);
        return b;
    }

    void addStatus(String name, String state) {
        TextView t = text(name + "     " + state, 13,
                Color.rgb(148, 163, 184));
        t.setPadding(dp(12), dp(17), dp(12), dp(17));
        t.setBackgroundColor(card);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(55));
        p.bottomMargin = dp(8);
        root.addView(t, p);
    }

    boolean validPort(String value) {
        try {
            int p = Integer.parseInt(value);
            return p >= 1 && p <= 65535;
        } catch (Exception e) {
            return false;
        }
    }

    void loadProfile() {
        serverName.setText(getPreferences(MODE_PRIVATE)
            .getString("server_name", "Barbaros2"));
        serverIp.setText(getPreferences(MODE_PRIVATE)
            .getString("server_ip", ""));
        authPort.setText(getPreferences(MODE_PRIVATE)
            .getString("auth_port", "30001"));
        apiPort.setText(getPreferences(MODE_PRIVATE)
            .getString("api_port", ""));
    }

    void detectIp() {
        new Thread(() -> {
            String result = "IP BULUNAMADI";

            try {
                Enumeration<NetworkInterface> interfaces =
                    NetworkInterface.getNetworkInterfaces();

                while (interfaces.hasMoreElements()) {
                    NetworkInterface ni = interfaces.nextElement();

                    if (!ni.isUp() || ni.isLoopback()) continue;

                    Enumeration<InetAddress> addresses =
                        ni.getInetAddresses();

                    while (addresses.hasMoreElements()) {
                        InetAddress a = addresses.nextElement();

                        if (a instanceof Inet4Address
                                && !a.isLoopbackAddress()) {
                            result = a.getHostAddress();
                            break;
                        }
                    }

                    if (!result.equals("IP BULUNAMADI")) break;
                }
            } catch (Exception ignored) {}

            final String ip = result;
            runOnUiThread(() ->
                localIp.setText("TELEFON IP: " + ip)
            );
        }).start();
    }
}
