package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AssignBatchAdapter extends RecyclerView.Adapter<AssignBatchAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Batch> batchList;
    private OnBatchClickListener listener;

    public AssignBatchAdapter(Context context, ArrayList<Batch> batchList, OnBatchClickListener listener) {
        this.context = context;
        this.batchList = batchList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AssignBatchAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_batchs, parent, false); // create item_batch.xml
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignBatchAdapter.ViewHolder holder, int position) {
        Batch batch = batchList.get(position);
        holder.tvBatchName.setText(batch.getBatchName());
        holder.tvMentor.setText("Mentor: " + batch.getMentor());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onBatchClicked(batch);
        });
    }

    @Override
    public int getItemCount() {
        return batchList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBatchName, tvMentor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBatchName = itemView.findViewById(R.id.tvBatchName);
            tvMentor = itemView.findViewById(R.id.tvMentor);
        }
    }

    public interface OnBatchClickListener {
        void onBatchClicked(Batch batch);
    }
}
