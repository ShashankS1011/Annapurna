// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import android.annotation.SuppressLint;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;

/**
 * Modern ListAdapter utilizing DiffUtil for asynchronous list diffing
 * and smooth item animations.
 */
public class RecipeAdapter extends ListAdapter<RecipeEntity, RecipeAdapter.RecipeViewHolder> {

    public interface OnRecipeClickListener {
        void onRecipeClick(RecipeEntity recipe);

        default void onRecipeLongClick(RecipeEntity recipe) {
        }

        default void onFavoriteToggle(RecipeEntity recipe) {
        }
    }

    private final OnRecipeClickListener listener;
    private static final Object SELECTION = new Object();
    private Set<Integer> selectedIds = Collections.emptySet();
    private boolean compactMode = false;
    private static final RecyclerView.RecycledViewPool SHARED_VIEW_POOL = new RecyclerView.RecycledViewPool();

    public static RecyclerView.RecycledViewPool getSharedViewPool() {
        return SHARED_VIEW_POOL;
    }

    public void setCompactMode(boolean compact) {
        if (this.compactMode != compact) {
            this.compactMode = compact;
            notifyItemRangeChanged(0, getItemCount());
        }
    }

    public boolean isCompactMode() {
        return compactMode;
    }

    @VisibleForTesting
    static final DiffUtil.ItemCallback<RecipeEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<RecipeEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull RecipeEntity oldItem, @NonNull RecipeEntity newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull RecipeEntity oldItem, @NonNull RecipeEntity newItem) {
            return oldItem.getId() == newItem.getId() &&
                    Objects.equals(oldItem.getName(), newItem.getName()) &&
                    Objects.equals(oldItem.getChef(), newItem.getChef()) &&
                    Objects.equals(oldItem.getCategory(), newItem.getCategory()) &&
                    oldItem.isFavorite() == newItem.isFavorite() &&
                    Objects.equals(oldItem.getVideoPath(), newItem.getVideoPath()) &&
                    Objects.equals(oldItem.getVideoSource(), newItem.getVideoSource()) &&
                    Objects.equals(oldItem.getThumbnailUrl(), newItem.getThumbnailUrl()) &&
                    oldItem.getPrepTimeMinutes() == newItem.getPrepTimeMinutes() &&
                    oldItem.getCookTimeMinutes() == newItem.getCookTimeMinutes() &&
                    Objects.equals(oldItem.getDifficulty(), newItem.getDifficulty()) &&
                    oldItem.getServings() == newItem.getServings() &&
                    Objects.equals(oldItem.getIngredients(), newItem.getIngredients()) &&
                    Objects.equals(oldItem.getInstructions(), newItem.getInstructions());
        }
    };

    public RecipeAdapter(OnRecipeClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        RecipeEntity recipe = getItem(position);
        holder.bind(recipe, listener, compactMode);
        holder.bindSelection(!selectedIds.isEmpty(), selectedIds.contains(recipe.getId()));
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        if (payloads.contains(SELECTION)) {
            holder.bindSelection(!selectedIds.isEmpty(), selectedIds.contains(getItem(position).getId()));
        } else {
            onBindViewHolder(holder, position);
        }
    }

    void setSelection(Set<Integer> ids) {
        Set<Integer> previous = selectedIds;
        selectedIds = new HashSet<>(ids);
        if (previous.isEmpty() != ids.isEmpty()) {
            notifyItemRangeChanged(0, getItemCount(), SELECTION);
        } else {
            for (int i = 0; i < getItemCount(); i++) {
                int id = getItem(i).getId();
                if (previous.contains(id) != ids.contains(id)) notifyItemChanged(i, SELECTION);
            }
        }
    }

    public static int countNonEmptyLines(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        int count = 0;
        for (String line : text.split("\\r?\\n")) {
            if (!line.trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public static String localizeCategory(Context context, String category) {
        if (category == null) return "";
        if ("Main Course".equalsIgnoreCase(category)) return context.getString(R.string.cat_main_course);
        if ("Breakfast".equalsIgnoreCase(category)) return context.getString(R.string.cat_breakfast);
        if ("Snacks".equalsIgnoreCase(category)) return context.getString(R.string.cat_snacks);
        if ("Sweets".equalsIgnoreCase(category) || "Dessert".equalsIgnoreCase(category)) {
            return context.getString(R.string.cat_sweets);
        }
        if ("Beverages".equalsIgnoreCase(category) || "Beverage".equalsIgnoreCase(category)) {
            return context.getString(R.string.cat_beverages);
        }
        if ("Side Dish".equalsIgnoreCase(category)) return context.getString(R.string.cat_side_dish);
        if ("General".equalsIgnoreCase(category)) return context.getString(R.string.cat_general);
        return category;
    }

    public static String localizeDifficulty(Context context, String difficulty) {
        if (difficulty == null) return "";
        if ("Easy".equalsIgnoreCase(difficulty)) return context.getString(R.string.diff_easy);
        if ("Medium".equalsIgnoreCase(difficulty)) return context.getString(R.string.diff_medium);
        if ("Hard".equalsIgnoreCase(difficulty)) return context.getString(R.string.diff_hard);
        return difficulty;
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        private final View cardItemThumb;
        private final ImageView imgItemPlaceholder;
        private final ImageView imgItemThumbnail;
        private final ImageView imgThumbPlayOverlay;
        private final TextView txtName;
        private final TextView txtChef;
        private final TextView txtCategory;
        private final TextView txtMeta;
        private final View chipGroupCounts;
        private final TextView txtIngredientsCount;
        private final TextView txtStepsCount;
        private final ImageButton btnFavorite;
        private final CheckBox selectionCheck;
        private final ImageView imgVideoBadge;

        private boolean trackingGesture;
        private RecipeEntity boundRecipe;
        private OnRecipeClickListener boundListener;

        @SuppressLint("ClickableViewAccessibility")
        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardItemThumb = itemView.findViewById(R.id.cardItemThumb);
            imgItemPlaceholder = itemView.findViewById(R.id.imgItemPlaceholder);
            imgItemThumbnail = itemView.findViewById(R.id.imgItemThumbnail);
            imgThumbPlayOverlay = itemView.findViewById(R.id.imgThumbPlayOverlay);
            txtName = itemView.findViewById(R.id.txtItemName);
            txtChef = itemView.findViewById(R.id.txtItemChef);
            txtCategory = itemView.findViewById(R.id.txtItemCategory);
            txtMeta = itemView.findViewById(R.id.txtItemMeta);
            chipGroupCounts = itemView.findViewById(R.id.chipGroupCounts);
            txtIngredientsCount = itemView.findViewById(R.id.txtItemIngredientsCount);
            txtStepsCount = itemView.findViewById(R.id.txtItemStepsCount);
            selectionCheck = itemView.findViewById(R.id.checkRecipeSelected);
            btnFavorite = itemView.findViewById(R.id.btnItemFavorite);
            imgVideoBadge = itemView.findViewById(R.id.imgItemVideoBadge);

            itemView.setOnLongClickListener(v -> {
                if (boundListener == null || boundRecipe == null) return false;
                boundListener.onRecipeLongClick(boundRecipe);
                return true;
            });
            ViewCompat.replaceAccessibilityAction(itemView,
                    AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_LONG_CLICK,
                    itemView.getContext().getString(R.string.action_select_recipes),
                    (view, args) -> view.performLongClick());

            GestureDetector gestureDetector = new GestureDetector(itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDown(@NonNull MotionEvent e) {
                            return true;
                        }

                        @Override
                        public void onLongPress(@NonNull MotionEvent e) {
                            itemView.performLongClick();
                        }

                        @Override
                        public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                            if (!itemView.isAttachedToWindow()) {
                                return false;
                            }
                            itemView.performClick();
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(@NonNull MotionEvent e) {
                            if (boundListener == null || boundRecipe == null) return false;
                            itemView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                            itemView.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                                    .withEndAction(() -> itemView.animate()
                                            .scaleX(1f).scaleY(1f).setDuration(100));
                            boundListener.onFavoriteToggle(boundRecipe);
                            return true;
                        }
                    });
            itemView.setOnTouchListener((v, event) -> {
                // In selection mode use normal clicks, without the double-tap favorite delay.
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    trackingGesture = selectionCheck.getVisibility() != View.VISIBLE;
                }
                if (!trackingGesture) return false;
                if (action == MotionEvent.ACTION_DOWN) {
                    v.drawableHotspotChanged(event.getX(), event.getY());
                    v.setPressed(true);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.setPressed(false);
                }
                gestureDetector.onTouchEvent(event);
                return true;
            });
        }

        void bindSelection(boolean selecting, boolean selected) {
            selectionCheck.setVisibility(selecting ? View.VISIBLE : View.GONE);
            selectionCheck.setChecked(selected);
            selectionCheck.jumpDrawablesToCurrentState();
            btnFavorite.setVisibility(selecting ? View.GONE : View.VISIBLE);
            itemView.setSelected(selected);
        }

        public void bind(RecipeEntity recipe, OnRecipeClickListener listener) {
            bind(recipe, listener, false);
        }

        public void bind(RecipeEntity recipe, OnRecipeClickListener listener, boolean compactMode) {
            boundRecipe = recipe;
            boundListener = listener;
            Context ctx = itemView.getContext();
            if (cardItemThumb != null) {
                ViewGroup.LayoutParams lp = cardItemThumb.getLayoutParams();
                int targetPx = Math.round(UiPolishHelper.dpToPx(ctx, compactMode ? 52 : 72));
                if (lp != null && (lp.width != targetPx || lp.height != targetPx)) {
                    lp.width = targetPx;
                    lp.height = targetPx;
                    cardItemThumb.setLayoutParams(lp);
                }
            }
            if (txtName != null) {
                txtName.setText(recipe.getName());
                txtName.setTextSize(compactMode ? 15f : 17f);
            }
            if (txtChef != null) {
                String chef = recipe.getChef();
                boolean hasChef = chef != null && !chef.trim().isEmpty();
                txtChef.setVisibility(hasChef ? View.VISIBLE : View.GONE);
                txtChef.setText(hasChef ? ctx.getString(R.string.label_by_chef, chef.trim()) : "");
            }
            if (txtCategory != null) {
                String catLabel = recipe.getCategory() != null
                        ? localizeCategory(ctx, recipe.getCategory()).trim()
                        : "";
                txtCategory.setVisibility(!catLabel.isEmpty() ? View.VISIBLE : View.GONE);
                txtCategory.setText(catLabel);
            }
            if (txtMeta != null) {
                StringBuilder meta = new StringBuilder();
                int totalTime = recipe.getPrepTimeMinutes() + recipe.getCookTimeMinutes();
                if (totalTime > 0) {
                    meta.append(ctx.getString(R.string.meta_total_mins, totalTime));
                }
                if (recipe.getDifficulty() != null && !recipe.getDifficulty().trim().isEmpty()) {
                    if (meta.length() > 0) meta.append(" • ");
                    meta.append(localizeDifficulty(ctx, recipe.getDifficulty()));
                }
                String metaText = meta.toString();
                txtMeta.setVisibility(!metaText.isEmpty() ? View.VISIBLE : View.GONE);
                txtMeta.setText(metaText);
            }

            int ingredientCount = countNonEmptyLines(recipe.getIngredients());
            int stepCount = countNonEmptyLines(recipe.getInstructions());
            String ingredientsLabel = ingredientCount > 0
                    ? ctx.getResources().getQuantityString(R.plurals.recipe_ingredient_count, ingredientCount, ingredientCount)
                    : "";
            String stepsLabel = stepCount > 0
                    ? ctx.getResources().getQuantityString(R.plurals.recipe_step_count, stepCount, stepCount)
                    : "";

            if (txtIngredientsCount != null) {
                txtIngredientsCount.setVisibility(ingredientCount > 0 ? View.VISIBLE : View.GONE);
                txtIngredientsCount.setText(ingredientsLabel);
            }
            if (txtStepsCount != null) {
                txtStepsCount.setVisibility(stepCount > 0 ? View.VISIBLE : View.GONE);
                txtStepsCount.setText(stepsLabel);
            }
            if (chipGroupCounts != null) {
                chipGroupCounts.setVisibility(!compactMode && (ingredientCount > 0 || stepCount > 0) ? View.VISIBLE : View.GONE);
            }

            if (cardItemThumb != null && imgItemThumbnail != null) {
                cardItemThumb.setVisibility(View.VISIBLE);
                String thumbUrl = recipe.getThumbnailUrl();
                String videoPath = recipe.getVideoPath();
                boolean isLocalVideo = videoPath != null && !videoPath.trim().isEmpty()
                        && LinkParserUtil.SOURCE_LOCAL.equalsIgnoreCase(recipe.getVideoSource())
                        && !videoPath.startsWith("http");
                if (thumbUrl != null && !thumbUrl.trim().isEmpty()) {
                    if (imgItemPlaceholder != null) imgItemPlaceholder.setVisibility(View.GONE);
                    imgItemThumbnail.setVisibility(View.VISIBLE);
                    Glide.with(ctx).load(SampleRecipeImages.resolveGlideModel(thumbUrl))
                            .override(320, 320)
                            .centerCrop()
                            .transition(DrawableTransitionOptions.withCrossFade(180))
                            .placeholder(RecipeImagePlaceholder.create(imgItemThumbnail))
                            .error(RecipeImagePlaceholder.create(imgItemThumbnail))
                            .into(imgItemThumbnail);
                } else if (isLocalVideo) {
                    if (imgItemPlaceholder != null) imgItemPlaceholder.setVisibility(View.GONE);
                    imgItemThumbnail.setVisibility(View.VISIBLE);
                    Glide.with(ctx).load(Uri.parse(videoPath))
                            .override(320, 320)
                            .centerCrop()
                            .transition(DrawableTransitionOptions.withCrossFade(180))
                            .placeholder(RecipeImagePlaceholder.create(imgItemThumbnail))
                            .error(RecipeImagePlaceholder.create(imgItemThumbnail))
                            .into(imgItemThumbnail);
                } else {
                    Glide.with(ctx).clear(imgItemThumbnail);
                    imgItemThumbnail.setVisibility(View.GONE);
                    if (imgItemPlaceholder != null) imgItemPlaceholder.setVisibility(View.VISIBLE);
                }
            }

            if (btnFavorite != null) {
                btnFavorite.setContentDescription(ctx.getString(
                        recipe.isFavorite()
                                ? R.string.desc_remove_from_favorites
                                : R.string.desc_add_to_favorites,
                        recipe.getName()));
                AccessibilityUtils.setStateDescription(btnFavorite, ctx.getString(
                        recipe.isFavorite() ? R.string.a11y_favorite : R.string.a11y_not_favorite));
                btnFavorite.setImageResource(
                        recipe.isFavorite()
                                ? R.drawable.ic_star_filled
                                : R.drawable.ic_star_outline
                );
                btnFavorite.setOnClickListener(v -> {
                    if (listener != null) listener.onFavoriteToggle(recipe);
                });
            }

            String rawVideoPath = recipe.getVideoPath() != null ? recipe.getVideoPath().trim() : "";
            boolean hasMedia = !rawVideoPath.isEmpty();
            String source = recipe.getVideoSource();
            boolean isPlayableVideo = hasMedia && (
                    LinkParserUtil.SOURCE_YOUTUBE.equalsIgnoreCase(source)
                    || LinkParserUtil.SOURCE_INSTAGRAM.equalsIgnoreCase(source)
                    || LinkParserUtil.SOURCE_YOUTUBE.equals(LinkParserUtil.detectSource(rawVideoPath))
                    || LinkParserUtil.SOURCE_INSTAGRAM.equals(LinkParserUtil.detectSource(rawVideoPath))
                    || (!rawVideoPath.startsWith("http://") && !rawVideoPath.startsWith("https://"))
            );
            if (imgThumbPlayOverlay != null) {
                imgThumbPlayOverlay.setVisibility(isPlayableVideo ? View.VISIBLE : View.GONE);
            }
            if (imgVideoBadge != null) {
                imgVideoBadge.setVisibility(hasMedia ? View.VISIBLE : View.GONE);
            }

            // One grouped label for the card; the favorite button stays separate.
            StringBuilder details = new StringBuilder();
            if (txtChef != null && txtChef.getText().length() > 0) {
                details.append(txtChef.getText());
            }
            if (txtCategory != null && txtCategory.getText().length() > 0) {
                if (details.length() > 0) details.append(". ");
                details.append(txtCategory.getText());
            }
            if (txtMeta != null && txtMeta.getText().length() > 0) {
                if (details.length() > 0) details.append(". ");
                details.append(txtMeta.getText());
            }
            if (!ingredientsLabel.isEmpty()) {
                if (details.length() > 0) details.append(". ");
                details.append(ingredientsLabel);
            }
            if (!stepsLabel.isEmpty()) {
                if (details.length() > 0) details.append(". ");
                details.append(stepsLabel);
            }
            if (details.length() > 0) details.append(". ");
            details.append(ctx.getString(
                    recipe.isFavorite() ? R.string.a11y_favorite : R.string.a11y_not_favorite));
            if (hasMedia) {
                details.append(". ").append(ctx.getString(R.string.a11y_recipe_video));
            }
            itemView.setContentDescription(
                    ctx.getString(R.string.desc_open_recipe, recipe.getName(), details.toString()));
            itemView.setFocusable(true);
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRecipeClick(recipe);
            });
        }
    }
}