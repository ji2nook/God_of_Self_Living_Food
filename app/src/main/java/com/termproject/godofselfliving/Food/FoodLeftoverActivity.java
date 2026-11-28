package com.termproject.godofselfliving.Food;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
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

//API에서 파싱한 '요리명', '재료', '요리 이미지'가 들어가는 클래스 'foodData' 구현
class foodData {
    private String foodName;
    private String ingredients;
    private String imageURL;

    public foodData(String foodName, String ingredients, String imageURL) {
        this.foodName = foodName;
        this.ingredients = ingredients;
        this.imageURL = imageURL;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }
}

public class FoodLeftoverActivity extends BasicActivity {

    private FoodLeftoverAdapter adapter;
    TextAsyncTask textAsyncTask;

    EditText et_searchfoodleft;
    ImageButton btn_searchfoodleft;
    ImageButton btn_FoodleftoverToMain;
    public String searchWord = "";

    public static Context context;

    private SwipeRefreshLayout srl_foodleftoverList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_leftover);

        //네트워크 체크
        networkCheck();

        context = this;

        //리스트 출력
        textAsyncTask = new TextAsyncTask();
        textAsyncTask.execute("Fighting!");


        et_searchfoodleft = findViewById(R.id.et_searchfoodleft);
        btn_searchfoodleft = findViewById(R.id.btn_searchfoodleft);

        //'검색' 버튼 누르면 검색어를 저장하여 API 주소 새로 지정하고 리스트 출력
        btn_searchfoodleft.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                networkCheck(); //네트워크 체크
                searchWord = et_searchfoodleft.getText().toString();
                TextAsyncTask textAsyncTask2 = new TextAsyncTask();
                textAsyncTask2.execute("Searching!");
            }
        });

        //메인 화면으로 돌아가는 홈 버튼
        btn_FoodleftoverToMain = findViewById(R.id.btn_FoodleftoverToMain);

        btn_FoodleftoverToMain.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                Intent intent = new Intent(FoodLeftoverActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        //검색어가 없을 때 아래로 당기면 리스트 새로고침
        srl_foodleftoverList = (SwipeRefreshLayout)findViewById(R.id.srl_foodleftoverList);

        if (searchWord.equals("")) {
            srl_foodleftoverList.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
                @Override
                public void onRefresh() {
                    networkCheck(); //네트워크 체크
                    TextAsyncTask textAsyncTast3 = new TextAsyncTask();
                    textAsyncTast3.execute("Refreshing!");

                    srl_foodleftoverList.setRefreshing(false);
                }
            });
        }
    }

    //검색창(EditText) 바깥 부분을 누르면 가상 키보드 내림
    @Override
    public boolean dispatchTouchEvent(MotionEvent moev) {
        View view = getCurrentFocus();

        if (view != null && (moev.getAction() == MotionEvent.ACTION_UP || moev.getAction() == MotionEvent.ACTION_MOVE) && view instanceof EditText && !view.getClass().getName().startsWith("android.webkit.")) {
            int[] scroords = new int[2];
            view.getLocationOnScreen(scroords);

            float x = moev.getRawX() + view.getLeft() - scroords[0];
            float y = moev.getRawY() + view.getTop() - scroords[1];

            if (x < view.getLeft() || x > view.getRight() || y < view.getTop() || y > view.getBottom())
                ((InputMethodManager)this.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow((this.getWindow().getDecorView().getApplicationWindowToken()),0);
        }
        return super.dispatchTouchEvent(moev);
    }

    //데이터 파싱해서 가져오는 메소드 addFoodList()
    private List addFoodList() {
        //foodData Class를 하나의 요소로 하는 foodList 결과값 변수
        List result = new ArrayList();
        HttpURLConnection conn = null;

        //API url 기본 정보
        String startIdx = "";
        String endIdx = "";
        String urlPart1 = "https://openapi.foodsafetykorea.go.kr/api/";
        String urlPart2 = "/COOKRCP01/json/";
        String urlPart3 = "/RCP_PARTS_DTLS=";
        String keyId = "YOUR_API_KEY";        //발급받은 API 인증키 입력
        String urlText = "";                            //전체 url이 들어갈 문자열

        //검색어가 없을 경우 랜덤한 레시피 15개를 샘플로 출력
        if (searchWord.length() == 0) {
            int ran_num = (int) (Math.random() * 986) + 1;
            startIdx = String.valueOf(ran_num);
            endIdx = String.valueOf(ran_num + 14);
            urlText = urlPart1 + keyId + urlPart2 + startIdx + "/" + endIdx;
        }
        //검색어가 있을 경우 '재료'에서 검색어를 포함한 레시피 모두 출력
        else {
            startIdx = "1";
            endIdx = "1000";
            urlText = urlPart1 + keyId + urlPart2 + startIdx + "/" + endIdx + urlPart3 + searchWord;
        }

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

            //검색 결과가 없는 경우 Toast Message 출력
            int code = allObject.getJSONObject("COOKRCP01").getInt("total_count");
            if (code == 0) {
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run()
                    {
                        Toast.makeText(FoodLeftoverActivity.this, "일치하는 검색 결과가 없습니다", Toast.LENGTH_SHORT).show();
                    }
                }, 0);
            }

            //row 파싱
            JSONArray row = allObject.getJSONObject("COOKRCP01").getJSONArray("row");
            for (int i = 0; i < row.length(); i++) {
                JSONObject obj = row.getJSONObject(i);
                String temp_name = obj.getString("RCP_NM");                     //이름
                String temp_ingredients = obj.getString("RCP_PARTS_DTLS");      //재료
                String temp_img = obj.getString("ATT_FILE_NO_MAIN");            //이미지
                foodData temp_foodData = new foodData(temp_name, temp_ingredients, temp_img);
                result.add(temp_foodData);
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

    //비동기식 처리를 위한 AsyncTask (API 활용을 위해 처리)
    class TextAsyncTask extends AsyncTask<String, Integer, List> {
        final ProgressDialog progressDialog = new ProgressDialog(context); //다이얼로그 선언
        @Override
        protected List doInBackground(String... strings) { //strings : 배열
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    myDialogStart(progressDialog); //로딩중 화면 시작
                }
            });
            List result = addFoodList();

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
                    myDialogEnd(progressDialog); //로딩중 화면 끝
                }
            });
            this.cancel(true);
        }
    }

    //RecyclerView rv_foodleftover와 FoodLeftoverAdapter.java 연결
    private void init() {
        RecyclerView rv_foodleftover = findViewById(R.id.rv_foodleftover);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        rv_foodleftover.setLayoutManager(linearLayoutManager);

        adapter = new FoodLeftoverAdapter();
        rv_foodleftover.setAdapter(adapter);
    }

    //API에서 가져온 데이터 가공
    private void getData(List list) {
        for (int i = 0; i < list.size(); i++) {

            FoodLeftoverData data = new FoodLeftoverData();

            foodData temp = (foodData)list.get(i);
            data.setIv_foodLeftover(temp.getImageURL());
            data.setTv_foodName(temp.getFoodName());

            String text_ingredients_original = temp.getIngredients();
            data.setText_ingredients_original(text_ingredients_original);

            //'재료' 데이터 가공 1 (불필요한 줄바꿈 제거)
            String text_ingredients = text_ingredients_original.replace("\n", " / ");

            //'재료' 데이터 가공 2 (길이가 너무 길 경우 Preview 처리)
            String ingredients_preview = "";
            if (text_ingredients.length() > 60)
                ingredients_preview = text_ingredients.substring(0, 60) + "...";
            else
                ingredients_preview = text_ingredients;
            data.setTv_ingredients(ingredients_preview);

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