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
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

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
    private MaterialButton btnManagePantry;

    private GroceryAdapter groceryAdapter;
    private List<GroceryItemEntity> currentGroceryItems = new ArrayList<>();
    private AppDatabase db;
    private ExecutorService diskExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grocery_list);

        db = AppDatabase.getInstance(getApplicationContext());
        diskExecutor = ((AnnapurnaApp) getApplication()).getDiskIOExecutor();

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
        btnManagePantry = findViewById(R.id.btnManagePantry);

        rvGroceryList.setLayoutManager(new LinearLayoutManager(this));
        groceryAdapter = new GroceryAdapter(new GroceryAdapter.OnGroceryItemClickListener() {
            @Override
            public void onItemCheckChanged(GroceryItemEntity item, boolean isChecked) {
                diskExecutor.execute(() -> db.groceryDao().updatePurchasedStatus(item.getId(), isChecked));
            }

            @Override
            public void onItemDeleted(GroceryItemEntity item) {
                diskExecutor.execute(() -> db.groceryDao().deleteGroceryItem(item));
            }
        });
        rvGroceryList.setAdapter(groceryAdapter);

        btnAddGroceryItem.setOnClickListener(v -> addManualGroceryItem());
        btnClearPurchased.setOnClickListener(v -> clearPurchasedItems());
        btnClearAll.setOnClickListener(v -> clearAllItems());
        if (btnCheckPantry != null) {
            btnCheckPantry.setOnClickListener(v -> checkPantryItems());
        }
        if (btnManagePantry != null) {
            btnManagePantry.setOnClickListener(v -> showManagePantryDialog());
        }

        observeGroceryItems();
    }

    private void observeGroceryItems() {
        db.groceryDao().getAllGroceryItems().observe(this, items -> {
            currentGroceryItems = items != null ? items : new ArrayList<>();
            groceryAdapter.submitList(new ArrayList<>(currentGroceryItems));

            int total = currentGroceryItems.size();
            int purchased = 0;
            for (GroceryItemEntity item : currentGroceryItems) {
                if (item.isPurchased()) {
                    purchased++;
                }
            }

            tvProgressCount.setText(getResources().getQuantityString(
                    R.plurals.grocery_progress_count_plurals, total, purchased, total));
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
        String name = etAddGroceryItem.getText() != null ? etAddGroceryItem.getText().toString().trim() : "";
        if (name.isEmpty()) {
            Toast.makeText(this, R.string.toast_enter_item_name, Toast.LENGTH_SHORT).show();
            return;
        }

        diskExecutor.execute(() -> {
            List<GroceryItemEntity> existing = db.groceryDao().getAllGroceryItemsList();
            for (GroceryItemEntity g : existing) {
                if (!g.isPurchased() && g.getName() != null
                        && g.getName().trim().equalsIgnoreCase(name)) {
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(GroceryListActivity.this, R.string.toast_item_already_in_list, Toast.LENGTH_SHORT).show();
                        }
                    });
                    return;
                }
            }

            GroceryItemEntity newItem = new GroceryItemEntity(name, getString(R.string.source_manual_add));
            db.groceryDao().insertGroceryItem(newItem);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    etAddGroceryItem.setText("");
                    Toast.makeText(GroceryListActivity.this, R.string.toast_item_added, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void clearPurchasedItems() {
        diskExecutor.execute(() -> {
            db.groceryDao().deletePurchasedItems();
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(GroceryListActivity.this, R.string.toast_cleared_purchased, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void clearAllItems() {
        if (currentGroceryItems.isEmpty()) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_clear_grocery_title)
                .setMessage(R.string.dialog_clear_grocery_message)
                .setPositiveButton(R.string.action_clear_all, (dialog, which) -> diskExecutor.execute(() -> {
                    db.groceryDao().deleteAllGroceryItems();
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(GroceryListActivity.this, R.string.toast_shopping_list_cleared, Toast.LENGTH_SHORT).show();
                        }
                    });
                }))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void checkPantryItems() {
        diskExecutor.execute(() -> {
            List<PantryItemEntity> pantryItems = db.pantryDao().getAvailablePantryItemsList();
            if (pantryItems.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_no_pantry_items, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            List<GroceryItemEntity> allGrocery = db.groceryDao().getAllGroceryItemsList();
            int matched = 0;

            for (GroceryItemEntity g : allGrocery) {
                if (!g.isPurchased() && g.getName() != null) {
                    for (PantryItemEntity p : pantryItems) {
                        if (RecipeScalerUtil.matchesPantryItem(g.getName(), p.getName())) {
                            db.groceryDao().updatePurchasedStatus(g.getId(), true);
                            matched++;
                            break;
                        }
                    }
                }
            }

            final int count = matched;
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    String msg = getResources().getQuantityString(
                            R.plurals.toast_matched_pantry_plurals, count, count);
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showManagePantryDialog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        EditText etPantryName = new EditText(this);
        etPantryName.setHint(R.string.hint_pantry_item);
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        etPantryName.setLayoutParams(etParams);

        MaterialButton btnAdd = new MaterialButton(this);
        btnAdd.setText(R.string.action_add);

        inputRow.addView(etPantryName);
        inputRow.addView(btnAdd);
        root.addView(inputRow);

        TextView txtHelp = new TextView(this);
        txtHelp.setText(R.string.pantry_dialog_hint);
        txtHelp.setTextSize(12f);
        txtHelp.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(txtHelp);

        LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(listContainer);

        Runnable refreshPantryList = () -> diskExecutor.execute(() -> {
            List<PantryItemEntity> items = db.pantryDao().getAvailablePantryItemsList();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                listContainer.removeAllViews();
                if (items.isEmpty()) {
                    TextView empty = new TextView(this);
                    empty.setText(R.string.pantry_empty_hint);
                    listContainer.addView(empty);
                } else {
                    for (PantryItemEntity item : items) {
                        LinearLayout row = new LinearLayout(this);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        TextView name = new TextView(this);
                        name.setText(getString(R.string.bullet_item_format, item.getName()));
                        name.setTextSize(15f);
                        name.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        MaterialButton btnRemove = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
                        btnRemove.setText(R.string.action_remove);
                        btnRemove.setOnClickListener(v -> diskExecutor.execute(() -> {
                            db.pantryDao().deletePantryItem(item);
                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    listContainer.removeView(row);
                                }
                            });
                        }));
                        row.addView(name);
                        row.addView(btnRemove);
                        listContainer.addView(row);
                    }
                }
            });
        });

        btnAdd.setOnClickListener(v -> {
            String itemName = etPantryName.getText() != null ? etPantryName.getText().toString().trim() : "";
            if (itemName.isEmpty()) return;
            diskExecutor.execute(() -> {
                db.pantryDao().insertPantryItem(new PantryItemEntity(itemName, "In Stock"));
                runOnUiThread(() -> {
                    etPantryName.setText("");
                    refreshPantryList.run();
                });
            });
        });

        refreshPantryList.run();

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_manage_pantry_title)
                .setView(root)
                .setPositiveButton(R.string.action_check_pantry, (d, w) -> checkPantryItems())
                .setNegativeButton(R.string.action_close, null)
                .show();
    }

    private static class GroceryAdapter extends ListAdapter<GroceryItemEntity, GroceryAdapter.ViewHolder> {

        interface OnGroceryItemClickListener {
            void onItemCheckChanged(GroceryItemEntity item, boolean isChecked);
            void onItemDeleted(GroceryItemEntity item);
        }

        private static final DiffUtil.ItemCallback<GroceryItemEntity> DIFF_CALLBACK =
                new DiffUtil.ItemCallback<GroceryItemEntity>() {
                    @Override
                    public boolean areItemsTheSame(@NonNull GroceryItemEntity oldItem, @NonNull GroceryItemEntity newItem) {
                        return oldItem.getId() == newItem.getId();
                    }

                    @Override
                    public boolean areContentsTheSame(@NonNull GroceryItemEntity oldItem, @NonNull GroceryItemEntity newItem) {
                        return oldItem.getId() == newItem.getId() &&
                                Objects.equals(oldItem.getName(), newItem.getName()) &&
                                Objects.equals(oldItem.getSource(), newItem.getSource()) &&
                                oldItem.isPurchased() == newItem.isPurchased();
                    }
                };

        private final OnGroceryItemClickListener listener;

        GroceryAdapter(OnGroceryItemClickListener listener) {
            super(DIFF_CALLBACK);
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
            GroceryItemEntity item = getItem(position);

            holder.tvGroceryName.setText(item.getName());
            if (item.getSource() != null && !item.getSource().isEmpty()) {
                holder.tvGrocerySource.setText(
                        holder.itemView.getContext().getString(R.string.label_source_prefix, item.getSource()));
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
