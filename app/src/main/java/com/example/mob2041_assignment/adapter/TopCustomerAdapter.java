package com.example.mob2041_assignment.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.ReceiptDAO;
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Receipt;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class TopCustomerAdapter extends RecyclerView.Adapter<TopCustomerAdapter.CustomerViewHolder> {
    private Context context;
    private ArrayList<Customer> customerList;
    ReceiptDAO receiptDAO;
    public enum ActionType {
        DELETE, EDIT
    }

    public interface OnCustomerActionListener {
        void onAction(Customer Customer, TopCustomerAdapter.ActionType action);
    }

    private OnCustomerActionListener actionListener;

    public void setOnCustomerActionListener(OnCustomerActionListener listener) {
        this.actionListener = listener;
    }

    public TopCustomerAdapter(Context context, ArrayList<Customer> CustomerList) {
        this.context = context;
        this.customerList = CustomerList;
        this.receiptDAO = new ReceiptDAO(context);
    }

    @NonNull
    @Override
    public TopCustomerAdapter.CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_topcustomer, parent, false);
        return new TopCustomerAdapter.CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopCustomerAdapter.CustomerViewHolder holder, int position) {
        Customer cus = customerList.get(position);
        holder.tvCustomerId.setText(cus.getId());
        holder.tvName.setText(cus.getName());
        double sum = 0;

        ArrayList<Receipt> listReceipt = new ArrayList<>();
        listReceipt = receiptDAO.getReceiptsByCustomerId(cus.getId());
        for (Receipt receipt : listReceipt) {
            sum += receipt.getSum();
        }

        holder.tvSum.setText(formatCurrency(sum));
    }

    @Override
    public int getItemCount() {
        return customerList != null ? customerList.size() : 0;
    }

    // ViewHolder
    public static class CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerId, tvName, tvSum;

        public CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerId = itemView.findViewById(R.id.tvCustomerId);
            tvName = itemView.findViewById(R.id.tvName);
            tvSum = itemView.findViewById(R.id.tvSum);
        }
    }

    public void updateList(ArrayList<Customer> newList) {
        customerList.clear();
        customerList.addAll(newList);
        notifyDataSetChanged();
    }

    public static String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount) + "đ";
    }
}
