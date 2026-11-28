package com.termproject.godofselfliving.Food;

import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.termproject.godofselfliving.BasicActivity;
import com.termproject.godofselfliving.CommunityAndMember.ProgressDialog;
import com.termproject.godofselfliving.MainActivity;
import com.termproject.godofselfliving.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

//API에서 파싱한 '단계별 레시피', '레시피 이미지'가 들어가는 클래스 'recipeData' 구현
class recipeData {
    private String recipeManual;
    private String recipeManualImage;

    public recipeData(String recipeManual, String recipeManualImage) {
        this.recipeManual = recipeManual;
        this.recipeManualImage = recipeManualImage;
    }

    public String getRecipeManual() { return recipeManual; }

    public void setRecipeManual(String recipeManual) { this.recipeManual = recipeManual; }

    public String getRecipeManualImage() { return recipeManualImage; }

    public void setRecipeManualImage(String recipeManualImage) { this.recipeManualImage = recipeManualImage; }
}

public class FoodRecipeActivity extends BasicActivity {

    Button btn_foodrecipemain;
    Button btn_foodrecipedetail;

    private String getName, getIngr, getImage;

    private FoodRecipeAdapter adapter;
    TextAsyncTask textAsyncTask;

    public static Context context;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_recipe);

        //네트워크 체크
        networkCheck();

        context = this;

        //액티비티 실행 시 자동으로 FragmentFoodRecipeMain(요리 정보) 출력
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        FragmentFoodRecipeMain fragment1 = new FragmentFoodRecipeMain();

        //이전 인텐트에서 요리 정보 데이터 수집
        Intent intent = getIntent();

        getName = intent.getExtras().getString("name");
        getIngr = intent.getExtras().getString("ingr");
        getImage = intent.getExtras().getString("image");

        //수집한 데이터를 프래그먼트에 추가
        Bundle bundle = new Bundle();
        bundle.putString("sendName", getName);
        bundle.putString("sendIngr", getIngr);
        bundle.putString("sendImage", getImage);
        fragment1.setArguments(bundle);

        transaction.add(R.id.frame, fragment1);
        transaction.commit();

        btn_foodrecipemain = (Button) findViewById(R.id.btn_foodrecipemain);
        btn_foodrecipedetail = (Button) findViewById(R.id.btn_foodrecipedetail);

        btn_foodrecipemain.setSelected(true);
        btn_foodrecipedetail.setSelected(false);

        //foodrecipemain 버튼을 누르면 FragmentFoodRecipeMain 프래그먼트 출력
        btn_foodrecipemain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                networkCheck(); //네트워크 체크
                btn_foodrecipemain.setSelected(true);
                btn_foodrecipedetail.setSelected(false);

                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                FragmentFoodRecipeMain fragment1 = new FragmentFoodRecipeMain();

                Bundle bundle = new Bundle();
                bundle.putString("sendName", getName);
                bundle.putString("sendIngr", getIngr);
                bundle.putString("sendImage", getImage);
                fragment1.setArguments(bundle);

                transaction.replace(R.id.frame, fragment1);
                transaction.commit();
            }
        });

        //foodrecipedetail 버튼을 누르면 FragmentFoodRecipeDetail(상세 레시피) 프래그먼트 출력
        btn_foodrecipedetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                networkCheck(); //네트워크 체크
                btn_foodrecipemain.setSelected(false);
                btn_foodrecipedetail.setSelected(true);

                //비동기식 처리(API 작업)
                textAsyncTask = new TextAsyncTask();
                textAsyncTask.execute("Fighting!");

                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                FragmentFoodRecipeDetail fragment2 = new FragmentFoodRecipeDetail();
                transaction.replace(R.id.frame, fragment2);
                transaction.commit();
            }
        });

        //메인 화면으로 돌아가는 홈 버튼
        ImageButton btn_FoodrecipeToMain = findViewById(R.id.btn_FoodrecipeToMain);

        btn_FoodrecipeToMain.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                Intent intent = new Intent(FoodRecipeActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    //데이터 파싱해서 가져오는 메소드 addRecipeList()
    private List addRecipeList() {
        List result = new ArrayList();
        HttpURLConnection conn = null;

        //API url 기본 정보
        String startIdx = "1";
        String endIdx = "999";
        String urlPart1 = "https://openapi.foodsafetykorea.go.kr/api/";
        String urlPart2 = "/COOKRCP01/json/";
        String urlPart3 = "/RCP_NM=";
        String keyId = "YOUR_API_KEY";        //발급받은 API 인증키 입력
        String foodname = getName.replace(" ", "_");    //검색어 공백을 "_"로 변경
        String urlText = urlPart1 + keyId + urlPart2 + startIdx + "/" + endIdx + urlPart3 + foodname;

        try {
            URL url = new URL(urlText);
            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("GET");
            conn.setDoOutput(true);

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line = null;

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            //데이터 파싱
            JSONObject allObject = new JSONObject(sb.toString());
            JSONArray row = allObject.getJSONObject("COOKRCP01").getJSONArray("row");
            for (int i = 1; i <= 20; i++) {
                String dataNum = (i < 10) ? "0" + i : String.valueOf(i);

                JSONObject obj = row.getJSONObject(0);

                if (obj.getString("MANUAL" + dataNum).equals(""))
                    break;

                String temp_recipeManual = obj.getString("MANUAL" + dataNum);
                String temp_recipeManualImage = obj.getString("MANUAL_IMG" + dataNum);

                recipeData temp_recipeData = new recipeData(temp_recipeManual, temp_recipeManualImage);
                result.add(temp_recipeData);
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return result;
    }

    //비동기식 처리
    class TextAsyncTask extends AsyncTask<String, Integer, List> {
        final ProgressDialog progressDialog = new ProgressDialog(context); //다이얼로그 선언
        @Override
        protected List doInBackground(String... strings) {
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    myDialogStart(progressDialog); //로딩중 화면 시작
                }
            });
            List result = addRecipeList();

            return result;
        }

        @Override
        protected void onPostExecute(List result) {
            init();
            getData(result);
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    myDialogEnd(progressDialog); //로딩중 화면 시작
                }
            });
            this.cancel(true);
        }
    }

    //RecyclerView rv_foodrecipe와 FoodRecipeAdapter.java 연결
    private void init() {
        RecyclerView rv_foodrecipe = findViewById(R.id.rv_foodrecipe);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        rv_foodrecipe.setLayoutManager(linearLayoutManager);

        adapter = new FoodRecipeAdapter();
        rv_foodrecipe.setAdapter(adapter);
    }

    //API에서 가져온 데이터 가공
    private void getData(List list) {
        for (int i = 0; i < list.size(); i++) {

            FoodRecipeData data = new FoodRecipeData();

            recipeData temp = (recipeData)list.get(i);
            data.setIv_recipemanualimage(temp.getRecipeManualImage());
            data.setTv_recipemanual(temp.getRecipeManual());

            //RecyclerView에 데이터 추가
            adapter.addItem(data);
        }
        //데이터 추가 완료됨을 알림
        adapter.notifyDataSetChanged();
    }

    // 로딩중 화면 시작 메소드
    private void myDialogStart(ProgressDialog progressDialog) {
        //로딩중 화면
        progressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));    //백그라운드 투명하게
        progressDialog.setCancelable(false);                                                       //다이얼로그 외부 클릭으로 종료되지 않게
        progressDialog.show();  //로딩화면 보여주기
    }

    // 로딩중 화면 종료 메소드
    private void myDialogEnd(ProgressDialog progressDialog) {
        progressDialog.dismiss();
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