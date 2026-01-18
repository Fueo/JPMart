package com.example.mob2041_assignment.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.R;

import java.util.ArrayList;
import java.util.Arrays;

public class BannerHomeAdapter extends RecyclerView.Adapter<BannerHomeAdapter.ViewHolder>{
    private final ArrayList<Integer> bannerList;
    private final Context context;

    public BannerHomeAdapter(Context context, ArrayList<Integer> bannerList) {
        this.context = context;
        this.bannerList = bannerList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBanner;

        public ViewHolder(View itemView) {
            super(itemView);
            imgBanner = itemView.findViewById(R.id.imgBanner);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = ((Activity) context).getLayoutInflater();
        View view = inflater.inflate(R.layout.item_banner, parent, false);
        return new BannerHomeAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(BannerHomeAdapter.ViewHolder holder, int position) {
        Integer item = bannerList.get(position);
        holder.imgBanner.setImageResource(bannerList.get(position));
    }

    @Override
    public int getItemCount() {
        return bannerList.size();
    }
}
