package com.example.mob2041_assignment.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Employee;

import java.util.ArrayList;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private Context context;
    private ArrayList<Category> categoryList;
    ProductDAO productDAO;

    public enum ActionType {
        DELETE, EDIT
    }

    public interface OnCategoryActionListener {
        void onAction(Category category, CategoryAdapter.ActionType action);
    }

    private OnCategoryActionListener actionListener;

    public void setOnCategoryActionListener(OnCategoryActionListener listener) {
        this.actionListener = listener;
    }

    public CategoryAdapter(Context context, ArrayList<Category> categoryList) {
        this.context = context;
        this.categoryList = categoryList;
        productDAO = new ProductDAO(context);
    }

    @NonNull
    @Override
    public CategoryAdapter.CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryAdapter.CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryAdapter.CategoryViewHolder holder, int position) {
        Category cate = categoryList.get(position);
        int ProductQuantity = 0;
        ProductQuantity = productDAO.getProductsByCategoryId(cate.getId()).size();
        holder.tvCateId.setText(cate.getId());
        holder.tvCateName.setText(cate.getName());
        holder.tvProduct.setText(String.valueOf(ProductQuantity));

        holder.ivDelete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(cate, ActionType.DELETE);
            }
        });

        holder.ivEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(cate, ActionType.EDIT);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryList != null ? categoryList.size() : 0;
    }

    // ViewHolder
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCateId, tvCateName, tvProduct;
        ImageView ivDelete, ivEdit;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCateId = itemView.findViewById(R.id.tvCateId);
            tvCateName = itemView.findViewById(R.id.tvCateName);
            tvProduct = itemView.findViewById(R.id.tvProduct);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            ivEdit = itemView.findViewById(R.id.ivEdit);
        }
    }

    public void updateList(ArrayList<Category> newList) {
        categoryList.clear();
        categoryList.addAll(newList);
        notifyDataSetChanged();
    }
}
