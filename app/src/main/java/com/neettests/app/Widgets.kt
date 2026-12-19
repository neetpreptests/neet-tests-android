package com.neettests.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

class CountdownWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.countdown(c, m, ids)
    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, newOptions: android.os.Bundle) = WidgetUi.countdown(c, m, intArrayOf(id))
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.countdown(c, m, ids) }
}
class ProgressWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.progress(c, m, ids)
    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, newOptions: android.os.Bundle) = WidgetUi.progress(c, m, intArrayOf(id))
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.progress(c, m, ids) }
}
class StreakWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.streak(c, m, ids)
    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, newOptions: android.os.Bundle) = WidgetUi.streak(c, m, intArrayOf(id))
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.streak(c, m, ids) }
}
class NextTestWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.next(c, m, ids)
    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, newOptions: android.os.Bundle) {
        WidgetUi.next(c, m, intArrayOf(id))
        m.notifyAppWidgetViewDataChanged(id, R.id.widgetList)
    }
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.next(c, m, ids) }
}

object WidgetUi {
    private fun base(c: Context, layout: Int, section: String): RemoteViews {
        val rv = RemoteViews(c.packageName, layout)
        val i = Intent(c, MainActivity::class.java).putExtra("section", section)
        val pi = PendingIntent.getActivity(c, section.hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        rv.setOnClickPendingIntent(R.id.widgetRoot, pi)
        return rv
    }
    fun countdown(c: Context, m: AppWidgetManager, ids: IntArray) {
        val now = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }; val exam = Calendar.getInstance().apply { set(2027, Calendar.MAY, 2, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
        val days = ((exam.timeInMillis - now.timeInMillis).coerceAtLeast(0) / 86400000L).toInt()
        val rv = base(c, R.layout.widget_countdown, "home")
        rv.setTextViewText(R.id.widgetValue, days.toString())
        rv.setTextViewText(R.id.widgetSub, "DAYS TO NEET · 2 MAY 2027*")
        ids.forEach { id ->
            val opts = m.getAppWidgetOptions(id)
            val wide = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150) >= 220
            val tall = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90) >= 130
            val size = if (wide && tall) 25f else if (wide || tall) 21f else 17f
            try { rv.setTextViewTextSize(R.id.widgetValue, 2, size) } catch (_: Exception) {}
            m.updateAppWidget(id, rv)
        }
    }
    fun progress(c: Context, m: AppWidgetManager, ids: IntArray) {
        val p = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
        val n = p.getInt("prepared", 0); val total = p.getInt("total", 96).coerceAtLeast(1)
        val pct = (n * 100 / total).coerceIn(0, 100)
        val rv = base(c, R.layout.widget_progress, "progress")
        rv.setTextViewText(R.id.widgetValue, "$pct%")
        rv.setTextViewText(R.id.widgetSub, "$n / $total chapters marked prepared")
        ids.forEach { id ->
            val opts = m.getAppWidgetOptions(id)
            val wide = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150) >= 220
            val tall = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90) >= 130
            val size = if (wide && tall) 25f else if (wide || tall) 21f else 17f
            try { rv.setTextViewTextSize(R.id.widgetValue, 2, size) } catch (_: Exception) {}
            m.updateAppWidget(id, rv)
        }
    }
    fun streak(c: Context, m: AppWidgetManager, ids: IntArray) {
        val streak = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE).getInt("streak", 0)
        val rv = base(c, R.layout.widget_streak, "scores")
        rv.setTextViewText(R.id.widgetValue, "$streak tests")
        rv.setTextViewText(R.id.widgetSub, "CONSECUTIVE SCORED TESTS")
        val previous = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
        rv.setTextViewText(R.id.widgetExtra, "Previous: " + previous.getString("previous", "No scored test yet"))
        rv.setTextViewText(R.id.widgetScore, "Score: " + previous.getString("previousScore", "—") + " / 720")
        ids.forEach { id ->
            val opts = m.getAppWidgetOptions(id)
            val wide = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150) >= 220
            val tall = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90) >= 130
            val size = if (wide && tall) 25f else if (wide || tall) 21f else 17f
            try { rv.setTextViewTextSize(R.id.widgetValue, 2, size) } catch (_: Exception) {}
            rv.setViewVisibility(R.id.widgetExtra, if (wide && tall) android.view.View.VISIBLE else android.view.View.GONE)
            rv.setViewVisibility(R.id.widgetScore, if (wide && tall) android.view.View.VISIBLE else android.view.View.GONE)
            m.updateAppWidget(id, rv)
        }
    }
    fun next(c: Context, m: AppWidgetManager, ids: IntArray) {
        val p = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
        val rv = base(c, R.layout.widget_next, "next")
        rv.setTextViewText(R.id.widgetValue, p.getString("next", "Open planner to load next test"))
        rv.setTextViewText(R.id.widgetSub, p.getString("date", "Your next test"))
        val tpl = PendingIntent.getActivity(c, "next-list".hashCode(), Intent(c, MainActivity::class.java).putExtra("section", "next"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        ids.forEach { id ->
            val svc = Intent(c, ChapterListService::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            svc.data = android.net.Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME))
            rv.setRemoteAdapter(R.id.widgetList, svc)
            rv.setPendingIntentTemplate(R.id.widgetList, tpl)
            val opts = m.getAppWidgetOptions(id)
            val wide = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150) >= 220
            val tall = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90) >= 130
            val size = if (wide && tall) 25f else if (wide || tall) 21f else 17f
            try { rv.setTextViewTextSize(R.id.widgetValue, 2, size) } catch (_: Exception) {}
            m.updateAppWidget(id, rv)
        }
    }
}
