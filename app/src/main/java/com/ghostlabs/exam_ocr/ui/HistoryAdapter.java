package com.ghostlabs.exam_ocr.ui;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.data.OcrResult;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(OcrResult result);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(OcrResult result);
    }

    private List<OcrResult> results = new ArrayList<>();
    private OnItemClickListener itemClickListener;
    private OnDeleteClickListener deleteClickListener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    public void setResults(List<OcrResult> newResults) {
        this.results = newResults != null ? newResults : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OcrResult result = results.get(position);
        holder.bind(result, itemClickListener, deleteClickListener);
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtStudentName;
        private final TextView txtRollNo;
        private final TextView txtCourseDate;
        private final TextView txtGrandTotal;
        private final ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtStudentName = itemView.findViewById(R.id.txt_row_student_name);
            txtRollNo = itemView.findViewById(R.id.txt_row_roll_no);
            txtCourseDate = itemView.findViewById(R.id.txt_row_course_date);
            txtGrandTotal = itemView.findViewById(R.id.txt_row_grand_total);
            btnDelete = itemView.findViewById(R.id.btn_row_delete);
        }

        public void bind(OcrResult result, OnItemClickListener itemClickListener, OnDeleteClickListener deleteClickListener) {
            String name = TextUtils.isEmpty(result.getStudentName()) ? "Unknown Student" : result.getStudentName();
            String roll = TextUtils.isEmpty(result.getRollNo()) ? "No Roll No" : "Roll: " + result.getRollNo();
            String course = TextUtils.isEmpty(result.getCourseCodeAndName()) ? "Exam" : result.getCourseCodeAndName();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            String dateStr = sdf.format(new Date(result.getCreatedTimestamp()));

            txtStudentName.setText(name);
            txtRollNo.setText(roll);
            txtCourseDate.setText(course + " • " + dateStr);

            String total = TextUtils.isEmpty(result.getGrandTotal()) ? "N/A" : "Total: " + result.getGrandTotal();
            txtGrandTotal.setText(total);

            itemView.setOnClickListener(v -> {
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(result);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (deleteClickListener != null) {
                    deleteClickListener.onDeleteClick(result);
                }
            });
        }
    }
}
