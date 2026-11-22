package com.example.clock

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb

/**
 * AppWidgetProvider pre zobrazenie digitálneho času a dátumu.
 * Využíva komponent TextClock v RemoteViews, ktorý funguje kompletne offline
 * a automaticky synchronizuje čas a dátum s operačným systémom zariadenia.
 */
class DigitalClockWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            WidgetConfigActivity.deleteWidgetConfig(context, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
        ) {
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val timeSize = WidgetConfigActivity.loadTimeSize(context, appWidgetId)
            val dateSize = WidgetConfigActivity.loadDateSize(context, appWidgetId)
            val bgColor = WidgetConfigActivity.loadBgColor(context, appWidgetId)
            val textColor = WidgetConfigActivity.loadTextColor(context, appWidgetId)

            // Dynamický výpočet presnej šírky a výšky v dp na základe veľkosti písma času a dátumu
            val calculatedWidthDp = ((timeSize * 4.8f) + 24f).toInt().coerceIn(120, 600)
            val calculatedHeightDp = (((timeSize * 1.2f) + (dateSize * 1.4f)) + 24f).toInt().coerceIn(60, 300)

            val options = Bundle().apply {
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, calculatedWidthDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, calculatedWidthDp + 150)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, calculatedHeightDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, calculatedHeightDp + 100)
            }
            appWidgetManager.updateAppWidgetOptions(appWidgetId, options)

            val views = RemoteViews(context.packageName, R.layout.widget_digital_clock).apply {
                setOnClickPendingIntent(R.id.widget_container, pendingIntent)
                setTextViewTextSize(R.id.clock_time, TypedValue.COMPLEX_UNIT_SP, timeSize)
                setTextViewTextSize(R.id.clock_date, TypedValue.COMPLEX_UNIT_SP, dateSize)
                setInt(R.id.widget_container, "setBackgroundColor", bgColor.toArgb())
                setTextColor(R.id.clock_time, textColor.toArgb())
                setTextColor(R.id.clock_date, textColor.toArgb())
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
