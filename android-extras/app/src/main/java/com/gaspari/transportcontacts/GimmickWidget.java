package com.gaspari.transportcontacts;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Home-screen widget: "Find carrier" and "Distros" buttons plus the most recently opened
 * carriers. Each tap opens the app at that screen through a gimmick:// link, which the web
 * app handles (see handleLink in www/js/app.js).
 *
 * The recent list is written by the web app with the Preferences plugin, which stores it in
 * the "CapacitorStorage" shared preferences under the key "widget_recent" as JSON:
 * [{"s": "SCAC", "n": "Carrier name"}, ...]
 */
public class GimmickWidget extends AppWidgetProvider {

    private static final int[] RECENT_IDS = {R.id.gw_r1, R.id.gw_r2, R.id.gw_r3, R.id.gw_r4};

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id, build(ctx));
        }
    }

    public static void refreshAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, GimmickWidget.class));
        if (ids == null || ids.length == 0) return;
        RemoteViews views = build(ctx);
        for (int id : ids) {
            mgr.updateAppWidget(id, views);
        }
    }

    private static PendingIntent link(Context ctx, String url, int requestCode) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url), ctx, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(ctx, requestCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.gimmick_widget);
        v.setOnClickPendingIntent(R.id.gw_head, link(ctx, "gimmick://lookup", 1));
        v.setOnClickPendingIntent(R.id.gw_find, link(ctx, "gimmick://lookup?focus=1", 2));
        v.setOnClickPendingIntent(R.id.gw_distros, link(ctx, "gimmick://distros", 3));

        JSONArray recent;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
            recent = new JSONArray(prefs.getString("widget_recent", "[]"));
        } catch (Exception e) {
            recent = new JSONArray();
        }

        int shown = 0;
        for (int k = 0; k < RECENT_IDS.length; k++) {
            JSONObject o = recent.optJSONObject(k);
            String scac = (o == null) ? "" : o.optString("s", "");
            if (scac.isEmpty()) {
                v.setViewVisibility(RECENT_IDS[k], View.GONE);
                continue;
            }
            String name = o.optString("n", "");
            v.setTextViewText(RECENT_IDS[k], name.isEmpty() ? scac : scac + "  ·  " + name);
            v.setViewVisibility(RECENT_IDS[k], View.VISIBLE);
            v.setOnClickPendingIntent(RECENT_IDS[k], link(ctx, "gimmick://carrier/" + Uri.encode(scac), 10 + k));
            shown++;
        }
        v.setViewVisibility(R.id.gw_recent_label, shown == 0 ? View.GONE : View.VISIBLE);
        v.setViewVisibility(R.id.gw_empty, shown == 0 ? View.VISIBLE : View.GONE);
        return v;
    }
}
