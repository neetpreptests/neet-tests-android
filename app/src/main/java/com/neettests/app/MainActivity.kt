package com.neettests.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.databaseEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.javaScriptCanOpenWindowsAutomatically = true
        web.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        web.addJavascriptInterface(WidgetBridge(this), "NeetNative")
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                view.evaluateJavascript(POLL_SCRIPT, null)
            }
        }
        web.loadUrl("https://neetpreptests.github.io/neet-tests/")
    }
    override fun onBackPressed() {
        if (this::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
    companion object {
        private val POLL_SCRIPT = """
          (function(){
            if(window.__neetNativePoll) return; window.__neetNativePoll=true;
            function send(){try{
              var done=JSON.parse(localStorage.getItem('neet-done')||'{}');
              var prep=JSON.parse(localStorage.getItem('neet-prep')||'{}');
              var scores=JSON.parse(localStorage.getItem('neet-scores')||'{}');
              var nx=document.getElementById('nx'); var wh=document.getElementById('wh');
              var total=81, prepared=Object.keys(prep).filter(function(k){return !!prep[k]}).length;
              var completed=Object.keys(done).filter(function(k){return !!done[k] && /^\d+$/.test(k)}).map(Number).sort(function(a,b){return a-b;});
              var streak=0;
              if(completed.length){var last=completed[completed.length-1]; for(var i=last;i>=0 && !!done[String(i)];i--) streak++;}
              var next=(nx&&nx.innerText.trim())||'Open planner to load next test';
              var date=(wh&&wh.innerText.trim())||'See planner';
              NeetNative.update(JSON.stringify({done:completed.length,streak:streak,prepared:prepared,total:total,next:next,date:date,scores:Object.keys(scores).length}));
            }catch(e){}}
            send(); setInterval(send,4000);
          })();
        """.trimIndent()
    }
}

class WidgetBridge(private val context: Context) {
    @JavascriptInterface fun update(raw: String) {
        try {
            val j = JSONObject(raw)
            val p = context.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
            p.edit().putInt("done", j.optInt("done", 0)).putInt("prepared", j.optInt("prepared", 0))
                .putInt("total", j.optInt("total", 81)).putString("next", j.optString("next", "Next test"))
                .putString("date", j.optString("date", "Open planner"))
                .putInt("scores", j.optInt("scores", 0)).putInt("streak", j.optInt("streak", 0)).apply()
            updateAllWidgets(context)
        } catch (_: Exception) { }
    }
}


fun updateAllWidgets(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    listOf(CountdownWidget::class.java, ProgressWidget::class.java, StreakWidget::class.java, NextTestWidget::class.java).forEach {
        val ids = manager.getAppWidgetIds(ComponentName(context, it))
        if (ids.isNotEmpty()) it.getMethod("update", Context::class.java, AppWidgetManager::class.java, IntArray::class.java)
            .invoke(null, context, manager, ids)
    }
}
