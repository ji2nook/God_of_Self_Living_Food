package com.termproject.godofselfliving.Food;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.termproject.godofselfliving.R;

import java.util.ArrayList;

public class FoodRecipeAdapter extends RecyclerView.Adapter<FoodRecipeAdapter.ItemViewHolder> {

    private ArrayList<FoodRecipeData> listData = new ArrayList<>();
    private Context context;

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.foodrecipe_item_list, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.onBind(listData.get(position));
    }

    @Override
    public int getItemCount() { return listData.size(); }

    void addItem(FoodRecipeData data) { listData.add(data); }

    public class ItemViewHolder extends RecyclerView.ViewHolder {
        private TextView tv_recipemanual;
        private ImageView iv_recipemanualimage;

        public ItemViewHolder(View itemView) {
            super(itemView);

            tv_recipemanual = itemView.findViewById(R.id.tv_recipemanual);
            iv_recipemanualimage = itemView.findViewById(R.id.iv_recipemanualimage);
        }

        void onBind(FoodRecipeData data) {
            tv_recipemanual.setText(data.getTv_recipemanual());

            if (data.getIv_recipemanualimage() != null)
                Glide.with(itemView).load(data.getIv_recipemanualimage()).into(iv_recipemanualimage);
            else
                iv_recipemanualimage.setVisibility(View.GONE);
        }
    }
}
