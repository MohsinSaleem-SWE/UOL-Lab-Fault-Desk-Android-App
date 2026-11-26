package com.example.uollabfaultdesk;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class FaultAdapter extends RecyclerView.Adapter<FaultAdapter.FaultViewHolder> {

    private ArrayList<FaultReport> faultList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(FaultReport report);
    }

    public FaultAdapter(ArrayList<FaultReport> faultList,
                        OnItemClickListener listener) {
        this.faultList = faultList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FaultViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                              int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fault, parent, false);

        return new FaultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FaultViewHolder holder,
                                 int position) {

        FaultReport report = faultList.get(position);

        holder.tvLabRoom.setText("Lab: " + report.getLabRoom());
        holder.tvPcNumber.setText("PC: " + report.getPcNumber());
        holder.tvProblem.setText("Problem: " + report.getProblem());
        holder.tvPriority.setText("Priority: " + report.getPriority());
        holder.tvStatus.setText("Status: " + report.getStatus());

        boolean fixed = "Fixed".equalsIgnoreCase(report.getStatus());

        holder.cardView.setCardBackgroundColor(
                fixed ? Color.LTGRAY : Color.WHITE
        );

        holder.itemView.setOnClickListener(v -> {
            if (!fixed && listener != null) {
                listener.onItemClick(report);
            }
        });
    }

    @Override
    public int getItemCount() {
        return faultList.size();
    }

    public static class FaultViewHolder extends RecyclerView.ViewHolder {

        CardView cardView;
        TextView tvLabRoom, tvPcNumber, tvProblem,
                tvPriority, tvStatus;

        public FaultViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = (CardView) itemView;

            tvLabRoom = itemView.findViewById(R.id.tvLabRoom);
            tvPcNumber = itemView.findViewById(R.id.tvPcNumber);
            tvProblem = itemView.findViewById(R.id.tvProblem);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
