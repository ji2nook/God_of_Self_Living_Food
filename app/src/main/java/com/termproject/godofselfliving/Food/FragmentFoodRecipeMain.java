package com.termproject.godofselfliving.Food;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.termproject.godofselfliving.R;

public class FragmentFoodRecipeMain extends Fragment {

    public FragmentFoodRecipeMain() {

    }

    TextView tv_recipename;
    TextView tv_recipeingredients;
    ImageView iv_recipeimage;

    private View view;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_foodrecipemain, container, false);

        String recipeName = getArguments().getString("sendName");
        String recipeIngr = getArguments().getString("sendIngr");
        String recipeImage = getArguments().getString("sendImage");

        tv_recipename = view.findViewById(R.id.tv_recipename);
        tv_recipeingredients = view.findViewById(R.id.tv_recipeingredients);
        iv_recipeimage = view.findViewById(R.id.iv_recipeimage);

        tv_recipename.setText(recipeName);
        tv_recipeingredients.setText(recipeIngr);
        Glide.with(FragmentFoodRecipeMain.this).load(recipeImage).into(iv_recipeimage);

        return view;
    }
}
