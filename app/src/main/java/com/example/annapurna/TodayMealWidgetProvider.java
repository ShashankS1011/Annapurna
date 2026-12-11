// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TodayMealWidgetProvider extends AppWidgetProvider {

    public static void sendRefreshBroadcast(Context context) {
        Context appContext = context.getApplicationContext();
        AppWidgetManager manager = AppWidgetManager.getInstance(appContext);
        ComponentName componentName = new ComponentName(appContext, TodayMealWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(componentName);
        if (ids != null && ids.length > 0) {
            Intent updateIntent = new Intent(appContext, TodayMealWidgetProvider.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            appContext.sendBroadcast(updateIntent);
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        final PendingResult pendingResult = goAsync();
        Context appContext = context.getApplicationContext();

        Runnable work = () -> {
            try {
                Date now = new Date();
                String queryDay = new SimpleDateFormat("EEEE", Locale.US).format(now);
                String displayDay = new SimpleDateFormat("EEEE", Locale.getDefault()).format(now);

                AppDatabase db = AppDatabase.getInstance(appContext);
                List<MealPlanEntity> plans = db.mealPlanDao().getMealPlansForDay(queryDay);

                String noneLabel = appContext.getString(R.string.widget_none);
                String breakfast = noneLabel, lunch = noneLabel, snacks = noneLabel, dinner = noneLabel;

                for (MealPlanEntity p : plans) {
                    if ("Breakfast".equalsIgnoreCase(p.getMealType())) breakfast = p.getRecipeName();
                    else if ("Lunch".equalsIgnoreCase(p.getMealType())) lunch = p.getRecipeName();
                    else if ("Snacks".equalsIgnoreCase(p.getMealType())) snacks = p.getRecipeName();
                    else if ("Dinner".equalsIgnoreCase(p.getMealType())) dinner = p.getRecipeName();
                }

                Intent intent = new Intent(appContext, MealPlannerActivity.class);
                PendingIntent pendingIntent = PendingIntent.getActivity(
                        appContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                String selectedTheme = ThemeHelper.getSavedKitchenTheme(appContext);
                int widgetBgRes = R.drawable.bg_widget_kesar;
                if (ThemeHelper.THEME_TULSI.equals(selectedTheme)) widgetBgRes = R.drawable.bg_widget_tulsi;
                else if (ThemeHelper.THEME_MITTI.equals(selectedTheme)) widgetBgRes = R.drawable.bg_widget_mitti;
                else if (ThemeHelper.THEME_MASALA.equals(selectedTheme)) widgetBgRes = R.drawable.bg_widget_masala;
                else if (ThemeHelper.THEME_HALDI.equals(selectedTheme)) widgetBgRes = R.drawable.bg_widget_haldi;

                for (int appWidgetId : appWidgetIds) {
                    RemoteViews views = new RemoteViews(appContext.getPackageName(), R.layout.widget_today_meals);
                    views.setInt(R.id.widgetContainer, "setBackgroundResource", widgetBgRes);
                    views.setTextViewText(R.id.tvWidgetTitle, appContext.getString(R.string.widget_title_format, displayDay));
                    views.setOnClickPendingIntent(R.id.widgetContainer, pendingIntent);
                    views.setTextViewText(R.id.tvWidgetBreakfast, appContext.getString(R.string.widget_breakfast_format, breakfast));
                    views.setTextViewText(R.id.tvWidgetLunch, appContext.getString(R.string.widget_lunch_format, lunch));
                    views.setTextViewText(R.id.tvWidgetSnacks, appContext.getString(R.string.widget_snacks_format, snacks));
                    views.setTextViewText(R.id.tvWidgetDinner, appContext.getString(R.string.widget_dinner_format, dinner));
                    appWidgetManager.updateAppWidget(appWidgetId, views);
                }
            } finally {
                pendingResult.finish();
            }
        };

        if (appContext instanceof AnnapurnaApp) {
            ((AnnapurnaApp) appContext).getDiskIOExecutor().execute(work);
        } else {
            new Thread(work).start();
        }
    }
}
