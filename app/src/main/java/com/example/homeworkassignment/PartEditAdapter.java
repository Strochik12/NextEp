package com.example.homeworkassignment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.homeworkassignment.data.PartEntity;

import java.util.List;

public class PartEditAdapter extends RecyclerView.Adapter<PartEditAdapter.PartViewHolder> {
    private final List<PartEntity> parts;

    public PartEditAdapter(List<PartEntity> parts) {
        this.parts = parts;
    }

    @NonNull
    @Override
    public PartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_part_edit, parent, false);
        return new PartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PartViewHolder holder, int position) {
        PartEntity part = parts.get(position);

        // Remove previous text watchers to avoid infinite loops/multiple triggers
        if (holder.etTitle.getTag() instanceof TextWatcher) {
            holder.etTitle.removeTextChangedListener((TextWatcher) holder.etTitle.getTag());
        }
        if (holder.etWatched.getTag() instanceof TextWatcher) {
            holder.etWatched.removeTextChangedListener((TextWatcher) holder.etWatched.getTag());
        }
        if (holder.etTotal.getTag() instanceof TextWatcher) {
            holder.etTotal.removeTextChangedListener((TextWatcher) holder.etTotal.getTag());
        }

        holder.etTitle.setText(part.partTitle);
        holder.etWatched.setText(String.valueOf(part.watchedEpisodes));
        holder.etTotal.setText(String.valueOf(part.totalEpisodes));

        TextWatcher titleWatcher = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                part.partTitle = s.toString();
            }
        };
        holder.etTitle.addTextChangedListener(titleWatcher);
        holder.etTitle.setTag(titleWatcher);

        TextWatcher watchedWatcher = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                try {
                    part.watchedEpisodes = Integer.parseInt(s.toString());
                } catch (NumberFormatException e) {
                    part.watchedEpisodes = 0;
                }
            }
        };
        holder.etWatched.addTextChangedListener(watchedWatcher);
        holder.etWatched.setTag(watchedWatcher);

        TextWatcher totalWatcher = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                try {
                    part.totalEpisodes = Integer.parseInt(s.toString());
                } catch (NumberFormatException e) {
                    part.totalEpisodes = 0;
                }
            }
        };
        holder.etTotal.addTextChangedListener(totalWatcher);
        holder.etTotal.setTag(totalWatcher);

        holder.btnRemove.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION) {
                parts.remove(currentPos);
                notifyItemRemoved(currentPos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return parts.size();
    }

    public static class PartViewHolder extends RecyclerView.ViewHolder {
        EditText etTitle, etWatched, etTotal;
        ImageButton btnRemove;

        public PartViewHolder(@NonNull View itemView) {
            super(itemView);
            etTitle = itemView.findViewById(R.id.etPartTitle);
            etWatched = itemView.findViewById(R.id.etWatched);
            etTotal = itemView.findViewById(R.id.etTotal);
            btnRemove = itemView.findViewById(R.id.btnRemovePart);
        }
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
