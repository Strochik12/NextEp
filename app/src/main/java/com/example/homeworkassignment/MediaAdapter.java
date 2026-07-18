package com.example.homeworkassignment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import androidx.palette.graphics.Palette;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.homeworkassignment.data.AppDatabase;
import com.example.homeworkassignment.data.MediaWithParts;
import com.example.homeworkassignment.data.MediaType;
import com.example.homeworkassignment.data.PartEntity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {

    private List<MediaWithParts> mediaList = new ArrayList<>();
    private final AppDatabase db;

    public MediaAdapter(AppDatabase db) {
        this.db = db;
    }

    public void setMediaList(List<MediaWithParts> mediaList) {
        this.mediaList = mediaList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        MediaWithParts item = mediaList.get(position);
        holder.tvTitle.setText(item.media.title);
        holder.tvRating.setText(String.format("%.1f ★", item.media.rating));
        holder.tvTypeTag.setText(item.media.type.name());

        Glide.with(holder.itemView.getContext())
                .asBitmap()
                .load(item.media.posterUrl)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        holder.imgBackground.setImageBitmap(resource);
                        applyVibe(holder, resource);
                    }
                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        holder.imgBackground.setImageDrawable(placeholder);
                    }
                });

        String progressText = "No parts";
        if (!item.parts.isEmpty()) {
            PartEntity currentPart = null;
            int partIndex = 1;
            for (int i = 0; i < item.parts.size(); i++) {
                PartEntity p = item.parts.get(i);
                if (p.watchedEpisodes < p.totalEpisodes) {
                    currentPart = p;
                    partIndex = i + 1;
                    break;
                }
            }
            if (currentPart == null) progressText = "Completed";
            else {
                if (item.media.type == MediaType.MOVIE) progressText = String.format("Next: %s", currentPart.partTitle);
                else progressText = String.format("S%d: Ep %d/%d", partIndex, currentPart.watchedEpisodes, currentPart.totalEpisodes);
            }
        }
        holder.tvProgress.setText(progressText);

        holder.btnQuickAdd.setOnClickListener(v -> {
            for (PartEntity part : item.parts) {
                if (part.watchedEpisodes < part.totalEpisodes) {
                    part.watchedEpisodes++;
                    item.media.lastInteractionTime = System.currentTimeMillis();
                    db.mediaDao().updateMedia(item.media)
                        .andThen(db.mediaDao().updatePart(part))
                        .subscribeOn(Schedulers.io())
                        .subscribe();
                    break;
                }
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            holder.overlay.setAlpha(0f);
            holder.overlay.setVisibility(View.VISIBLE);
            holder.overlay.animate().alpha(1f).setDuration(300).start();
            return true;
        });

        holder.btnOverlayClose.setOnClickListener(v -> {
            holder.overlay.animate().alpha(0f).setDuration(300).withEndAction(() -> holder.overlay.setVisibility(View.GONE)).start();
        });

        holder.btnOverlayEdit.setOnClickListener(v -> {
            holder.overlay.setVisibility(View.GONE);
            Intent intent = new Intent(holder.itemView.getContext(), AddEditActivity.class);
            intent.putExtra("MEDIA_ID", item.media.id);
            holder.itemView.getContext().startActivity(intent);
        });

        holder.btnOverlayDelete.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(holder.itemView.getContext())
                    .setTitle("Delete Media")
                    .setMessage("Are you sure you want to delete '" + item.media.title + "'?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        holder.overlay.setVisibility(View.GONE);
                        db.mediaDao().deleteMedia(item.media)
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(() -> {}, throwable -> Toast.makeText(holder.itemView.getContext(), "Error", Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        PartsSimpleAdapter partsAdapter = new PartsSimpleAdapter(item.parts);
        holder.rvPartsList.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
        holder.rvPartsList.setAdapter(partsAdapter);

        holder.ivExpand.setOnClickListener(v -> {
            if (holder.rvPartsList.getVisibility() == View.GONE) {
                holder.rvPartsList.setVisibility(View.VISIBLE);
                holder.ivExpand.setRotation(180);
            } else {
                holder.rvPartsList.setVisibility(View.GONE);
                holder.ivExpand.setRotation(0);
            }
        });
    }

    private void applyVibe(MediaViewHolder holder, Bitmap bitmap) {
        Palette.from(bitmap).generate(palette -> {
            if (palette == null) return;
            int dominantColor = palette.getDominantColor(0xFF1F1F1F);
            float[] hsl = new float[3];
            ColorUtils.colorToHSL(dominantColor, hsl);
            hsl[1] *= 0.4f; 
            hsl[2] = 0.12f; 
            int darkenedColor = ColorUtils.HSLToColor(hsl);
            holder.cardView.setCardBackgroundColor(darkenedColor);
            /*
            GradientDrawable vignette = new GradientDrawable();
            vignette.setGradientType(GradientDrawable.LINEAR_GRADIENT);
            vignette.setColors(new int[]{0x00000000, darkenedColor});
            holder.gradientOverlay.setBackground(vignette);
            */
        });
    }

    @Override
    public int getItemCount() { return mediaList.size(); }

    static class MediaViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView imgBackground, ivExpand;
        TextView tvTitle, tvRating, tvTypeTag, tvProgress;
        ImageButton btnQuickAdd, btnOverlayEdit, btnOverlayDelete, btnOverlayClose;
        View overlay, gradientOverlay;
        RecyclerView rvPartsList;

        public MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            imgBackground = itemView.findViewById(R.id.imgPosterBackground);
            ivExpand = itemView.findViewById(R.id.ivExpand);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvTypeTag = itemView.findViewById(R.id.tvTypeTag);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            btnQuickAdd = itemView.findViewById(R.id.btnQuickAdd);
            rvPartsList = itemView.findViewById(R.id.rvPartsList);
            //gradientOverlay = itemView.findViewById(R.id.gradientOverlay);
            overlay = itemView.findViewById(R.id.overlayActions);
            btnOverlayEdit = itemView.findViewById(R.id.btnOverlayEdit);
            btnOverlayDelete = itemView.findViewById(R.id.btnOverlayDelete);
            btnOverlayClose = itemView.findViewById(R.id.btnOverlayClose);
        }
    }

    static class PartsSimpleAdapter extends RecyclerView.Adapter<PartsSimpleAdapter.PartVH> {
        private final List<PartEntity> parts;
        PartsSimpleAdapter(List<PartEntity> parts) { this.parts = parts; }
        @NonNull @Override public PartVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_part_simple, parent, false);
            return new PartVH(v);
        }
        @Override public void onBindViewHolder(@NonNull PartVH holder, int position) {
            PartEntity p = parts.get(position);
            holder.title.setText(p.partTitle);
            holder.progress.setText(p.watchedEpisodes + "/" + p.totalEpisodes);
        }
        @Override public int getItemCount() { return parts.size(); }
        static class PartVH extends RecyclerView.ViewHolder {
            TextView title, progress;
            PartVH(View v) { super(v); title = v.findViewById(R.id.tvPartTitle); progress = v.findViewById(R.id.tvPartProgress); }
        }
    }
}
