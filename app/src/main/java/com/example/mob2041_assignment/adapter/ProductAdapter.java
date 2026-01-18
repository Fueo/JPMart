package com.example.mob2041_assignment.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Product;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private ArrayList<Product> productList;
    private OnProductListener listener;

    public enum ActionType {
        DELETE, EDIT, CART
    }

    public interface OnProductListener {
        void onAction (Product product, ProductAdapter.ActionType actionType);
    }

    public ProductAdapter(Context context, ArrayList<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    public void updateList(ArrayList<Product> newList) {
        this.productList.clear();
        this.productList = newList;
        notifyDataSetChanged();
    }

    public void setListener(OnProductListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        if (product == null) return;

        holder.tvId.setText(product.getId());
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(formatPrice(product.getPrice()));
        if (product.getQuantity() == 0) {
            holder.tvQuantity.setText(context.getString(R.string.outOfStock));
            holder.tvQuantity.setTextColor(context.getResources().getColor(R.color.red));
            holder.ivCart.setVisibility(View.GONE);
        }
        else {
            holder.tvQuantity.setText(String.valueOf(product.getQuantity()));
            holder.tvQuantity.setTextColor(Color.parseColor("#444444"));
            holder.ivCart.setVisibility(View.VISIBLE);


        }
        holder.tvCategory.setText(product.getCategory().getName());


        if (product.getImage() != 0) {
            Glide.with(context)
                    .load(product.getImage())
                    .circleCrop()
                    .into(holder.ivAvatar);
        } else {
            // Đặt ảnh mặc định nếu không có
            Glide.with(context)
                    .load(R.drawable.product_icon)
                    .circleCrop()
                    .into(holder.ivAvatar);
        }

        // Click actions
        holder.ivDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAction(product, ProductAdapter.ActionType.DELETE);
            }
        });

        holder.ivEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAction(product, ProductAdapter.ActionType.EDIT);
            }
        });

        holder.ivCart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAction(product, ProductAdapter.ActionType.CART);
            }
        });
    }

    @Override
    public int getItemCount() {
        return (productList == null) ? 0 : productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar, ivEdit, ivDelete, ivCart;
        TextView tvId, tvName, tvPrice, tvQuantity, tvCategory;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.ivAvatar);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            ivCart = itemView.findViewById(R.id.ivCart);
            tvId = itemView.findViewById(R.id.tvAccountId);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvCategory = itemView.findViewById(R.id.tvProdCate); // Đang dùng TextView hiển thị tên category
        }
    }

    // Định dạng tiền: ví dụ 15000 -> "15.000đ"
    private String formatPrice(double price) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(price) + "đ";
    }
}
