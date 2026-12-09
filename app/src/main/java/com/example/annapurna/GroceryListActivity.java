package com.example.annapurna;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class GroceryListActivity extends BaseActivity {

    private RecyclerView rvGroceryList;
    private LinearLayout layoutGroceryEmpty;
    private TextView tvProgressCount;
    private ProgressBar pbGroceryProgress;
    private EditText etAddGroceryItem;
    private MaterialButton btnAddGroceryItem;
    private ImageButton btnClearPurchased;
    private MaterialButton btnClearAll;
    private MaterialButton btnCheckPantry;

    private GroceryAdapter groceryAdapter;
    private final List<GroceryItemEntity> groceryItems = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grocery_list);

        db = AppDatabase.getInstance(getApplicationContext());

        ImageView btnBack = findViewById(R.id.btnGroceryBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        rvGroceryList = findViewById(R.id.rvGroceryList);
        layoutGroceryEmpty = findViewById(R.id.layoutGroceryEmpty);
        tvProgressCount = findViewById(R.id.tvProgressCount);
        pbGroceryProgress = findViewById(R.id.pbGroceryProgress);
        etAddGroceryItem = findViewById(R.id.etAddGroceryItem);
        btnAddGroceryItem = findViewById(R.id.btnAddGroceryItem);
        btnClearPurchased = findViewById(R.id.btnClearPurchased);
        btnClearAll = findViewById(R.id.btnClearAll);
        btnCheckPantry = findViewById(R.id.btnCheckPantry);

        rvGroceryList.setLayoutManager(new LinearLayoutManager(this));
        groceryAdapter = new GroceryAdapter(groceryItems, new GroceryAdapter.OnGroceryItemClickListener() {
            @Override
            public void onItemCheckChanged(GroceryItemEntity item, boolean isChecked) {
                new Thread(() -> {
                    db.groceryDao().updatePurchasedStatus(item.getId(), isChecked);
                }).start();
            }

            @Override
            public void onItemDeleted(GroceryItemEntity item) {
                new Thread(() -> {
                    db.groceryDao().deleteGroceryItem(item);
                }).start();
            }
        });
        rvGroceryList.setAdapter(groceryAdapter);

        btnAddGroceryItem.setOnClickListener(v -> addManualGroceryItem());
        btnClearPurchased.setOnClickListener(v -> clearPurchasedItems());
        btnClearAll.setOnClickListener(v -> clearAllItems());
        if (btnCheckPantry != null) {
            btnCheckPantry.setOnClickListener(v -> checkPantryItems());
        }

        observeGroceryItems();
    }

    private void observeGroceryItems() {
        db.groceryDao().getAllGroceryItems().observe(this, items -> {
            groceryItems.clear();
            if (items != null) {
                groceryItems.addAll(items);
            }
            groceryAdapter.notifyDataSetChanged();

            int total = groceryItems.size();
            int purchased = 0;
            for (GroceryItemEntity item : groceryItems) {
                if (item.isPurchased()) {
                    purchased++;
                }
            }

            tvProgressCount.setText(purchased + " of " + total + " items");
            pbGroceryProgress.setMax(total > 0 ? total : 1);
            pbGroceryProgress.setProgress(purchased);

            if (total == 0) {
                rvGroceryList.setVisibility(View.GONE);
                layoutGroceryEmpty.setVisibility(View.VISIBLE);
            } else {
                rvGroceryList.setVisibility(View.VISIBLE);
                layoutGroceryEmpty.setVisibility(View.GONE);
            }
        });
    }

    private void addManualGroceryItem() {
        String name = etAddGroceryItem.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter an item name", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            GroceryItemEntity newItem = new GroceryItemEntity(name, "Manual Add");
            db.groceryDao().insertGroceryItem(newItem);
            runOnUiThread(() -> {
                etAddGroceryItem.setText("");
                Toast.makeText(GroceryListActivity.this, "Item added", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    private void clearPurchasedItems() {
        new Thread(() -> {
            db.groceryDao().deletePurchasedItems();
            runOnUiThread(() -> Toast.makeText(GroceryListActivity.this, "Cleared purchased items", Toast.LENGTH_SHORT).show());
        }).start();
    }

    private void clearAllItems() {
        if (groceryItems.isEmpty()) return;
        new AlertDialog.Builder(this)
                .setTitle("Clear Shopping List")
                .setMessage("Are you sure you want to delete all items from your grocery list?")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    new Thread(() -> {
                        db.groceryDao().deleteAllGroceryItems();
                        runOnUiThread(() -> Toast.makeText(GroceryListActivity.this, "Shopping list cleared", Toast.LENGTH_SHORT).show());
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkPantryItems() {
        new Thread(() -> {
            List<PantryItemEntity> pantryItems = db.pantryDao().getAvailablePantryItemsList();
            if (pantryItems.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(this, "No items in pantry to match", Toast.LENGTH_SHORT).show());
                return;
            }

            List<GroceryItemEntity> allGrocery = db.groceryDao().getAllGroceryItemsList();
            int matched = 0;

            for (GroceryItemEntity g : allGrocery) {
                if (!g.isPurchased() && g.getName() != null) {
                    String gName = g.getName().toLowerCase();
                    for (PantryItemEntity p : pantryItems) {
                        if (p.getName() != null && gName.contains(p.getName().toLowerCase())) {
                            db.groceryDao().updatePurchasedStatus(g.getId(), true);
                            matched++;
                            break;
                        }
                    }
                }
            }

            final int count = matched;
            runOnUiThread(() -> Toast.makeText(this, "Matched " + count + " items from Pantry!", Toast.LENGTH_SHORT).show());
        }).start();
    }

    private static class GroceryAdapter extends RecyclerView.Adapter<GroceryAdapter.ViewHolder> {

        interface OnGroceryItemClickListener {
            void onItemCheckChanged(GroceryItemEntity item, boolean isChecked);
            void onItemDeleted(GroceryItemEntity item);
        }

        private final List<GroceryItemEntity> items;
        private final OnGroceryItemClickListener listener;

        public GroceryAdapter(List<GroceryItemEntity> items, OnGroceryItemClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grocery, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            GroceryItemEntity item = items.get(position);

            holder.tvGroceryName.setText(item.getName());
            if (item.getSource() != null && !item.getSource().isEmpty()) {
                holder.tvGrocerySource.setText("Source: " + item.getSource());
                holder.tvGrocerySource.setVisibility(View.VISIBLE);
            } else {
                holder.tvGrocerySource.setVisibility(View.GONE);
            }

            holder.cbItem.setOnCheckedChangeListener(null);
            holder.cbItem.setChecked(item.isPurchased());

            applyStrikeThrough(holder.tvGroceryName, item.isPurchased());
            holder.itemView.setAlpha(item.isPurchased() ? 0.6f : 1.0f);

            holder.cbItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
                item.setPurchased(isChecked);
                applyStrikeThrough(holder.tvGroceryName, isChecked);
                holder.itemView.setAlpha(isChecked ? 0.6f : 1.0f);
                if (listener != null) {
                    listener.onItemCheckChanged(item, isChecked);
                }
            });

            holder.btnDeleteGrocery.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemDeleted(item);
                }
            });
        }

        private void applyStrikeThrough(TextView textView, boolean strike) {
            if (strike) {
                textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            CheckBox cbItem;
            TextView tvGroceryName;
            TextView tvGrocerySource;
            ImageButton btnDeleteGrocery;

            ViewHolder(View itemView) {
                super(itemView);
                cbItem = itemView.findViewById(R.id.cbGroceryItem);
                tvGroceryName = itemView.findViewById(R.id.tvGroceryName);
                tvGrocerySource = itemView.findViewById(R.id.tvGrocerySource);
                btnDeleteGrocery = itemView.findViewById(R.id.btnDeleteGrocery);
            }
        }
    }
}
