package com.example.cityconnect.Adaptor;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cityconnect.Models.Complaint;
import com.example.cityconnect.R;

import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ViewHolder> {

    private List<Complaint> complaintList;

    public ComplaintAdapter(List<Complaint> list) {
        this.complaintList = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ensure this layout filename matches your XML exactly
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complaint, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complaint report = complaintList.get(position);

        holder.title.setText(report.getCategory());
        holder.description.setText(report.getDescription());
        holder.status.setText(report.getStatus());
        holder.date.setText(report.getDate());

        // 1. Set Status Colors Dynamically
        if ("Resolved".equalsIgnoreCase(report.getStatus())) {
            holder.status.setTextColor(Color.parseColor("#388E3C")); // Green
        } else if ("In Progress".equalsIgnoreCase(report.getStatus())) {
            holder.status.setTextColor(Color.parseColor("#1976D2")); // Blue
        } else {
            holder.status.setTextColor(Color.parseColor("#F57C00")); // Orange/Pending
        }

        // 2. Load the Clicked Image (from camera path)
        if (report.imagePath != null && !report.imagePath.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(report.imagePath)
                    .placeholder(R.drawable.ic_placeholder) // Add a placeholder image in drawable
                    .centerCrop()
                    .into(holder.imgComplaint);
        } else {
            // Default icon if no photo was taken
        }
    }

    @Override
    public int getItemCount() {
        return complaintList != null ? complaintList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, status, date;
        ImageView imgComplaint;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvHistoryTitle);
            description = itemView.findViewById(R.id.tvHistoryDescription);
            status = itemView.findViewById(R.id.tvHistoryStatus);
            date = itemView.findViewById(R.id.tvHistoryDate);
        }
    }
}