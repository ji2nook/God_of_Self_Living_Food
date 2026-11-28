package com.termproject.godofselfliving.Food;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.termproject.godofselfliving.R;

import java.util.ArrayList;

public class FoodLeftoverAdapter extends RecyclerView.Adapter<FoodLeftoverAdapter.ItemViewHolder> {

    private ArrayList<FoodLeftoverData> listData = new ArrayList<>();
    private Context context;

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.foodleftover_item_list, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.onBind(listData.get(position));

        //아이템 클릭 시 데이터를 보내며 foodRecipeActivity 호출
        holder.card_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                int mPosition = holder.getAdapterPosition();

                Context context = view.getContext();

                Intent foodRecipeActivity = new Intent(context, FoodRecipeActivity.class);

                foodRecipeActivity.putExtra("name", listData.get(mPosition).getTv_foodName());
                foodRecipeActivity.putExtra("ingr", listData.get(mPosition).getText_ingredients_original());
                foodRecipeActivity.putExtra("image", listData.get(mPosition).getIv_foodLeftover());

                ((FoodLeftoverActivity)context).startActivity(foodRecipeActivity);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listData.size();
    }

    void addItem(FoodLeftoverData data) {
        listData.add(data);
    }


    public class ItemViewHolder extends RecyclerView.ViewHolder{
        private TextView tv_foodName;
        private TextView tv_ingredients;
        private ImageView iv_foodLeftover;

        CardView card_view;

        public ItemViewHolder(View itemView) {
            super(itemView);

            tv_foodName = itemView.findViewById(R.id.tv_foodName);
            tv_ingredients = itemView.findViewById(R.id.tv_ingredients);
            iv_foodLeftover = itemView.findViewById(R.id.iv_foodLeftover);

            GradientDrawable drawable = (GradientDrawable) context.getDrawable(R.drawable.image_corner);

            iv_foodLeftover.setBackground(drawable);
            iv_foodLeftover.setClipToOutline(true);

            card_view = itemView.findViewById(R.id.cv_foodleftover);
        }

        //TextView, ImageView에 데이터 삽입
        void onBind(FoodLeftoverData data) {
            tv_foodName.setText(data.getTv_foodName());
            tv_ingredients.setText(data.getTv_ingredients());
            Glide.with(itemView).load(data.getIv_foodLeftover()).into(iv_foodLeftover);
        }
    }
}
