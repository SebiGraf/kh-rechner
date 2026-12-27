package at.khrechner.app;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Zeigt die Web-App aus docs/ an. Alles liegt in der App, es gibt keine Verbindung ins Internet. */
public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String START = "https://" + HOST + "/www/index.html";
    private static final int DATEI = 1, SPEICHERN = 2, KAMERA_VIDEO = 3, KAMERA_FOTO = 4;

    private WebView web;
    private ValueCallback<Uri[]> auswahl;
    private PermissionRequest anfrage;
    private Uri foto;
    private String sicherung;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        WebView.setWebContentsDebuggingEnabled((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);

        final WebViewAssetLoader lader = new WebViewAssetLoader.Builder()
                .addPathHandler("/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return lader.shouldInterceptRequest(r.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (HOST.equals(r.getUrl().getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                } catch (ActivityNotFoundException e) {
                    melden("Kein Browser gefunden");
                }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest r) {
                boolean kamera = r.getResources().length == 1
                        && PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r.getResources()[0])
                        && HOST.equals(r.getOrigin().getHost());
                if (!kamera) {
                    r.deny();
                } else if (darfKamera()) {
                    r.grant(r.getResources());
                } else {
                    anfrage = r;
                    requestPermissions(new String[]{Manifest.permission.CAMERA}, KAMERA_VIDEO);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
                fertig(null);
                auswahl = c;
                if (p.isCaptureEnabled()) {
                    if (darfKamera()) fotografieren();
                    else requestPermissions(new String[]{Manifest.permission.CAMERA}, KAMERA_FOTO);
                    return true;
                }
                boolean bild = p.getAcceptTypes().length > 0 && p.getAcceptTypes()[0].startsWith("image");
                oeffnen(bild ? "image/*" : "*/*");
                return true;
            }
        });
        web.addJavascriptInterface(new Bruecke(), "KHApp");
        web.loadUrl(START);
    }

    /** Von der Web-App aufgerufen, um die Sicherung als Datei abzulegen. */
    private class Bruecke {
        @JavascriptInterface
        public void save(String name, String inhalt) {
            runOnUiThread(() -> {
                sicherung = inhalt;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("application/json").putExtra(Intent.EXTRA_TITLE, name);
                starten(i, SPEICHERN, "Speichern geht auf diesem Gerät nicht");
            });
        }
    }

    private boolean darfKamera() {
        return checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void oeffnen(String typ) {
        starten(new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType(typ),
                DATEI, "Keine App zum Auswählen gefunden");
    }

    private void fotografieren() {
        File ordner = new File(getCacheDir(), "fotos");
        ordner.mkdirs();
        File[] alt = ordner.listFiles();
        if (alt != null) for (File f : alt) f.delete();
        foto = FileProvider.getUriForFile(this, "at.khrechner.app.fotos", new File(ordner, System.currentTimeMillis() + ".jpg"));
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, foto)
                .addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        i.setClipData(ClipData.newRawUri("", foto));
        starten(i, DATEI, "Keine Kamera-App gefunden");
    }

    private void starten(Intent i, int nr, String fehler) {
        try {
            startActivityForResult(i, nr);
        } catch (ActivityNotFoundException | SecurityException e) {
            foto = null;
            if (nr == DATEI) fertig(null);
            melden(fehler);
        }
    }

    private void fertig(Uri[] u) {
        if (auswahl != null) auswahl.onReceiveValue(u);
        auswahl = null;
    }

    private void melden(String t) {
        Toast.makeText(this, t, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int nr, String[] p, int[] erg) {
        super.onRequestPermissionsResult(nr, p, erg);
        boolean ja = erg.length > 0 && erg[0] == PackageManager.PERMISSION_GRANTED;
        if (nr == KAMERA_VIDEO && anfrage != null) {
            if (ja) anfrage.grant(anfrage.getResources());
            else anfrage.deny();
            anfrage = null;
        } else if (nr == KAMERA_FOTO) {
            if (ja) {
                fotografieren();
            } else {
                fertig(null);
                melden("Die Kamera ist nicht erlaubt. Du kannst stattdessen ein Bild auswählen.");
            }
        }
    }

    @Override
    protected void onActivityResult(int nr, int erg, Intent d) {
        super.onActivityResult(nr, erg, d);
        if (nr == DATEI) {
            Uri u = erg != RESULT_OK ? null : foto != null ? foto : d == null ? null : d.getData();
            foto = null;
            fertig(u == null ? null : new Uri[]{u});
        } else if (nr == SPEICHERN) {
            if (erg == RESULT_OK && d != null && d.getData() != null && sicherung != null) {
                try (OutputStream o = getContentResolver().openOutputStream(d.getData(), "wt")) {
                    o.write(sicherung.getBytes(StandardCharsets.UTF_8));
                    melden("Datei gespeichert");
                } catch (Exception e) {
                    melden("Die Datei konnte nicht gespeichert werden");
                }
            }
            sicherung = null;
        }
    }

    /** Zurück schließt zuerst ein offenes Fenster, dann den Reiter „Produkte“, dann die App. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("(()=>{const d=document.querySelector('dialog[open]');if(d){d.close();return 1}"
                + "const m=document.getElementById('main');if(m&&m.dataset.tab==='produkte'&&innerWidth<900){document.getElementById('tab-rezept').click();return 1}return 0})()",
                r -> {
                    if (!"1".equals(r)) moveTaskToBack(true);
                });
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
