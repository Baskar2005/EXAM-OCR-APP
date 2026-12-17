package com.ghostlabs.exam_ocr.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.data.OcrQueueItem;

import java.util.ArrayList;
import java.util.List;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.ViewHolder> {

    public interface OnItemRemoveListener {
        void onRemove(int position);
    }

    private List<OcrQueueItem> items = new ArrayList<>();
    private OnItemRemoveListener removeListener;

    public void setOnItemRemoveListener(OnItemRemoveListener listener) {
        this.removeListener = listener;
    }

    public void setItems(List<OcrQueueItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_queue_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OcrQueueItem item = items.get(position);
        holder.bind(item, position, removeListener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgThumb;
        private final TextView txtName;
        private final ProgressBar progress;
        private final ImageView imgStatus;
        private final ImageButton btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb = itemView.findViewById(R.id.img_queue_thumb);
            txtName = itemView.findViewById(R.id.txt_queue_name);
            progress = itemView.findViewById(R.id.progress_queue_item);
            imgStatus = itemView.findViewById(R.id.img_queue_status);
            btnRemove = itemView.findViewById(R.id.btn_queue_remove);
        }

        public void bind(OcrQueueItem item, int position, OnItemRemoveListener removeListener) {
            imgThumb.setImageURI(item.getUri());
            txtName.setText(item.getImageName());

            switch (item.getStatus()) {
                case QUEUED:
                    progress.setVisibility(View.GONE);
                    imgStatus.setVisibility(View.GONE);
                    btnRemove.setVisibility(View.VISIBLE);
                    break;
                case OPTIMIZING:
                case UPLOADING:
                    progress.setVisibility(View.VISIBLE);
                    imgStatus.setVisibility(View.GONE);
                    btnRemove.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progress.setVisibility(View.GONE);
                    imgStatus.setVisibility(View.VISIBLE);
                    imgStatus.setImageResource(R.drawable.ic_check_circle);
                    imgStatus.setColorFilter(itemView.getContext().getColor(android.R.color.holo_green_light));
                    btnRemove.setVisibility(View.VISIBLE);
                    break;
                case ERROR:
                    progress.setVisibility(View.GONE);
                    imgStatus.setVisibility(View.VISIBLE);
                    imgStatus.setImageResource(R.drawable.ic_error);
                    imgStatus.setColorFilter(itemView.getContext().getColor(android.R.color.holo_red_light));
                    btnRemove.setVisibility(View.VISIBLE);
                    break;
            }

            btnRemove.setOnClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onRemove(position);
                }
            });
        }
    }
}
