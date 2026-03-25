package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class DomainAdapter extends RecyclerView.Adapter<DomainAdapter.DomainViewHolder> {

    private Context context;
    private List<Domain> domainList;

    public DomainAdapter(Context context, List<Domain> domainList) {
        this.context = context;
        this.domainList = domainList;
    }

    @NonNull
    @Override
    public DomainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_domain, parent, false);
        return new DomainViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DomainViewHolder holder, int position) {
        Domain domain = domainList.get(position);
        holder.txtDomainName.setText(domain.getName());
        Glide.with(context).load(domain.getLogoUrl()).into(holder.imgDomain);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, QuizListActivity.class);
            intent.putExtra("domainName", domain.getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return domainList.size();
    }

    public static class DomainViewHolder extends RecyclerView.ViewHolder {
        ImageView imgDomain;
        TextView txtDomainName;

        public DomainViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDomain = itemView.findViewById(R.id.imgDomain);
            txtDomainName = itemView.findViewById(R.id.txtDomainName);
        }
    }
}

