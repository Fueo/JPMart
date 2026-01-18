package com.example.mob2041_assignment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.DAO.ReceiptDetailDAO;
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Employee;
import com.example.mob2041_assignment.model.Product;
import com.example.mob2041_assignment.model.Receipt;
import com.example.mob2041_assignment.model.ReceiptDetail;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class ReceiptAdapter extends RecyclerView.Adapter<ReceiptAdapter.ReceiptViewHolder> {
    ProductDAO productDAO;
    ReceiptDetailDAO receiptDetailDAO;

    private Context context;
    private ArrayList<Receipt> receiptList;
    private onReceiptListener listener;

    public interface onReceiptListener {
        void onAction (Receipt receipt);
    }

    public ReceiptAdapter(Context context, ArrayList<Receipt> receiptList) {
        this.context = context;
        this.receiptList = receiptList;
        productDAO = new ProductDAO(context);
        receiptDetailDAO = new ReceiptDetailDAO(context);
    }

    public void setListener(onReceiptListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_receipt, parent, false);
        return new ReceiptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        Receipt receipt = receiptList.get(position);

        holder.tvReceiptId.setText(receipt.getId());
        holder.tvDate.setText(receipt.getCreateAt());
        holder.tvCustomer.setText(receipt.getCustomer().getName());
        holder.tvEmployee.setText(receipt.getEmployee().getName());
        holder.tvSum.setText(formatCurrency(receipt.getSum()));

        // Xử lý xổ xuống/xếp gọn receiptDetail
        holder.ivDropdown.setOnClickListener(v -> {
            if (holder.detailContainer.getChildCount() == 0) {
                ArrayList<ReceiptDetail> listReceiptDetail = receiptDetailDAO.getDetailsByReceiptId(receipt.getId());
                showReceiptDetails(holder.detailContainer, listReceiptDetail);
                holder.detailContainer.setVisibility(View.VISIBLE);
                holder.viewLine.setVisibility(View.VISIBLE);
                holder.ivDropdown.setImageResource(R.drawable.ic_dropup);
            } else {
                holder.detailContainer.removeAllViews();
                holder.detailContainer.setVisibility(View.GONE);
                holder.viewLine.setVisibility(View.GONE);
                holder.ivDropdown.setImageResource(R.drawable.ic_dropdown);
            }
        });

        holder.ivDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAction(receipt);
            }
            // Ví dụ: show dialog xác nhận rồi xóa
        });
    }

    @Override
    public int getItemCount() {
        return receiptList.size();
    }

    private void showReceiptDetails(LinearLayout container, ArrayList<ReceiptDetail> details) {
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        container.removeAllViews();
        for (ReceiptDetail detail : details) {
            Product product = productDAO.getProductById(detail.getProductId());
            View view = inflater.inflate(R.layout.item_receipt_detail, container, false);

            TextView tvName = view.findViewById(R.id.tvName);
            TextView tvQuantity = view.findViewById(R.id.tvQuantity);
            TextView tvPrice = view.findViewById(R.id.tvPrice);

            tvName.setText(product.getName());
            tvQuantity.setText(String.valueOf(detail.getQuantity()));
            tvPrice.setText(formatCurrency(product.getPrice() * detail.getQuantity()));

            container.addView(view);
        }
    }

    public static class ReceiptViewHolder extends RecyclerView.ViewHolder {
        TextView tvReceiptId, tvDate, tvCustomer, tvEmployee, tvSum;
        ImageView ivDropdown, ivDelete;
        View viewLine;
        LinearLayout detailContainer;

        public ReceiptViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReceiptId = itemView.findViewById(R.id.tvReceiptId);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvCustomer = itemView.findViewById(R.id.tvCustomer);
            tvEmployee = itemView.findViewById(R.id.tvEmployee);
            tvSum = itemView.findViewById(R.id.tvSum);
            ivDropdown = itemView.findViewById(R.id.ivDropdown);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            viewLine = itemView.findViewById(R.id.viewLine);
            detailContainer = itemView.findViewById(R.id.detailContainer);
            // Detail container sẽ là cha của các item_receipt_detail được add vào
            // Thêm detailContainer vào cuối layout
        }
    }

    public static String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount) + "đ";
    }

    public void updateList(ArrayList<Receipt> newList) {
        receiptList.clear();
        receiptList.addAll(newList);
        notifyDataSetChanged();
    }
}
