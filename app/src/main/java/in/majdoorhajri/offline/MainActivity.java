package in.majdoorhajri.offline;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
  private WebView webView;
  private SharedPreferences storage;

  private class StorageBridge {
    @JavascriptInterface
    public String getItem(String key) {
      return storage.getString(key, null);
    }
    @JavascriptInterface
    public boolean setItem(String key, String value) {
      return storage.edit().putString(key, value).commit();
    }
  }

  private class PrintBridge {
    @JavascriptInterface
    public void print() {
      runOnUiThread(() -> {
        if (webView == null) return;
        PrintManager manager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (manager == null) return;
        String jobName = "Majdoor-Hajri-Report";
        manager.print(jobName, webView.createPrintDocumentAdapter(jobName),
            new PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
                .build());
      });
    }
  }

  @Override public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    storage = getSharedPreferences("majdoor_hajri_offline_data", MODE_PRIVATE);
    webView = new WebView(this);
    WebSettings settings = webView.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setDatabaseEnabled(true);
    settings.setAllowFileAccess(true);
    settings.setAllowContentAccess(false);
    webView.addJavascriptInterface(new StorageBridge(), "AndroidStorage");
    webView.addJavascriptInterface(new PrintBridge(), "AndroidPrint");
    webView.setWebViewClient(new WebViewClient());
    setContentView(webView);
    webView.loadUrl("file:///android_asset/index.html");
  }

  @Override public void onBackPressed() {
    if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
  }
}
