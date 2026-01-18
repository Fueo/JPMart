package com.example.mob2041_assignment.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.ReceiptDAO;
import com.example.mob2041_assignment.DAO.ReceiptDetailDAO;
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Product;
import com.example.mob2041_assignment.model.Receipt;
import com.example.mob2041_assignment.model.ReceiptDetail;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class TopProductAdapter extends RecyclerView.Adapter<TopProductAdapter.CustomerViewHolder> {
    private Context context;
    private ArrayList<Product> productList;
    ReceiptDAO receiptDAO;
    ReceiptDetailDAO receiptDetailDAO;
    public enum ActionType {
        DELETE, EDIT
    }

    public interface OnCustomerActionListener {
        void onAction(Customer Customer, TopProductAdapter.ActionType action);
    }

    private OnCustomerActionListener actionListener;

    public void setOnCustomerActionListener(OnCustomerActionListener listener) {
        this.actionListener = listener;
    }

    public TopProductAdapter(Context context, ArrayList<Product> CustomerList) {
        this.context = context;
        this.productList = CustomerList;
        this.receiptDAO = new ReceiptDAO(context);
        this.receiptDetailDAO = new ReceiptDetailDAO(context);
    }

    @NonNull
    @Override
    public TopProductAdapter.CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_topproduct, parent, false);
        return new TopProductAdapter.CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopProductAdapter.CustomerViewHolder holder, int position) {
        Product prod = productList.get(position);
        int totalSold = receiptDetailDAO.getTotalSoldByProductId(prod.getId());
        holder.tvProductId.setText(prod.getId());
        holder.tvName.setText(prod.getName());
        String sold = totalSold +" "+ prod.getUnit();
        holder.tvSold.setText(sold);
        holder.tvSum.setText(formatCurrency(totalSold * prod.getPrice()));
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    // ViewHolder
    public static class CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductId, tvName, tvSold, tvSum;

        public CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductId = itemView.findViewById(R.id.tvProductId);
            tvSold = itemView.findViewById(R.id.tvSold);
            tvName = itemView.findViewById(R.id.tvName);
            tvSum = itemView.findViewById(R.id.tvSum);
        }
    }

    public void updateList(ArrayList<Product> newList) {
        productList.clear();
        productList.addAll(newList);
        notifyDataSetChanged();
    }

    public static String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount) + "đ";
    }
}
