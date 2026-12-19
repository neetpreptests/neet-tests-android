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
                when (intent?.getStringExtra("section")) {
                    "progress" -> view.evaluateJavascript("document.getElementById('tb4')?.click();window.scrollTo(0,0);", null)
                    "scores" -> view.evaluateJavascript("document.getElementById('tb3')?.click();window.scrollTo(0,0);", null)
                    "next" -> view.evaluateJavascript("document.getElementById('tb1')?.click();document.querySelector('.t.cur')?.scrollIntoView({behavior:'smooth',block:'center'});document.querySelector('.t.cur [data-o]')?.click();", null)
                    "home" -> view.evaluateJavascript("window.scrollTo(0,0);", null)
                }
            }
        }
        web.loadUrl("https://neetpreptests.github.io/neet-tests/")
    }
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val js = when (intent.getStringExtra("section")) {
            "progress" -> "document.getElementById('tb4')?.click();window.scrollTo(0,0);"
            "scores" -> "document.getElementById('tb3')?.click();window.scrollTo(0,0);"
            "next" -> "document.getElementById('tb1')?.click();document.querySelector('.t.cur')?.scrollIntoView({behavior:'smooth',block:'center'});document.querySelector('.t.cur [data-o]')?.click();"
            else -> "window.scrollTo(0,0);"
        }
        if (this::web.isInitialized) web.evaluateJavascript(js, null)
    }
    override fun onBackPressed() {
        if (this::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
    companion object {
        private val POLL_SCRIPT = """
          (function(){
            if(window.__neetNativePoll) return; window.__neetNativePoll=true;
            function send(){try{
              var scores=JSON.parse(localStorage.getItem('neet-scores')||'{}');
              var prep=JSON.parse(localStorage.getItem('neet-prep')||'{}');
              var keys=Object.keys(scores).filter(function(k){return /^\d+$/.test(k)&&scores[k]!==''&&Number.isFinite(Number(scores[k]))&&Number(scores[k])>=0&&Number(scores[k])<=720}).map(Number).sort(function(a,b){return a-b;});
              var today=new Date();today=new Date(today.getFullYear(),today.getMonth(),today.getDate());var due=-1;if(window.T){for(var q=0;q<T.length;q++)if(T[q].d<=today)due=q;}var streak=0;if(due>=0&&keys.indexOf(due)!==-1){for(var i=due;i>=0&&keys.indexOf(i)!==-1;i--)streak++;}
              var nx=document.getElementById('nx'),wh=document.getElementById('wh');
              var current=document.querySelector('.t.cur'), next=current?current.querySelector('.ttl')?.innerText:'All tests completed';
              var chapters=current?Array.from(current.querySelectorAll('.sub3')).map(function(x){return x.innerText.replace(/\s+/g,' ').trim()}).join(' · '):'';
              var curId=current?parseInt(current.id.substring(1),10):-1;var sections=(window.neetSections&&curId>=0)?window.neetSections(curId):[];
              var last=keys.length?keys[keys.length-1]:-1;
              var prevName=last>=0?(document.querySelector('#t'+last+' .ttl')?.innerText||('Test '+(last+1))):'No scored test yet';
              var prevScore=last>=0?String(scores[String(last)]):'—';
              var prepared=Object.keys(prep).filter(function(k){return !!prep[k]}).length;
              NeetNative.update(JSON.stringify({done:keys.length,streak:streak,prepared:prepared,total:(window.TOTCH||96),sections:sections,next:next||'Open planner',date:(wh&&wh.innerText.trim())||'See planner',chapters:chapters,previous:prevName,previousScore:prevScore}));
            }catch(e){}}
            send();setInterval(send,4000);
          })();
        """.trimIndent()
    }
}

class WidgetBridge(private val context: Context) {
    @JavascriptInterface fun update(raw: String) {
        try {
            val j = JSONObject(raw)
            val p = context.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
            val newSections = j.optJSONArray("sections")?.toString() ?: "[]"
            val sectionsChanged = p.getString("sections", "") != newSections
            p.edit().putString("sections", newSections).putInt("done", j.optInt("done", 0)).putInt("prepared", j.optInt("prepared", 0))
                .putInt("total", j.optInt("total", 96)).putString("next", j.optString("next", "Next test"))
                .putString("date", j.optString("date", "Open planner"))
                .putInt("scores", j.optInt("done", 0)).putInt("streak", j.optInt("streak", 0))
                .putString("chapters", j.optString("chapters", ""))
                .putString("previous", j.optString("previous", "No scored test yet"))
                .putString("previousScore", j.optString("previousScore", "—")).apply()
            updateAllWidgets(context)
            if (sectionsChanged) {
                val mgr = AppWidgetManager.getInstance(context)
                val nIds = mgr.getAppWidgetIds(ComponentName(context, NextTestWidget::class.java))
                if (nIds.isNotEmpty()) mgr.notifyAppWidgetViewDataChanged(nIds, R.id.widgetList)
            }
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
