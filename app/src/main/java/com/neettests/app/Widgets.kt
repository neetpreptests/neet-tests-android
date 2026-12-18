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
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.countdown(c, m, ids) }
}
class ProgressWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.progress(c, m, ids)
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.progress(c, m, ids) }
}
class StreakWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.streak(c, m, ids)
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.streak(c, m, ids) }
}
class NextTestWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.next(c, m, ids)
    companion object { @JvmStatic fun update(c: Context, m: AppWidgetManager, ids: IntArray) = WidgetUi.next(c, m, ids) }
}

object WidgetUi {
    private fun base(c: Context, layout: Int): RemoteViews {
        val rv = RemoteViews(c.packageName, layout)
        val i = Intent(c, MainActivity::class.java)
        val pi = PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        rv.setOnClickPendingIntent(R.id.widgetRoot, pi)
        return rv
    }
    fun countdown(c: Context, m: AppWidgetManager, ids: IntArray) {
        val now = Calendar.getInstance(); val exam = Calendar.getInstance().apply { set(2027, Calendar.MAY, 2, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
        val days = ((exam.timeInMillis - now.timeInMillis).coerceAtLeast(0) / 86400000L).toInt()
        val rv = base(c, R.layout.widget_countdown)
        rv.setTextViewText(R.id.widgetValue, days.toString())
        rv.setTextViewText(R.id.widgetSub, "DAYS TO NEET · 2 MAY 2027*")
        ids.forEach { m.updateAppWidget(it, rv) }
    }
    fun progress(c: Context, m: AppWidgetManager, ids: IntArray) {
        val p = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
        val n = p.getInt("prepared", 0); val total = p.getInt("total", 81).coerceAtLeast(1)
        val pct = (n * 100 / total).coerceIn(0, 100)
        val rv = base(c, R.layout.widget_progress)
        rv.setTextViewText(R.id.widgetValue, "$pct%")
        rv.setTextViewText(R.id.widgetSub, "$n / $total chapters marked prepared")
        ids.forEach { m.updateAppWidget(it, rv) }
    }
    fun streak(c: Context, m: AppWidgetManager, ids: IntArray) {
        val streak = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE).getInt("streak", 0)
        val rv = base(c, R.layout.widget_streak)
        rv.setTextViewText(R.id.widgetValue, "$streak tests")
        rv.setTextViewText(R.id.widgetSub, "CONSECUTIVE TESTS COMPLETED")
        ids.forEach { m.updateAppWidget(it, rv) }
    }
    fun next(c: Context, m: AppWidgetManager, ids: IntArray) {
        val p = c.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
        val rv = base(c, R.layout.widget_next)
        rv.setTextViewText(R.id.widgetValue, p.getString("next", "Open planner to load next test"))
        rv.setTextViewText(R.id.widgetSub, p.getString("date", "Your next test"))
        ids.forEach { m.updateAppWidget(it, rv) }
    }
}
