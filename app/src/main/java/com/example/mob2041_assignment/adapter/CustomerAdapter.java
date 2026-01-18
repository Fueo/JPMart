package com.example.mob2041_assignment.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Customer;

import java.util.ArrayList;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {
    private Context context;
    private ArrayList<Customer> customerList;

    public enum ActionType {
        DELETE, EDIT
    }

    public interface OnCustomerActionListener {
        void onAction(Customer Customer, CustomerAdapter.ActionType action);
    }

    private OnCustomerActionListener actionListener;

    public void setOnCustomerActionListener(OnCustomerActionListener listener) {
        this.actionListener = listener;
    }

    public CustomerAdapter(Context context, ArrayList<Customer> CustomerList) {
        this.context = context;
        this.customerList = CustomerList;
    }

    @NonNull
    @Override
    public CustomerAdapter.CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_customer, parent, false);
        return new CustomerAdapter.CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerAdapter.CustomerViewHolder holder, int position) {
        Customer cus = customerList.get(position);
        String email = cus.getEmail().isEmpty() ? context.getString(R.string.empty) : cus.getEmail();
        holder.tvCustomerId.setText(cus.getId());
        holder.tvName.setText(cus.getName());
        holder.tvNumber.setText(cus.getNumber());
        holder.tvEmail.setText(email);
        holder.tvAddress.setText(cus.getAddress());

        holder.ivDelete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(cus, ActionType.DELETE);
            }
        });

        holder.ivEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(cus, ActionType.EDIT);
            }
        });
    }

    @Override
    public int getItemCount() {
        return customerList != null ? customerList.size() : 0;
    }

    // ViewHolder
    public static class CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerId, tvName, tvAddress, tvNumber, tvEmail;
        ImageView ivDelete, ivEdit;

        public CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerId = itemView.findViewById(R.id.tvCustomerId);
            tvName = itemView.findViewById(R.id.tvName);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvNumber = itemView.findViewById(R.id.tvNumber);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            ivEdit = itemView.findViewById(R.id.ivEdit);
        }
    }

    public void updateList(ArrayList<Customer> newList) {
        customerList.clear();
        customerList.addAll(newList);
        notifyDataSetChanged();
    }
}
