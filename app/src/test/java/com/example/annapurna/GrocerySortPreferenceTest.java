// SPDX-License-Identifier: MIT
package com.example.annapurna;

import android.os.Looper;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.content.DialogInterface;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowPopupMenu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(application = AnnapurnaApp.class, sdk = 35)
public class GrocerySortPreferenceTest {

    @Test
    public void sortSelectionSurvivesFreshLaunchAndCanBeChangedBack() {
        selectAndReopen(GroceryListActivity.SORT_CATEGORY, R.string.sort_grocery_category);
        selectAndReopen(GroceryListActivity.SORT_AZ, R.string.sort_az);
        selectAndReopen(GroceryListActivity.SORT_DEFAULT, R.string.sort_grocery_default);
    }

    @Test
    public void aisleOrderResetButtonRestoresDefaultOrder() {
        List<String> originalOrder = GroceryMergeAndAisleHelper.loadAisleOrder(
                RuntimeEnvironment.getApplication());
        List<String> customOrder = Arrays.asList(
                "Dairy", "Produce", "General", "Spices", "Grains & Pulses");
        GroceryMergeAndAisleHelper.saveAisleOrder(
                RuntimeEnvironment.getApplication(), customOrder);

        try (ActivityController<GroceryListActivity> controller =
                     Robolectric.buildActivity(GroceryListActivity.class)) {
            GroceryListActivity activity = controller.setup().get();
            GroceryToolsDialogHelper.showAisleOrderDialog(activity, null);

            AlertDialog dialog = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertNotNull(dialog);
            assertNotNull(dialog.getButton(DialogInterface.BUTTON_NEUTRAL));
            dialog.getButton(DialogInterface.BUTTON_NEUTRAL).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            assertEquals(GroceryMergeAndAisleHelper.DEFAULT_AISLE_ORDER,
                    GroceryMergeAndAisleHelper.loadAisleOrder(activity));
        } finally {
            GroceryMergeAndAisleHelper.saveAisleOrder(
                    RuntimeEnvironment.getApplication(), originalOrder);
        }
    }

    @Test
    public void customAisleOrderIsDisplayedAfterFreshActivityLaunch() throws Exception {
        AnnapurnaApp app = (AnnapurnaApp) RuntimeEnvironment.getApplication();
        AppDatabase db = AppDatabase.getInstance(app);
        List<String> originalOrder = GroceryMergeAndAisleHelper.loadAisleOrder(app);
        int[] originalSortMode = {GroceryListActivity.SORT_DEFAULT};
        boolean[] capturedSortMode = {false};
        List<String> customOrder = Arrays.asList(
                "General", "Dairy", "Produce", "Spices", "Grains & Pulses");

        runOffMainThread(db.groceryDao()::deleteAllGroceryItems);
        try {
            GroceryMergeAndAisleHelper.saveAisleOrder(app, customOrder);
            runOffMainThread(() -> {
                db.groceryDao().insertGroceryItem(new GroceryItemEntity("Soap", "Manual"));
                db.groceryDao().insertGroceryItem(new GroceryItemEntity("Milk", "Manual"));
                db.groceryDao().insertGroceryItem(new GroceryItemEntity("Tomato", "Manual"));
            });

            try (ActivityController<GroceryListActivity> controller =
                         Robolectric.buildActivity(GroceryListActivity.class)) {
                GroceryListActivity activity = controller.setup().get();
                awaitItemCount(activity, 3);
                originalSortMode[0] = selectedSortMode(activity);
                capturedSortMode[0] = true;
                selectSortMode(activity, GroceryListActivity.SORT_CATEGORY);
            }

            try (ActivityController<GroceryListActivity> controller =
                         Robolectric.buildActivity(GroceryListActivity.class)) {
                GroceryListActivity activity = controller.setup().get();
                awaitItemCount(activity, 3);

                assertEquals(
                        activity.getString(R.string.desc_sort_grocery_current,
                                activity.getString(R.string.sort_grocery_category)),
                        activity.findViewById(R.id.btnSortGrocery).getContentDescription());
                assertEquals(Arrays.asList(
                                activity.getString(R.string.grocery_category_general),
                                activity.getString(R.string.grocery_category_dairy),
                                activity.getString(R.string.grocery_category_produce)),
                        displayedAisleHeadings(activity));
            }
        } finally {
            GroceryMergeAndAisleHelper.saveAisleOrder(app, originalOrder);
            runOffMainThread(db.groceryDao()::deleteAllGroceryItems);
            if (capturedSortMode[0]) {
                try (ActivityController<GroceryListActivity> controller =
                             Robolectric.buildActivity(GroceryListActivity.class)) {
                    selectSortMode(controller.setup().get(), originalSortMode[0]);
                }
            }
        }
    }

