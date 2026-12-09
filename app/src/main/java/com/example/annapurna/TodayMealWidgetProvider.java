package com.example.annapurna;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TodayMealWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    private static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_today_meals);

        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.US);
        String currentDay = dayFormat.format(new Date());

        views.setTextViewText(R.id.tvWidgetTitle, "Today's Meals (" + currentDay + ")");

        Intent intent = new Intent(context, MealPlannerActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widgetContainer, pendingIntent);

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
            List<MealPlanEntity> plans = db.mealPlanDao().getMealPlansForDay(currentDay);

            String breakfast = "None", lunch = "None", snacks = "None", dinner = "None";

            for (MealPlanEntity p : plans) {
                if ("Breakfast".equalsIgnoreCase(p.getMealType())) breakfast = p.getRecipeName();
                else if ("Lunch".equalsIgnoreCase(p.getMealType())) lunch = p.getRecipeName();
                else if ("Snacks".equalsIgnoreCase(p.getMealType())) snacks = p.getRecipeName();
                else if ("Dinner".equalsIgnoreCase(p.getMealType())) dinner = p.getRecipeName();
            }

            views.setTextViewText(R.id.tvWidgetBreakfast, "Breakfast: " + breakfast);
            views.setTextViewText(R.id.tvWidgetLunch, "Lunch: " + lunch);
            views.setTextViewText(R.id.tvWidgetSnacks, "Snacks: " + snacks);
            views.setTextViewText(R.id.tvWidgetDinner, "Dinner: " + dinner);

            appWidgetManager.updateAppWidget(appWidgetId, views);
        }).start();
    }
}
