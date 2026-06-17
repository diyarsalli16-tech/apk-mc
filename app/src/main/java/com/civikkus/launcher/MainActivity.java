
package com.civikkus.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import android.text.InputType;
import android.content.Intent;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root;
    private LinearLayout navBar;
    private LinearLayout content;
    private TextView title;
    private TextView subtitle;
    private EditText usernameInput;
    private Spinner versionSpinner;
    private Spinner loaderSpinner;
    private String mode = "home";

    private final int BG = Color.rgb(7, 16, 20);
    private final int PANEL = Color.rgb(13, 28, 32);
    private final int PANEL2 = Color.rgb(20, 42, 45);
    private final int ACCENT = Color.rgb(109, 255, 95);
    private final int TEXT = Color.rgb(238, 255, 238);
    private final int MUTED = Color.rgb(149, 177, 165);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildMain();
        showHome();
    }

    private void buildMain() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(14), dp(14), dp(14), dp(10));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(14), dp(10), dp(14), dp(10));
        top.setBackground(round(PANEL, dp(18), Color.rgb(35, 70, 60), 2));
        root.addView(top, new LinearLayout.LayoutParams(-1, dp(78)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        top.addView(titleBox, new LinearLayout.LayoutParams(0, -1, 1));

        title = tv("Civik Client", 23, true, TEXT);
        subtitle = tv("Android launcher arayüzü", 12, false, MUTED);
        titleBox.addView(title);
        titleBox.addView(subtitle);

        TextView avatar = tv("C", 18, true, Color.BLACK);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(round(ACCENT, dp(14), ACCENT, 1));
        top.addView(avatar, new LinearLayout.LayoutParams(dp(46), dp(46)));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(12), 0, dp(12));
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        navBar = new LinearLayout(this);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setGravity(Gravity.CENTER);
        navBar.setPadding(dp(6), dp(6), dp(6), dp(6));
        navBar.setBackground(round(PANEL, dp(20), Color.rgb(35, 70, 60), 2));
        root.addView(navBar, new LinearLayout.LayoutParams(-1, dp(74)));

        addNav("Home", () -> showHome());
        addNav("Mods", () -> showBrowser("mod"));
        addNav("Packs", () -> showBrowser("modpack"));
        addNav("Local", () -> showLocal());
        addNav("Settings", () -> showSettings());
    }

    private void addNav(String text, Runnable action) {
        TextView btn = tv(text, 12, true, TEXT);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(round(Color.rgb(18, 38, 42), dp(16), Color.TRANSPARENT, 0));
        btn.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
        lp.setMargins(dp(3), 0, dp(3), 0);
        navBar.addView(btn, lp);
    }

    private void clear(String t, String s) {
        title.setText(t);
        subtitle.setText(s);
        content.removeAllViews();
    }

    private void showHome() {
        mode = "home";
        clear("Civik Client", "Mojolauncher tarzı Android UI");
        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        sv.addView(box);
        content.addView(sv, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout hero = panel();
        hero.setPadding(dp(20), dp(20), dp(20), dp(20));
        box.addView(hero, new LinearLayout.LayoutParams(-1, dp(190)));
        TextView h1 = tv("Civik Client Android", 28, true, ACCENT);
        TextView h2 = tv("Mod arama, modpack arama, local mod klasörü ve mobil launcher arayüzü.", 14, false, TEXT);
        h2.setPadding(0, dp(10), 0, 0);
        hero.addView(h1);
        hero.addView(h2);

        addHomeCard(box, "Mods Browser", "Modrinth üzerinden mod arar ve .jar dosyasını indirir.");
        addHomeCard(box, "Modpacks", ".mrpack modpack dosyalarını indirir.");
        addHomeCard(box, "Local Mods", "Android veri klasöründeki modları listeler.");
        addHomeCard(box, "Not", "Bu APK arayüz ve mod yönetimidir. Android'de Minecraft Java başlatmak için özel runtime gerekir.");
    }

    private void addHomeCard(LinearLayout parent, String a, String b) {
        LinearLayout p = panel();
        p.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(10), 0, 0);
        parent.addView(p, lp);
        p.addView(tv(a, 18, true, TEXT));
        TextView d = tv(b, 13, false, MUTED);
        d.setPadding(0, dp(5), 0, 0);
        p.addView(d);
    }

    private void showBrowser(String kind) {
        mode = kind;
        clear(kind.equals("mod") ? "Mods" : "Modpacks", "Modrinth API · API key yok");

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.VERTICAL);
        filters.setPadding(0, 0, 0, dp(8));
        content.addView(filters, new LinearLayout.LayoutParams(-1, -2));

        EditText search = new EditText(this);
        search.setHint(kind.equals("mod") ? "jei, create, sodium..." : "better mc, cobblemon...");
        search.setTextColor(TEXT);
        search.setHintTextColor(MUTED);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT);
        search.setBackground(round(PANEL, dp(14), Color.rgb(35, 70, 60), 2));
        search.setPadding(dp(14), 0, dp(14), 0);
        filters.addView(search, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, 0);
        filters.addView(row);

        versionSpinner = spinner(new String[]{"1.21.4","1.21.1","1.20.1","1.19.2","1.18.2","Any"});
        loaderSpinner = spinner(new String[]{"Forge","Fabric","NeoForge","Quilt","Any"});
        row.addView(versionSpinner, new LinearLayout.LayoutParams(0, dp(52), 1));
        Space sp = new Space(this);
        row.addView(sp, new LinearLayout.LayoutParams(dp(8), 1));
        row.addView(loaderSpinner, new LinearLayout.LayoutParams(0, dp(52), 1));

        Button go = button("SEARCH");
        filters.addView(go, new LinearLayout.LayoutParams(-1, dp(52)));

        ScrollView scroll = new ScrollView(this);
        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(results);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        go.setOnClickListener(v -> {
            results.removeAllViews();
            TextView loading = tv("Aranıyor...", 14, true, MUTED);
            results.addView(loading);
            new Thread(() -> {
                try {
                    ArrayList<Project> list = searchModrinth(kind, search.getText().toString());
                    runOnUiThread(() -> {
                        results.removeAllViews();
                        if (list.isEmpty()) results.addView(tv("Sonuç yok.", 14, true, MUTED));
                        for (Project p : list) addProjectCard(results, p);
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        results.removeAllViews();
                        results.addView(tv("Hata: " + e.getMessage(), 13, false, Color.rgb(255,120,120)));
                    });
                }
            }).start();
        });

        go.performClick();
    }

    private void addProjectCard(LinearLayout parent, Project p) {
        LinearLayout card = panel();
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(10));
        parent.addView(card, lp);

        TextView name = tv(p.title, 18, true, TEXT);
        TextView desc = tv(p.desc, 12, false, MUTED);
        desc.setPadding(0, dp(6), 0, dp(8));
        card.addView(name);
        card.addView(desc);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(row);

        Button install = button(p.kind.equals("modpack") ? "INSTALL PACK" : "INSTALL MOD");
        Button page = button("PAGE");
        row.addView(install, new LinearLayout.LayoutParams(0, dp(48), 1));
        Space s = new Space(this);
        row.addView(s, new LinearLayout.LayoutParams(dp(8), 1));
        row.addView(page, new LinearLayout.LayoutParams(0, dp(48), 1));

        page.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(p.url)));
            } catch(Exception ignored) {}
        });

        install.setOnClickListener(v -> {
            install.setText("...");
            new Thread(() -> {
                try {
                    String msg = downloadProject(p);
                    runOnUiThread(() -> {
                        install.setText("INSTALLED");
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        install.setText("ERROR");
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });
    }

    private ArrayList<Project> searchModrinth(String kind, String q) throws Exception {
        String type = kind.equals("modpack") ? "modpack" : "mod";
        String version = versionSpinner.getSelectedItem().toString();
        String loader = loaderSpinner.getSelectedItem().toString().toLowerCase();

        String facets = "[[\"project_type:" + type + "\"]";
        if (!version.equals("Any")) facets += ",[\"versions:" + version + "\"]";
        if (!loader.equals("any")) facets += ",[\"categories:" + loader + "\"]";
        facets += "]";

        String url = "https://api.modrinth.com/v2/search?limit=25&index=downloads&query=" +
                URLEncoder.encode(q, "UTF-8") + "&facets=" + URLEncoder.encode(facets, "UTF-8");

        String txt = http(url);
        JSONObject obj = new JSONObject(txt);
        JSONArray hits = obj.getJSONArray("hits");
        ArrayList<Project> out = new ArrayList<>();
        for (int i=0;i<hits.length();i++) {
            JSONObject h = hits.getJSONObject(i);
            Project p = new Project();
            p.id = h.optString("project_id");
            p.slug = h.optString("slug");
            p.title = h.optString("title");
            p.desc = h.optString("description");
            p.kind = type;
            p.url = "https://modrinth.com/" + (type.equals("modpack") ? "modpack/" : "mod/") + p.slug;
            out.add(p);
        }
        return out;
    }

    private String downloadProject(Project p) throws Exception {
        String version = versionSpinner.getSelectedItem().toString();
        String loader = loaderSpinner.getSelectedItem().toString().toLowerCase();

        String url = "https://api.modrinth.com/v2/project/" + URLEncoder.encode(p.id, "UTF-8") + "/version?";
        if (!version.equals("Any")) url += "game_versions=" + URLEncoder.encode("[\"" + version + "\"]", "UTF-8") + "&";
        if (!loader.equals("any")) url += "loaders=" + URLEncoder.encode("[\"" + loader + "\"]", "UTF-8");

        JSONArray arr = new JSONArray(http(url));
        String want = p.kind.equals("modpack") ? ".mrpack" : ".jar";

        for (int i=0;i<arr.length();i++) {
            JSONArray files = arr.getJSONObject(i).getJSONArray("files");
            for (int j=0;j<files.length();j++) {
                JSONObject f = files.getJSONObject(j);
                String name = f.optString("filename");
                if (name.toLowerCase().endsWith(want)) {
                    String dl = f.optString("url");
                    File dir = p.kind.equals("modpack") ? getDir("modpacks") : getDir("mods");
                    File out = new File(dir, name);
                    download(dl, out);
                    return "İndirildi: " + out.getAbsolutePath();
                }
            }
        }
        throw new RuntimeException("Uygun dosya bulunamadı.");
    }

    private File getDir(String name) {
        File base = new File(getExternalFilesDir(null), ".civvikkus/" + name);
        base.mkdirs();
        return base;
    }

    private void showLocal() {
        clear("Local Mods", "Android mod klasörü");
        File mods = getDir("mods");
        TextView path = tv("Mods klasörü:\n" + mods.getAbsolutePath(), 12, false, MUTED);
        content.addView(path);

        Button refresh = button("REFRESH");
        content.addView(refresh, new LinearLayout.LayoutParams(-1, dp(52)));

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list);
        content.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));

        refresh.setOnClickListener(v -> {
            list.removeAllViews();
            File[] files = mods.listFiles();
            if (files == null || files.length == 0) {
                list.addView(tv("Henüz mod yok.", 14, true, MUTED));
                return;
            }
            for (File f : files) {
                if (f.getName().endsWith(".jar") || f.getName().endsWith(".mrpack")) {
                    LinearLayout card = panel();
                    card.setPadding(dp(14), dp(14), dp(14), dp(14));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    lp.setMargins(0, 0, 0, dp(8));
                    list.addView(card, lp);
                    card.addView(tv(f.getName(), 14, true, TEXT));
                    card.addView(tv((f.length()/1024) + " KB", 11, false, MUTED));
                }
            }
        });
        refresh.performClick();
    }

    private void showSettings() {
        clear("Settings", "Launcher ayarları");
        LinearLayout p = panel();
        p.setPadding(dp(16), dp(16), dp(16), dp(16));
        content.addView(p, new LinearLayout.LayoutParams(-1, -2));

        p.addView(tv("Oyuncu adı", 13, true, TEXT));
        usernameInput = new EditText(this);
        usernameInput.setHint("Oyuncu adın");
        usernameInput.setTextColor(TEXT);
        usernameInput.setHintTextColor(MUTED);
        usernameInput.setSingleLine(true);
        usernameInput.setBackground(round(PANEL2, dp(14), Color.rgb(35,70,60), 2));
        usernameInput.setPadding(dp(14), 0, dp(14), 0);
        p.addView(usernameInput, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView note = tv("Not: Bu Android sürüm arayüz ve mod yönetimi içindir. Minecraft Java'yı mobilde başlatmak için özel runtime gerekir.", 12, false, MUTED);
        note.setPadding(0, dp(12), 0, 0);
        p.addView(note);
    }

    private Spinner spinner(String[] arr) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, arr);
        sp.setAdapter(ad);
        sp.setBackground(round(PANEL, dp(14), Color.rgb(35,70,60), 2));
        return sp;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.BLACK);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(round(ACCENT, dp(14), ACCENT, 0));
        return b;
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setBackground(round(PANEL, dp(18), Color.rgb(35, 70, 60), 2));
        return p;
    }

    private TextView tv(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable round(int color, int rad, int strokeColor, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(rad);
        if (stroke > 0) g.setStroke(stroke, strokeColor);
        return g;
    }

    private String http(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(url).openConnection();
        c.setRequestProperty("User-Agent", "CivikClientAndroid/18");
        c.setConnectTimeout(20000);
        c.setReadTimeout(30000);
        InputStream is = c.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
        return bos.toString("UTF-8");
    }

    private void download(String url, File out) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(url).openConnection();
        c.setRequestProperty("User-Agent", "CivikClientAndroid/18");
        c.setConnectTimeout(20000);
        c.setReadTimeout(90000);
        InputStream is = c.getInputStream();
        FileOutputStream fos = new FileOutputStream(out);
        byte[] buf = new byte[1024 * 256];
        int n;
        while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
        fos.close();
        is.close();
    }

    private int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    static class Project {
        String id, slug, title, desc, kind, url;
    }
}