    private void selectAndReopen(int mode, int label) {
        try (ActivityController<GroceryListActivity> controller =
                     Robolectric.buildActivity(GroceryListActivity.class)) {
            GroceryListActivity activity = controller.setup().get();
            activity.findViewById(R.id.btnSortGrocery).performClick();
            PopupMenu menu = ShadowPopupMenu.getLatestPopupMenu();
            assertTrue(shadowOf(menu).getOnMenuItemClickListener()
                    .onMenuItemClick(menu.getMenu().findItem(mode)));
            menu.dismiss();
        }

        // A fresh activity has no saved instance state to mask a missing preference.
        try (ActivityController<GroceryListActivity> controller =
                     Robolectric.buildActivity(GroceryListActivity.class)) {
            GroceryListActivity activity = controller.setup().get();
            assertEquals(activity.getString(R.string.desc_sort_grocery_current, activity.getString(label)),
                    activity.findViewById(R.id.btnSortGrocery).getContentDescription());
            activity.findViewById(R.id.btnSortGrocery).performClick();
            PopupMenu menu = ShadowPopupMenu.getLatestPopupMenu();
            assertTrue(menu.getMenu().findItem(mode).isChecked());
            menu.dismiss();
        }
    }

    private static int selectedSortMode(GroceryListActivity activity) {
        activity.findViewById(R.id.btnSortGrocery).performClick();
        PopupMenu menu = ShadowPopupMenu.getLatestPopupMenu();
        int selectedMode = GroceryListActivity.SORT_DEFAULT;
        for (int i = 0; i < menu.getMenu().size(); i++) {
            if (menu.getMenu().getItem(i).isChecked()) {
                selectedMode = menu.getMenu().getItem(i).getItemId();
                break;
            }
        }
        menu.dismiss();
        return selectedMode;
    }

    private static void selectSortMode(GroceryListActivity activity, int mode) {
        activity.findViewById(R.id.btnSortGrocery).performClick();
        PopupMenu menu = ShadowPopupMenu.getLatestPopupMenu();
        assertTrue(shadowOf(menu).getOnMenuItemClickListener()
                .onMenuItemClick(menu.getMenu().findItem(mode)));
        menu.dismiss();
    }

    private static List<String> displayedAisleHeadings(GroceryListActivity activity) {
        RecyclerView list = activity.findViewById(R.id.rvGroceryList);
        return displayedAisleHeadings(list.getAdapter(), list);
    }

    private static <VH extends RecyclerView.ViewHolder> List<String> displayedAisleHeadings(
            RecyclerView.Adapter<VH> adapter, RecyclerView parent) {
        List<String> headings = new ArrayList<>();
        for (int position = 0; position < adapter.getItemCount(); position++) {
            VH holder = adapter.createViewHolder(parent, adapter.getItemViewType(position));
            adapter.bindViewHolder(holder, position);
            TextView heading = holder.itemView.findViewById(R.id.tvGroceryHeading);
            if (heading.getVisibility() == View.VISIBLE) {
                headings.add(heading.getText().toString());
            }
        }
        return headings;
    }

    private static void awaitItemCount(GroceryListActivity activity, int expectedCount)
            throws InterruptedException {
        RecyclerView list = activity.findViewById(R.id.rvGroceryList);
        RecyclerView.Adapter<?> adapter = list.getAdapter();
        if (adapter.getItemCount() == expectedCount) {
            return;
        }

        CountDownLatch matchingCount = new CountDownLatch(1);
        RecyclerView.AdapterDataObserver observer = new RecyclerView.AdapterDataObserver() {
            private void signalIfReady() {
                if (adapter.getItemCount() == expectedCount) {
                    matchingCount.countDown();
                }
            }

            @Override
            public void onChanged() {
                signalIfReady();
            }

            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                signalIfReady();
            }

            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                signalIfReady();
            }
        };
        adapter.registerAdapterDataObserver(observer);
        try {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (adapter.getItemCount() != expectedCount && System.nanoTime() < deadline) {
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                if (adapter.getItemCount() != expectedCount) {
                    long remaining = deadline - System.nanoTime();
                    matchingCount.await(
                            Math.min(TimeUnit.MILLISECONDS.toNanos(25), remaining),
                            TimeUnit.NANOSECONDS);
                }
            }
        } finally {
            adapter.unregisterAdapterDataObserver(observer);
        }
        assertEquals("Timed out waiting for grocery rows", expectedCount, adapter.getItemCount());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static void runOffMainThread(Runnable action) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            executor.submit(action).get(5, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
    }
}
