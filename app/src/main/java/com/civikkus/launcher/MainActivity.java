
package com.civikkus.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import android.content.Intent;
import android.net.Uri;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root;
    private LinearLayout content;
    private LinearLayout bottomNav;
    private TextView topTitle;
    private TextView topSub;
    private TextView profileName;
    private Spinner versionSpinner;
    private Spinner loaderSpinner;
    private SharedPreferences prefs;

    private final int BG = Color.rgb(7, 14, 13);
    private final int PANEL = Color.rgb(13, 25, 24);
    private final int PANEL2 = Color.rgb(18, 36, 33);
    private final int PANEL3 = Color.rgb(27, 49, 43);
    private final int ACCENT = Color.rgb(86, 244, 95);
    private final int TEXT = Color.rgb(238, 255, 239);
    private final int MUTED = Color.rgb(142, 171, 157);
    private final int RED = Color.rgb(255, 112, 112);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("civik", MODE_PRIVATE);
        seedDefaults();
        buildShell();
        showLaunch();
    }

    private void seedDefaults() {
        if (prefs.getString("runtime_pkg", "").length() == 0) {
            prefs.edit().putString("runtime_pkg", "net.kdt.pojavlaunch").apply();
        }
        if (prefs.getString("versions_cache", "").length() == 0) {
            prefs.edit().putString("versions_cache", "1.21.4,1.21.1,1.20.6,1.20.4,1.20.1,1.19.4,1.19.2,1.18.2,1.16.5,1.12.2").apply();
        }
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(12), dp(10), dp(12), dp(8));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(14), dp(10), dp(14), dp(10));
        top.setBackground(grad(PANEL, PANEL2, dp(20), Color.rgb(38, 72, 58), 2));
        root.addView(top, new LinearLayout.LayoutParams(-1, dp(86)));

        TextView logo = tv("C", 24, true, Color.BLACK);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(grad(ACCENT, Color.rgb(180,255,100), dp(18), ACCENT, 1));
        top.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(12), 0, 0, 0);
        top.addView(titleBox, new LinearLayout.LayoutParams(0, -1, 1));

        topTitle = tv("Civik Client", 23, true, TEXT);
        topSub = tv("Mojo-style mobile launcher", 12, false, MUTED);
        titleBox.addView(topTitle);
        titleBox.addView(topSub);

        profileName = tv(prefs.getString("username", "Oyuncu"), 13, true, ACCENT);
        profileName.setGravity(Gravity.CENTER);
        profileName.setPadding(dp(10), dp(6), dp(10), dp(6));
        profileName.setBackground(round(Color.rgb(10, 18, 18), dp(14), Color.rgb(45, 95, 65), 2));
        top.addView(profileName, new LinearLayout.LayoutParams(dp(96), dp(42)));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(10), 0, dp(10));
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setGravity(Gravity.CENTER);
        bottomNav.setPadding(dp(5), dp(5), dp(5), dp(5));
        bottomNav.setBackground(round(PANEL, dp(22), Color.rgb(38, 72, 58), 2));
        root.addView(bottomNav, new LinearLayout.LayoutParams(-1, dp(74)));

        nav("Play", () -> showLaunch());
        nav("Vers", () -> showVersions());
        nav("Mods", () -> showBrowser("mod"));
        nav("Packs", () -> showBrowser("modpack"));
        nav("Set", () -> showSettings());
    }

    private void nav(String text, Runnable run) {
        TextView b = tv(text, 12, true, TEXT);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(Color.rgb(17, 33, 31), dp(17), Color.TRANSPARENT, 0));
        b.setOnClickListener(v -> run.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
        lp.setMargins(dp(3), 0, dp(3), 0);
        bottomNav.addView(b, lp);
    }

    private void clear(String title, String sub) {
        topTitle.setText(title);
        topSub.setText(sub);
        content.removeAllViews();
    }

    private void showLaunch() {
        clear("Launcher", "Sürüm seç, loader seç, PLAY ile runtime aç");

        ScrollView sv = new ScrollView(this);
        LinearLayout box = vertical();
        sv.addView(box);
        content.addView(sv, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout hero = panel();
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        box.addView(hero, lp(-1, dp(250), 0, 0, 0, dp(10)));

        hero.addView(tv("READY TO PLAY", 11, true, ACCENT));
        hero.addView(tv("Civik Client Runtime Bridge", 27, true, TEXT));

        TextView desc = tv("PLAY seçili runtime uygulamasını açar. Sürümler Mojang’dan otomatik çekilir; elle sürüm yazma yok.", 13, false, MUTED);
        desc.setPadding(0, dp(8), 0, dp(12));
        hero.addView(desc);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        hero.addView(row, new LinearLayout.LayoutParams(-1, dp(56)));

        versionSpinner = spinner(getVersionsArray());
        loaderSpinner = spinner(new String[]{"Forge", "Fabric", "NeoForge", "Quilt", "Vanilla"});
        row.addView(versionSpinner, new LinearLayout.LayoutParams(0, -1, 1));
        row.addView(space(dp(8), 1));
        row.addView(loaderSpinner, new LinearLayout.LayoutParams(0, -1, 1));

        Button play = button("PLAY / OPEN RUNTIME");
        box.addView(play, lp(-1, dp(64), 0, 0, 0, dp(10)));
        play.setOnClickListener(v -> launchRuntime());

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        box.addView(stats, lp(-1, dp(92), 0, 0, 0, dp(10)));
        stats.addView(statCard("Versions", getVersionsArray().length + "", "ekli sürüm"), new LinearLayout.LayoutParams(0, -1, 1));
        stats.addView(space(dp(8), 1));
        stats.addView(statCard("Mods", countFiles("mods", ".jar") + "", "indirilen .jar"), new LinearLayout.LayoutParams(0, -1, 1));

        addMini(box, "PLAY ne yapıyor?", "Ayarlar kısmındaki runtime package adını açar. Varsayılan: net.kdt.pojavlaunch");
        addMini(box, "Otomatik sürümler", "Vers sekmesi sürümleri otomatik çeker. Kullanıcı elle sürüm yazmaz.");
        addMini(box, "Modlar", "Mods/Packs sekmesinden Modrinth üzerinden indir.");
    }

    private void launchRuntime() {
        String pkg = prefs.getString("runtime_pkg", "net.kdt.pojavlaunch").trim();
        String selectedVersion = versionSpinner != null ? versionSpinner.getSelectedItem().toString() : "";
        String selectedLoader = loaderSpinner != null ? loaderSpinner.getSelectedItem().toString() : "";

        if (pkg.length() == 0) {
            Toast.makeText(this, "Önce Settings kısmından runtime package adı gir.", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            PackageManager pm = getPackageManager();
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch == null) {
                Toast.makeText(this, "Runtime bulunamadı: " + pkg, Toast.LENGTH_LONG).show();
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg)));
                } catch (Exception e) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + pkg))); }
                    catch (Exception ignored) {}
                }
                return;
            }

            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            launch.putExtra("civik_version", selectedVersion);
            launch.putExtra("civik_loader", selectedLoader);
            launch.putExtra("civik_mods_dir", getDir("mods").getAbsolutePath());
            startActivity(launch);
            Toast.makeText(this, "Runtime açılıyor: " + pkg, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Runtime açılamadı: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private View statCard(String name, String value, String sub) {
        LinearLayout p = panel();
        p.setPadding(dp(14), dp(10), dp(14), dp(10));
        p.addView(tv(name, 12, true, MUTED));
        p.addView(tv(value, 24, true, ACCENT));
        p.addView(tv(sub, 10, false, MUTED));
        return p;
    }

    private void showVersions() {
        clear("Versions", "Sürümler otomatik");

        LinearLayout box = vertical();
        content.addView(box, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout top = panel();
        top.setPadding(dp(14), dp(14), dp(14), dp(14));
        box.addView(top, lp(-1, -2, 0, 0, 0, dp(10)));

        top.addView(tv("Sürüm listesi otomatik", 18, true, TEXT));
        TextView note = tv("Elle sürüm yazma yok. Refresh basınca resmi release sürümleri otomatik çekilir.", 12, false, MUTED);
        note.setPadding(0, dp(6), 0, dp(10));
        top.addView(note);

        Button refreshOnline = button("REFRESH VERSIONS");
        top.addView(refreshOnline, new LinearLayout.LayoutParams(-1, dp(54)));

        ScrollView sv = new ScrollView(this);
        LinearLayout list = vertical();
        sv.addView(list);
        box.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));

        Runnable renderCache = () -> {
            list.removeAllViews();
            String[] arr = getVersionsArray();
            for (String v : arr) {
                LinearLayout card = panel();
                card.setPadding(dp(14), dp(12), dp(14), dp(12));
                list.addView(card, lp(-1, -2, 0, 0, 0, dp(8)));

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                card.addView(row);

                TextView name = tv(v, 16, true, TEXT);
                row.addView(name, new LinearLayout.LayoutParams(0, dp(48), 1));

                Button use = darkButton("USE");
                row.addView(use, new LinearLayout.LayoutParams(dp(105), dp(48)));
                use.setOnClickListener(x -> {
                    prefs.edit().putString("selected_version", v).apply();
                    Toast.makeText(this, "Seçildi: " + v, Toast.LENGTH_SHORT).show();
                    showLaunch();
                });
            }
        };

        refreshOnline.setOnClickListener(v -> {
            list.removeAllViews();
            list.addView(message("Sürümler çekiliyor..."));
            new Thread(() -> {
                try {
                    String pulled = fetchMinecraftVersions();
                    prefs.edit().putString("versions_cache", pulled).apply();
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Sürümler güncellendi.", Toast.LENGTH_SHORT).show();
                        showVersions();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        list.removeAllViews();
                        list.addView(error("Sürüm çekme hatası: " + e.getMessage()));
                        TextView fallback = message("Önbellekteki sürümler gösteriliyor.");
                        list.addView(fallback);
                        String[] arr = getVersionsArray();
                        for (String vv : arr) {
                            LinearLayout card = panel();
                            card.setPadding(dp(14), dp(12), dp(14), dp(12));
                            list.addView(card, lp(-1, -2, 0, 0, 0, dp(8)));
                            card.addView(tv(vv, 16, true, TEXT));
                        }
                    });
                }
            }).start();
        });

        renderCache.run();
    }

    private String[] getVersionsArray() {
        String raw = prefs.getString("versions_cache", "1.21.4,1.21.1,1.20.6,1.20.4,1.20.1,1.19.4,1.19.2,1.18.2,1.16.5,1.12.2");
        ArrayList<String> out = new ArrayList<>();
        for (String p : raw.split(",")) {
            String v = cleanMcVersion(p);
            if (v.length() > 0 && !out.contains(v)) out.add(v);
        }
        if (out.size() == 0) out.add("1.20.1");
        return out.toArray(new String[0]);
    }

    private String fetchMinecraftVersions() throws Exception {
        String txt = http("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
        JSONObject obj = new JSONObject(txt);
        JSONArray arr = obj.getJSONArray("versions");
        ArrayList<String> versions = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject v = arr.getJSONObject(i);
            if (!"release".equals(v.optString("type"))) continue;
            String id = cleanMcVersion(v.optString("id"));
            if (id.length() > 0 && !versions.contains(id)) versions.add(id);
            if (versions.size() >= 80) break;
        }
        StringBuilder sb = new StringBuilder();
        for (String v : versions) {
            if (sb.length() > 0) sb.append(",");
            sb.append(v);
        }
        return sb.toString();
    }

    private String cleanMcVersion(String input) {
        if (input == null) return "";
        String s = input.trim().toLowerCase(Locale.ROOT);
        // Kullanıcı veya eski cache "1.20.3 forge" yazdıysa sadece 1.20.3 alınır.
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+\\.\\d+(?:\\.\\d+)?)").matcher(s);
        if (m.find()) return m.group(1);
        return "";
    }

    private String cleanLoader(String input) {
        if (input == null) return "any";
        String s = input.trim().toLowerCase(Locale.ROOT);
        if (s.contains("forge") && !s.contains("neoforge")) return "forge";
        if (s.contains("fabric")) return "fabric";
        if (s.contains("neoforge") || s.contains("neo forge")) return "neoforge";
        if (s.contains("quilt")) return "quilt";
        if (s.contains("vanilla")) return "any";
        if (s.contains("any")) return "any";
        return s.length() == 0 ? "any" : s;
    }

    private void addMini(LinearLayout parent, String a, String b) {
        LinearLayout p = panel();
        p.setPadding(dp(14), dp(14), dp(14), dp(14));
        parent.addView(p, lp(-1, -2, 0, 0, 0, dp(8)));
        p.addView(tv(a, 17, true, TEXT));
        TextView d = tv(b, 12, false, MUTED);
        d.setPadding(0, dp(5), 0, 0);
        p.addView(d);
    }

    private void showBrowser(String kind) {
        clear(kind.equals("mod") ? "Mods Browser" : "Modpacks", "Modrinth üzerinden indir");

        LinearLayout filters = panel();
        filters.setPadding(dp(12), dp(12), dp(12), dp(12));
        content.addView(filters, lp(-1, -2, 0, 0, 0, dp(10)));

        EditText search = input(kind.equals("mod") ? "jei, create, sodium..." : "better mc, cobblemon...");
        filters.addView(search, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, 0);
        filters.addView(row, new LinearLayout.LayoutParams(-1, dp(60)));

        versionSpinner = spinner(getVersionsArray());
        loaderSpinner = spinner(new String[]{"Forge","Fabric","NeoForge","Quilt","Any"});
        row.addView(versionSpinner, new LinearLayout.LayoutParams(0, -1, 1));
        row.addView(space(dp(8), 1));
        row.addView(loaderSpinner, new LinearLayout.LayoutParams(0, -1, 1));

        Button go = button("SEARCH");
        filters.addView(go, new LinearLayout.LayoutParams(-1, dp(54)));

        ScrollView scroll = new ScrollView(this);
        LinearLayout results = vertical();
        scroll.addView(results);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        go.setOnClickListener(v -> {
            results.removeAllViews();
            results.addView(message("Aranıyor..."));
            new Thread(() -> {
                try {
                    ArrayList<Project> list = searchModrinth(kind, search.getText().toString());
                    runOnUiThread(() -> {
                        results.removeAllViews();
                        if (list.isEmpty()) results.addView(message("Sonuç yok."));
                        for (Project p : list) projectCard(results, p);
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        results.removeAllViews();
                        results.addView(error("Bağlantı hatası: " + e.getMessage()));
                    });
                }
            }).start();
        });
        go.performClick();
    }

    private void projectCard(LinearLayout parent, Project p) {
        LinearLayout card = panel();
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        parent.addView(card, lp(-1, -2, 0, 0, 0, dp(10)));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(top);

        TextView icon = tv(abbr(p.title), 18, true, Color.BLACK);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(ACCENT, dp(16), ACCENT, 1));
        top.addView(icon, new LinearLayout.LayoutParams(dp(50), dp(50)));

        LinearLayout info = vertical();
        info.setPadding(dp(10), 0, 0, 0);
        top.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        info.addView(tv(p.title, 17, true, TEXT));
        info.addView(tv(p.kind.equals("modpack") ? "Modpack" : "Mod", 11, true, ACCENT));

        TextView desc = tv(p.desc, 12, false, MUTED);
        desc.setPadding(0, dp(10), 0, dp(10));
        card.addView(desc);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(btns, new LinearLayout.LayoutParams(-1, dp(50)));

        Button install = button(p.kind.equals("modpack") ? "INSTALL PACK" : "INSTALL MOD");
        Button page = darkButton("PAGE");
        btns.addView(install, new LinearLayout.LayoutParams(0, -1, 1));
        btns.addView(space(dp(8), 1));
        btns.addView(page, new LinearLayout.LayoutParams(0, -1, 1));

        page.setOnClickListener(v -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(p.url))); } catch(Exception ignored) {}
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
        String version = cleanMcVersion(versionSpinner.getSelectedItem().toString());
        String loader = cleanLoader(loaderSpinner.getSelectedItem().toString());

        ArrayList<Project> first = searchModrinthOnce(type, q, version, loader);
        if (first.size() > 0) return first;

        // Sonuç yoksa kullanıcıyı köle etmeyelim: önce loader filtresini kaldır.
        if (!loader.equals("any")) {
            ArrayList<Project> second = searchModrinthOnce(type, q, version, "any");
            if (second.size() > 0) return second;
        }

        // Hâlâ yoksa sürüm filtresini de kaldır.
        ArrayList<Project> third = searchModrinthOnce(type, q, "", "any");
        return third;
    }

    private ArrayList<Project> searchModrinthOnce(String type, String q, String version, String loader) throws Exception {
        String facets = "[[\"project_type:" + type + "\"]";
        if (version.length() > 0 && !version.equals("any")) facets += ",[\"versions:" + version + "\"]";
        if (loader.length() > 0 && !loader.equals("any")) facets += ",[\"categories:" + loader + "\"]";
        facets += "]";

        String url = "https://api.modrinth.com/v2/search?limit=30&index=downloads&query=" +
                URLEncoder.encode(q, "UTF-8") + "&facets=" + URLEncoder.encode(facets, "UTF-8");

        JSONObject obj = new JSONObject(http(url));
        JSONArray hits = obj.getJSONArray("hits");
        ArrayList<Project> out = new ArrayList<>();
        for (int i = 0; i < hits.length(); i++) {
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
        String version = cleanMcVersion(versionSpinner.getSelectedItem().toString());
        String loader = cleanLoader(loaderSpinner.getSelectedItem().toString());

        String result = tryDownloadProject(p, version, loader);
        if (result != null) return result;

        if (!loader.equals("any")) {
            result = tryDownloadProject(p, version, "any");
            if (result != null) return result;
        }

        result = tryDownloadProject(p, "", "any");
        if (result != null) return result;

        throw new RuntimeException("Uygun dosya bulunamadı. Başka sürüm/loader dene.");
    }

    private String tryDownloadProject(Project p, String version, String loader) throws Exception {
        String url = "https://api.modrinth.com/v2/project/" + URLEncoder.encode(p.id, "UTF-8") + "/version?";
        if (version.length() > 0 && !version.equals("any")) url += "game_versions=" + URLEncoder.encode("[\"" + version + "\"]", "UTF-8") + "&";
        if (loader.length() > 0 && !loader.equals("any")) url += "loaders=" + URLEncoder.encode("[\"" + loader + "\"]", "UTF-8");

        JSONArray arr = new JSONArray(http(url));
        String want = p.kind.equals("modpack") ? ".mrpack" : ".jar";

        for (int i = 0; i < arr.length(); i++) {
            JSONArray files = arr.getJSONObject(i).getJSONArray("files");
            for (int j = 0; j < files.length(); j++) {
                JSONObject f = files.getJSONObject(j);
                String name = f.optString("filename");
                if (name.toLowerCase(Locale.ROOT).endsWith(want)) {
                    File dir = p.kind.equals("modpack") ? getDir("modpacks") : getDir("mods");
                    File out = new File(dir, name);
                    download(f.optString("url"), out);
                    return "İndirildi: " + out.getName();
                }
            }
        }
        return null;
    }

    private void showSettings() {
        clear("Settings", "Runtime ve profil ayarları");

        ScrollView sv = new ScrollView(this);
        LinearLayout box = vertical();
        sv.addView(box);
        content.addView(sv, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout p = panel();
        p.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.addView(p, lp(-1, -2, 0, 0, 0, dp(10)));

        p.addView(tv("Oyuncu adı", 13, true, TEXT));
        EditText name = input("Oyuncu adın");
        name.setText(prefs.getString("username", "Oyuncu"));
        p.addView(name, new LinearLayout.LayoutParams(-1, dp(54)));

        p.addView(tv("Runtime package", 13, true, TEXT));
        EditText pkg = input("net.kdt.pojavlaunch");
        pkg.setText(prefs.getString("runtime_pkg", "net.kdt.pojavlaunch"));
        p.addView(pkg, new LinearLayout.LayoutParams(-1, dp(54)));

        Button save = button("SAVE SETTINGS");
        p.addView(save, new LinearLayout.LayoutParams(-1, dp(54)));
        save.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String rp = pkg.getText().toString().trim();
            if (n.length() == 0) n = "Oyuncu";
            if (rp.length() == 0) rp = "net.kdt.pojavlaunch";
            prefs.edit().putString("username", n).putString("runtime_pkg", rp).apply();
            profileName.setText(n);
            Toast.makeText(this, "Kaydedildi", Toast.LENGTH_SHORT).show();
        });

        addMini(box, "Hazır runtime örnekleri", "PojavLauncher genelde net.kdt.pojavlaunch paket adını kullanır. Mojo/Zalith vb. farklıysa package adını buraya yaz.");
        addMini(box, "PLAY mantığı", "Buton Minecraft'ı kendi içinde çalıştırmaz; seçili runtime uygulamasını açar ve seçili sürüm/loader bilgisini extra olarak gönderir.");
    }

    private File getDir(String name) {
        File base = new File(getExternalFilesDir(null), ".civvikkus/" + name);
        base.mkdirs();
        return base;
    }

    private int countFiles(String folder, String suffix) {
        File[] files = getDir(folder).listFiles();
        int c = 0;
        if (files != null) for (File f : files) if (f.getName().toLowerCase().endsWith(suffix)) c++;
        return c;
    }

    private Spinner spinner(String[] arr) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, arr);
        sp.setAdapter(ad);
        sp.setBackground(round(PANEL3, dp(14), Color.rgb(43, 88, 66), 2));
        return sp;
    }

    private EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setBackground(round(PANEL3, dp(14), Color.rgb(43, 88, 66), 2));
        e.setPadding(dp(14), 0, dp(14), 0);
        return e;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.BLACK);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(grad(ACCENT, Color.rgb(180, 255, 100), dp(16), ACCENT, 1));
        return b;
    }

    private Button darkButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(TEXT);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(round(PANEL3, dp(16), Color.rgb(43, 88, 66), 2));
        return b;
    }

    private LinearLayout panel() {
        LinearLayout p = vertical();
        p.setBackground(grad(PANEL, PANEL2, dp(18), Color.rgb(38, 72, 58), 2));
        return p;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView message(String s) {
        TextView t = tv(s, 14, true, MUTED);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12), dp(18), dp(12), dp(18));
        return t;
    }

    private TextView error(String s) {
        TextView t = tv(s, 13, false, RED);
        t.setPadding(dp(12), dp(18), dp(12), dp(18));
        return t;
    }

    private TextView tv(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private View space(int w, int h) {
        Space s = new Space(this);
        s.setLayoutParams(new LinearLayout.LayoutParams(w, h));
        return s;
    }

    private LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(l, t, r, b);
        return p;
    }

    private Drawable round(int color, int rad, int strokeColor, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(rad);
        if (stroke > 0) g.setStroke(stroke, strokeColor);
        return g;
    }

    private Drawable grad(int c1, int c2, int rad, int strokeColor, int stroke) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(rad);
        if (stroke > 0) g.setStroke(stroke, strokeColor);
        return g;
    }

    private String abbr(String name) {
        if (name == null || name.length() == 0) return "MR";
        String[] parts = name.replace("[", " ").replace("]", " ").replace(":", " ").split("\\s+");
        if (parts.length >= 2 && parts[0].length() > 0 && parts[1].length() > 0)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private String http(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(url).openConnection();
        c.setRequestProperty("User-Agent", "CivikClientAndroid/23");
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
        c.setRequestProperty("User-Agent", "CivikClientAndroid/23");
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
