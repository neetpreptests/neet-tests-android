package com.neettests.app

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.TypedValue
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import org.json.JSONArray

/** Scrollable, never-truncated chapter list for the "Next test" widget. */
class ChapterListService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        ChapterListFactory(
            applicationContext,
            intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        )
}

class ChapterListFactory(private val ctx: Context, private val widgetId: Int) :
    RemoteViewsService.RemoteViewsFactory {

    private class Row(val text: String, val header: Boolean, val color: Int)

    private var rows: List<Row> = emptyList()
    private var textSize = 12f
    private var headSize = 13f

    override fun onCreate() {}
    override fun onDestroy() {}
    override fun onDataSetChanged() { load() }
    override fun getCount(): Int = rows.size
    override fun getViewTypeCount(): Int = 2
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true
    override fun getLoadingView(): RemoteViews? = null

    private fun subjectColor(name: String): Int = when (name) {
        "Botany" -> Color.parseColor("#FF7CC9")
        "Zoology" -> Color.parseColor("#FFB84D")
        "Physics" -> Color.parseColor("#7F97FF")
        "Chemistry" -> Color.parseColor("#37D2A6")
        else -> Color.WHITE
    }

    private fun load() {
        try {
            val opts = AppWidgetManager.getInstance(ctx).getAppWidgetOptions(widgetId)
            val w = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150)
            val h = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90)
            val big = w >= 220 && h >= 130
            val mid = w >= 220 || h >= 130
            textSize = if (big) 14f else if (mid) 12.5f else 11f
            headSize = textSize + 1f
        } catch (_: Exception) {}
        val out = ArrayList<Row>()
        val p = ctx.getSharedPreferences("neet_widget_data", Context.MODE_PRIVATE)
        try {
            val arr = JSONArray(p.getString("sections", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val sec = arr.getJSONArray(i)
                val name = sec.getString(0)
                val list = sec.getJSONArray(1)
                if (list.length() == 0) continue
                val col = subjectColor(name)
                out.add(Row(name + " (" + list.length() + ")", true, col))
                for (k in 0 until list.length()) out.add(Row("\u2022 " + list.getString(k), false, Color.WHITE))
            }
        } catch (_: Exception) {}
        if (out.isEmpty()) {
            val fallback = p.getString("chapters", "") ?: ""
            out.add(Row(if (fallback.isNotEmpty()) fallback else "Open planner for chapter details", false, Color.WHITE))
        }
        rows = out
    }

    override fun getViewAt(position: Int): RemoteViews {
        if (position < 0 || position >= rows.size) return RemoteViews(ctx.packageName, R.layout.widget_chapter_row)
        val r = rows[position]
        val rv = RemoteViews(ctx.packageName, if (r.header) R.layout.widget_chapter_head else R.layout.widget_chapter_row)
        rv.setTextViewText(R.id.chapterText, r.text)
        rv.setTextColor(R.id.chapterText, r.color)
        rv.setTextViewTextSize(R.id.chapterText, TypedValue.COMPLEX_UNIT_SP, if (r.header) headSize else textSize)
        rv.setOnClickFillInIntent(R.id.chapterText, Intent())
        return rv
    }
}
