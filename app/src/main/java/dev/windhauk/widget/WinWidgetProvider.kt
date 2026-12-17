package dev.windhauk.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import dev.windhauk.MainActivity
import dev.windhauk.R
import dev.windhauk.data.Store

class WinWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> render(context, appWidgetManager, id) }
    }

    companion object {

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, WinWidgetProvider::class.java)
            )
            ids.forEach { id -> render(context, manager, id) }
        }

        private fun render(context: Context, manager: AppWidgetManager, id: Int) {
            val store = Store(context)
            val views = RemoteViews(context.packageName, R.layout.widget_win)

            val open = store.tasks().filterNot { it.done }
            val memories = store.memory().size

            val status = when {
                open.size == 1 -> "1 tache ouverte"
                open.size > 1 -> "${open.size} taches ouvertes"
                memories > 0 -> "$memories souvenirs"
                else -> "Disponible"
            }

            val line = open.firstOrNull()?.title
                ?: if (store.history().isEmpty()) "Dis-moi ce que tu veux faire."
                else "Reprendre la conversation."

            views.setTextViewText(R.id.widget_status, status)
            views.setTextViewText(R.id.widget_line, line)
            views.setOnClickPendingIntent(R.id.widget_root, openApp(context, "home", 10))
            views.setOnClickPendingIntent(R.id.widget_chat, openApp(context, "chat", 11))
            views.setOnClickPendingIntent(R.id.widget_tasks, openApp(context, "tasks", 12))

            manager.updateAppWidget(id, views)
        }

        private fun openApp(context: Context, destination: String, code: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_DESTINATION, destination)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                code,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
