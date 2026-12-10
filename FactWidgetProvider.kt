package in.weirddrop.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class FactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, FactWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { id ->
                val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val next = (prefs.getInt(KEY_INDEX, 0) + 1) % FactBank.facts.size
                prefs.edit().putInt(KEY_INDEX, next).apply()
                updateOne(context, manager, id)
            }
        }
    }

    companion object {
        const val ACTION_NEXT = "in.weirddrop.app.NEXT_FACT"
        private const val PREFS = "weirddrop_widget"
        private const val KEY_INDEX = "fact_index"

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, FactWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { id ->
                val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val next = (prefs.getInt(KEY_INDEX, -1) + 1) % FactBank.facts.size
                prefs.edit().putInt(KEY_INDEX, next).apply()
                updateOne(context, manager, id)
            }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val index = prefs.getInt(KEY_INDEX, 0).mod(FactBank.facts.size)
            val fact = FactBank.facts[index]
            val views = RemoteViews(context.packageName, R.layout.fact_widget)
            views.setTextViewText(R.id.subject, fact.subject)
            views.setTextViewText(R.id.fact_title, fact.title)
            views.setTextViewText(R.id.fact_body, fact.body)
            views.setTextViewText(R.id.source, fact.source)

            val nextIntent = Intent(context, FactWidgetProvider::class.java).apply { action = ACTION_NEXT }
            val nextPending = PendingIntent.getBroadcast(
                context, id, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.next_button, nextPending)

            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            if (launchIntent != null) {
                val launchPending = PendingIntent.getActivity(
                    context, id + 10000, launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, launchPending)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
