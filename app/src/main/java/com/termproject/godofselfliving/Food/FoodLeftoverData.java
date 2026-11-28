package com.termproject.godofselfliving.Food;

//FoodLeftoverActivity의 RecyclerView에서 사용할 데이터 FoodLeftoverData의 getter/setter
public class FoodLeftoverData {

    private String iv_foodLeftover;
    private String tv_foodName;
    private String tv_ingredients;

    //FoodRecipeActivity에서 사용할 '재료' 문자열 추가 생성
    private String text_ingredients_original;

    public String getIv_foodLeftover() { return iv_foodLeftover; }

    public void setIv_foodLeftover(String iv_foodLeftover) { this.iv_foodLeftover = iv_foodLeftover; }

    public String getTv_foodName() { return tv_foodName; }

    public void setTv_foodName(String tv_foodName) { this.tv_foodName = tv_foodName; }

    public String getTv_ingredients() { return tv_ingredients; }

    public void setTv_ingredients(String tv_ingredients) { this.tv_ingredients = tv_ingredients; }

    public String getText_ingredients_original() { return text_ingredients_original; }

    public void setText_ingredients_original(String text_ingredients_original) { this.text_ingredients_original = text_ingredients_original; }
}
