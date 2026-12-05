package app.expressiveclock.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import app.expressiveclock.MainActivity
import app.expressiveclock.R
import app.expressiveclock.prayer.PrayerTimesCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.chrono.HijrahDate
import java.util.Locale

class PrayerTimesWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val manager = AppWidgetManager.getInstance(context)
                manager.getAppWidgetIds(android.content.ComponentName(context, javaClass))
                    .forEach { update(context, manager, it) }
            }
        }
    }

    private fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val times = PrayerTimesCalculator.calculate()
        val views = RemoteViews(context.packageName, R.layout.widget_prayer_times).apply {
            setTextViewText(R.id.prayer_date,
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)) +
                    ", " + HijrahDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)) +
                    "   " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
            )
            setTextViewText(R.id.prayer_fajr, times.fajr.format(DateTimeFormatter.ofPattern("HH:mm")))
            setTextViewText(R.id.prayer_dhuhr, times.dhuhr.format(DateTimeFormatter.ofPattern("HH:mm")))
            setTextViewText(R.id.prayer_asr, times.asr.format(DateTimeFormatter.ofPattern("HH:mm")))
            setTextViewText(R.id.prayer_maghrib, times.maghrib.format(DateTimeFormatter.ofPattern("HH:mm")))
            setTextViewText(R.id.prayer_isha, times.isha.format(DateTimeFormatter.ofPattern("HH:mm")))
            setOnClickPendingIntent(
                R.id.prayer_widget_root,
                PendingIntent.getActivity(
                    context, 7100 + id, Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        }
        manager.updateAppWidget(id, views)
    }
}
