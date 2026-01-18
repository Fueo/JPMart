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
import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.Employee;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private Context context;
    private ArrayList<Employee> employeeList;

    public enum ActionType {
        DELETE, EDIT, VIEW
    }

    public interface OnEmployeeActionListener {
        void onAction(Employee employee, ActionType action);
    }

    private OnEmployeeActionListener actionListener;

    public void setOnEmployeeActionListener(OnEmployeeActionListener listener) {
        this.actionListener = listener;
    }

    public EmployeeAdapter(Context context, ArrayList<Employee> employeeList) {
        this.context = context;
        this.employeeList = employeeList;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_employee, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee emp = employeeList.get(position);
        holder.tvAccountId.setText(emp.getEmployeeId());
        holder.tvName.setText(emp.getName());
        holder.tvRole.setText(getRoleName(emp.getRole()));
        holder.tvSalary.setText(formatCurrency(emp.getSalary()));
        holder.ivAvatar.setImageResource(emp.getAvatar() != -1 ? emp.getAvatar() : R.drawable.avatar);

        Glide.with(context)
                .load(holder.ivAvatar.getDrawable())
                .circleCrop() // Nếu muốn bo tròn
                .into(holder.ivAvatar);

        holder.ivDelete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(emp, ActionType.DELETE);
            }
        });

        holder.ivEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(emp, ActionType.EDIT);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAction(emp, ActionType.VIEW);
            }
        });
    }

    @Override
    public int getItemCount() {
        return employeeList != null ? employeeList.size() : 0;
    }

    // Optional: đổi role số thành tên vai trò
    private String getRoleName(int role) {
        switch (role) {
            case 0:
                return context.getString(R.string.employee);
            case 1:
                return context.getString(R.string.manager);
            default:
                return context.getString(R.string.undefined);
        }
    }

    // ViewHolder
    public static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView tvAccountId, tvName, tvRole, tvSalary;
        ImageView ivAvatar, ivDelete, ivEdit;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAccountId = itemView.findViewById(R.id.tvAccountId);
            tvName = itemView.findViewById(R.id.tvName);
            tvRole = itemView.findViewById(R.id.tvRole);
            ivAvatar = itemView.findViewById(R.id.ivAvatar);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            ivEdit = itemView.findViewById(R.id.ivEdit);
        }
    }

    public static String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount) + "đ";
    }

    public void updateList(ArrayList<Employee> newList) {
        employeeList.clear();
        employeeList.addAll(newList);
        notifyDataSetChanged();
    }
}
