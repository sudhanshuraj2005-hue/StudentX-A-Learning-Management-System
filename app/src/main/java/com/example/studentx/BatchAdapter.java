package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BatchAdapter extends RecyclerView.Adapter<BatchAdapter.ViewHolder> {

    Context context;
    ArrayList<Batch> batchList;
    OnBatchClickListener listener;

    public interface OnBatchClickListener {
        void onBatchClick(Batch batch);
    }

    public BatchAdapter(Context context, ArrayList<Batch> batchList, OnBatchClickListener listener) {
        this.context = context;
        this.batchList = batchList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_batch, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Batch batch = batchList.get(position);
        holder.txtBatchName.setText(batch.getBatchName());
        holder.txtBatchCourse.setText("Course: " + batch.getCourseId());
        holder.txtBatchMentor.setText("Mentor: " + batch.getMentor());

        holder.itemView.setOnClickListener(v -> listener.onBatchClick(batch));
    }

    @Override
    public int getItemCount() {
        return batchList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBatchName, txtBatchCourse, txtBatchMentor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBatchName = itemView.findViewById(R.id.txtBatchName);
            txtBatchCourse = itemView.findViewById(R.id.txtBatchCourse);
            txtBatchMentor = itemView.findViewById(R.id.txtBatchMentor);
        }
    }
}
