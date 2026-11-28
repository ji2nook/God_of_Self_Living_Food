package com.termproject.godofselfliving.Food;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

import com.termproject.godofselfliving.BasicActivity;
import com.termproject.godofselfliving.CommunityAndMember.CommunityActivity;
import com.termproject.godofselfliving.MainActivity;
import com.termproject.godofselfliving.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;

public class FoodActivity extends BasicActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food);

        //네트워크 체크
        networkCheck();

        //배너 광고 출력
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(@NonNull InitializationStatus initializationStatus) {
            }
        });

        AdView adView = new AdView(this);
        adView = findViewById(R.id.adViewFood);
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);


        //'남은 음식' 카드뷰
        CardView cv_foodleftover = findViewById(R.id.cv_foodleftover);

        cv_foodleftover.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                Intent intent = new Intent(FoodActivity.this, FoodLeftoverActivity.class);
                startActivity(intent);
            }
        });

        //'오늘의 추천' 카드뷰
        CardView cv_foodtoday = findViewById(R.id.cv_foodtoday);

        cv_foodtoday.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                Intent intent = new Intent(FoodActivity.this, FoodTodayActivity.class);
                startActivity(intent);
            }
        });

        //'ASK' 카드뷰
        CardView cv_foodask = findViewById(R.id.cv_foodask);

        cv_foodask.setOnClickListener(new View.OnClickListener() {
            @Override
            
            public void onClick(View view) {
                Intent intent = new Intent(FoodActivity.this, CommunityActivity.class);
                startActivity(intent);
            }
        });

        //메인 화면으로 돌아가는 홈 버튼
        ImageButton btn_FoodToMain = findViewById(R.id.btn_FoodToMain);

        btn_FoodToMain.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                Intent intent = new Intent(FoodActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    // 현재 네트워크 체크
    private boolean networkCheck() {
        ConnectivityManager cm = (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

        if (activeNetwork != null) {
            if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI
                    && activeNetwork.isConnectedOrConnecting()) {
                //네트워크 연결됨
                Log.e("네트워크", "네트워크 연결됨1");
                return true;
            }
            else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE
                    && activeNetwork.isConnectedOrConnecting()) {
                //네트워크 연결됨
                Log.e("네트워크", "네트워크 연결됨2");
                return true;
            }
            else {
                Toast.makeText(this, "네트워크가 원활하지 않습니다.", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        else {
            Toast.makeText(this, "네트워크가 원활하지 않습니다.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}