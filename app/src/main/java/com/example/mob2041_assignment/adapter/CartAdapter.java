package com.example.mob2041_assignment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mob2041_assignment.DAO.CartDAO;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Cart;
import com.example.mob2041_assignment.model.Product;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private ArrayList<Cart> cartList;
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private OnCartActionListener listener;

    public interface OnCartActionListener {
        void onCartChanged(); // khi tăng/giảm/xóa số lượng
    }

    public CartAdapter(Context context, ArrayList<Cart> cartList, OnCartActionListener listener) {
        this.context = context;
        this.cartList = cartList;
        this.listener = listener;
        this.productDAO = new ProductDAO(context);
        this.cartDAO = new CartDAO(context);
    }

    public void setData(ArrayList<Cart> newList) {
        this.cartList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Cart cart = cartList.get(position);
        Product product = productDAO.getProductById(cart.getProductId());

        if (product == null) return;
        double sum = product.getPrice() * cart.getQuantity();
        holder.tvPrice.setText((formatPrice(sum)));
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(formatPrice(sum));
        holder.tvQuantity.setText(String.valueOf(cart.getQuantity()));

        if (product.getImage() != 0) {
            Glide.with(context)
                    .load(holder.ivAvatar.getDrawable())
                    .circleCrop()
                    .into(holder.ivAvatar);
        }

        // Tăng số lượng
        holder.tvPlus.setOnClickListener(v -> {
            if (cart.getQuantity() < product.getQuantity()) {
                cart.setQuantity(cart.getQuantity() + 1);
                cartDAO.updateCart(cart);
                notifyItemChanged(position);
                double sumUpdate = product.getPrice() * cart.getQuantity();
                holder.tvPrice.setText((formatPrice(sumUpdate)));
                listener.onCartChanged();
            } else {
                Toast.makeText(context, context.getString(R.string.err_maximum_quantity), Toast.LENGTH_SHORT).show();
                return;
            }
        });

        // Giảm số lượng
        holder.tvMinus.setOnClickListener(v -> {
            if (cart.getQuantity() > 1) {
                cart.setQuantity(cart.getQuantity() - 1);
                cartDAO.updateCart(cart);
                notifyItemChanged(position);

                double sumUpdate = product.getPrice() * cart.getQuantity();
                holder.tvPrice.setText((formatPrice(sumUpdate)));
                listener.onCartChanged();
            } else {
                Toast.makeText(context, context.getString(R.string.min_quantity_warning), Toast.LENGTH_SHORT).show();
            }
        });

        // Xóa sản phẩm khỏi giỏ
        holder.ivDelete.setOnClickListener(v -> {
            cartDAO.deleteCart(cart.getProductId());
            cartList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartList.size());
            listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cartList != null ? cartList.size() : 0;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar, ivDelete;
        TextView tvName, tvPrice, tvQuantity, tvPlus, tvMinus;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.ivAvatar);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvPlus = itemView.findViewById(R.id.tvPlus);
            tvMinus = itemView.findViewById(R.id.tvMinus);
        }
    }

    private String formatPrice(double price) {
        return new DecimalFormat("#,###").format(price) + "đ";
    }

    public double getAllSum() {
        double allSum = 0;
        for (Cart cart : cartList) {
            Product product = productDAO.getProductById(cart.getProductId());
            allSum += cart.getQuantity() * product.getPrice();
        }
        return allSum;
    }
}
