package my.phonecam;

import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
  private OutputStream out;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    WebView w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setWebChromeClient(new WebChromeClient());
    w.addJavascriptInterface(this, "App");
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
  }

  @JavascriptInterface public void start(String name, String mime) {
    try {
      ContentValues v = new ContentValues();
      v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
      v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
      v.put(MediaStore.MediaColumns.RELATIVE_PATH, "Movies/BeamNG");
      Uri u = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v);
      out = getContentResolver().openOutputStream(u);
    } catch (Exception e) { toast("Не удалось создать файл"); }
  }

  @JavascriptInterface public void chunk(String data) {
    try { if (out != null) out.write(Base64.decode(data, Base64.DEFAULT)); }
    catch (Exception e) { toast("Ошибка записи"); }
  }

  @JavascriptInterface public void stop() {
    try { if (out != null) { out.close(); out = null; toast("Видео в Movies/BeamNG"); } }
    catch (Exception e) { toast("Ошибка записи"); }
  }

  private void toast(String s) {
    runOnUiThread(() -> Toast.makeText(this, s, Toast.LENGTH_LONG).show());
  }
}
