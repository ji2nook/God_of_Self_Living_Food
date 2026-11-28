package com.termproject.godofselfliving.Food;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.termproject.godofselfliving.BasicActivity;
import com.termproject.godofselfliving.MainActivity;
import com.termproject.godofselfliving.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;

import java.util.ArrayList;
import java.util.Arrays;

public class FoodTodayActivity extends BasicActivity {

    private CheckBox chk_kor, chk_eng, chk_chn, chk_jpn, chk_asia;
    private TextView tv_menuname;
    private Button btn_foodtodayresult;
    private ImageButton btn_FoodtodayToMain;
    private ImageView iv_menuimage;

    final ArrayList<String> kor = new ArrayList<>(Arrays.asList("곱창", "김치찌개", "떡볶이", "비빔밥", "삼겹살", "족발", "치킨"));
    final ArrayList<String> eng = new ArrayList<>(Arrays.asList("리조또", "샌드위치", "스테이크", "타코", "파스타", "피자", "햄버거"));
    final ArrayList<String> chn = new ArrayList<>(Arrays.asList("동파육", "마라탕", "잡채덮밥", "짜장면", "짬뽕", "탕수육", "훠궈"));
    final ArrayList<String> jpn = new ArrayList<>(Arrays.asList("가츠동", "돈카츠", "라멘", "메밀소바", "사케동", "초밥", "텐동"));
    final ArrayList<String> asia = new ArrayList<>(Arrays.asList("나시고랭", "똠얌꿍", "쌀국수", "양꼬치", "월남쌈", "카레", "케밥"));

    public static Context mContext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_today);
        mContext = this;

        //배너 광고 출력
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(@NonNull InitializationStatus initializationStatus) {
            }
        });

        AdView adView = new AdView(this);
        adView = findViewById(R.id.adViewFoodToday);
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

        //처음 액티비티 실행 시 결과 레이아웃 숨기기기
        LinearLayout layout_foodtodayresult = (LinearLayout) findViewById(R.id.layout_foodtodayresult);
        layout_foodtodayresult.setVisibility(View.INVISIBLE);

        chk_kor = findViewById(R.id.chk_kor);
        chk_eng = findViewById(R.id.chk_eng);
        chk_chn = findViewById(R.id.chk_chn);
        chk_jpn = findViewById(R.id.chk_jpn);
        chk_asia = findViewById(R.id.chk_asia);
        tv_menuname = findViewById(R.id.tv_menuname);
        btn_foodtodayresult = findViewById(R.id.btn_foodtodayresult);
        iv_menuimage = findViewById(R.id.iv_menuimage);

        btn_foodtodayresult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<String> allList = new ArrayList<>();

                //체크박스 미선택 시 Toast Message 출력
                if (!chk_kor.isChecked() && !chk_eng.isChecked() && !chk_chn.isChecked() && !chk_jpn.isChecked() && !chk_asia.isChecked())
                    Toast.makeText(FoodTodayActivity.mContext, "옵션을 하나 이상 선택해 주세요!", Toast.LENGTH_SHORT).show();
                else {
                    //체크박스 선택한 옵션 리스트를 전체 리스트인 allList에 추가
                    if (chk_kor.isChecked()) {
                        allList.addAll(kor);
                    }
                    if (chk_eng.isChecked()) {
                        allList.addAll(eng);
                    }
                    if (chk_chn.isChecked()) {
                        allList.addAll(chn);
                    }
                    if (chk_jpn.isChecked()) {
                        allList.addAll(jpn);
                    }
                    if (chk_asia.isChecked()) {
                        allList.addAll(asia);
                    }

                    //0 ~ (allList 요소 개수) 사이의 난수 발생
                    int ran_num = (int)(Math.random() * allList.size());
                    //allList 요소 중 난수 ran_num번째 음식 출력
                    String str_result = allList.get(ran_num);
                    tv_menuname.setText(str_result);
                    switch (str_result) {
                        case "곱창" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_01);
                            break;
                        case "김치찌개" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_02);
                            break;
                        case "떡볶이" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_03);
                            break;
                        case "비빔밥" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_04);
                            break;
                        case "삼겹살" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_05);
                            break;
                        case "족발" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_06);
                            break;
                        case "치킨" :
                            iv_menuimage.setImageResource(R.drawable.food_kor_07);
                            break;
                        case "리조또" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_01);
                            break;
                        case "샌드위치" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_02);
                            break;
                        case "스테이크" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_03);
                            break;
                        case "타코" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_04);
                            break;
                        case "파스타" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_05);
                            break;
                        case "피자" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_06);
                            break;
                        case "햄버거" :
                            iv_menuimage.setImageResource(R.drawable.food_eng_07);
                            break;
                        case "동파육" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_01);
                            break;
                        case "마라탕" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_02);
                            break;
                        case "잡채덮밥" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_03);
                            break;
                        case "짜장면" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_04);
                            break;
                        case "짬뽕" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_05);
                            break;
                        case "탕수육" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_06);
                            break;
                        case "훠궈" :
                            iv_menuimage.setImageResource(R.drawable.food_chn_07);
                            break;
                        case "가츠동" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_01);
                            break;
                        case "돈카츠" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_02);
                            break;
                        case "라멘" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_03);
                            break;
                        case "메밀소바" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_04);
                            break;
                        case "사케동" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_05);
                            break;
                        case "초밥" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_06);
                            break;
                        case "텐동" :
                            iv_menuimage.setImageResource(R.drawable.food_jpn_07);
                            break;
                        case "나시고랭" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_01);
                            break;
                        case "똠얌꿍" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_02);
                            break;
                        case "쌀국수" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_03);
                            break;
                        case "양꼬치" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_04);
                            break;
                        case "월남쌈" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_05);
                            break;
                        case "카레" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_06);
                            break;
                        case "케밥" :
                            iv_menuimage.setImageResource(R.drawable.food_asia_07);
                            break;
                    }

                    //결과 레이아웃 표시
                    layout_foodtodayresult.setVisibility(View.VISIBLE);

                    //버튼 1회 이상 누르면 텍스트 변경
                    btn_foodtodayresult.setText("다시 추천해줘!");
                }
            }
        });

        //메인 화면으로 돌아가는 홈 버튼
        btn_FoodtodayToMain = findViewById(R.id.btn_FoodtodayToMain);

        btn_FoodtodayToMain.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                Intent intent = new Intent(FoodTodayActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }
}