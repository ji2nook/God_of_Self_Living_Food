# 자취의 신 (God of Self Living) — Food 모듈

1인 가구의 자취 생활에 도움을 주는 복합 Android 애플리케이션 '자취의 신'의 팀 프로젝트 발췌본 - 본인 담당 Food 모듈 재구성

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)

---


## 📋 목차

- [프로젝트 소개](#-프로젝트-소개)
- [주요 기능](#-주요-기능)
- [스크린샷](#-스크린샷)
- [시연 영상](#-시연-영상)
- [시스템 아키텍처](#️-시스템-아키텍처)
- [본인 담당 기능 상세](#️-본인-담당-기능-상세)
- [트러블슈팅](#-트러블슈팅)
- [알려진 이슈 및 회고](#-알려진-이슈-및-회고)
- [배포 이력](#-배포-이력)

---


## 🚀 프로젝트 소개

자취를 시작하는 사회 초년생이 겪는 어려움(요리, 청소, 생활 정보 부족 등)을 하나의 앱에서 다루는 것을 목표로 한 Android 애플리케이션입니다. 커뮤니티 기반으로 자취 팁을 공유하고, 음식·청소 등 카테고리별 생활 정보를 제공합니다.

원본 저장소는 팀 공동 소유의 Private 저장소입니다. 팀원의 공동 저작권과 개인정보 문제로, 이 저장소에는 **본인이 직접 설계하고 구현한 Food 모듈의 Java 코드와 레이아웃**만 포함했습니다. 로그인, 커뮤니티, 청소 등 다른 팀원이 담당한 기능은 포함하지 않았으며, 이 때문에 이 저장소는 단독으로 빌드되지 않습니다.

###  프로젝트 및 팀 정보

- **과목**: 오픈소스 SW 및 실습
- **기간**: 2022.05.05 ~ 2022.06.21
- **팀 인원**: 5인
- **담당**: Food 카테고리 전체 (화면 4개, 공공 API 연동), UI 구성

---


## ✨ 주요 기능

앱 전체 기준 기능이며, **굵게 표시한 항목이 본인 담당**입니다.

- **음식: 남은 재료를 활용한 레시피 검색 (식약처 공공 API 연동), 오늘의 메뉴 추천**
- 청소: 현관/주방/화장실 청소법 제공
- 우리 동네 이야기: GPS 기반 지역 인증 커뮤니티
- 커뮤니티: 자유게시판/정보게시판
- To-Do: 체크리스트 기반 To-Do List

---


## 📸 스크린샷

<table>
  <tr>
    <td><img src="screenshots/01_food_main.jpeg" width="200"/><br/>음식 카테고리 메인</td>
  </tr>
  <tr>
    <td><img src="screenshots/02_food_leftover_list.jpeg" width="200"/><br/>남은 재료 활용법 (API 연동)</td>
    <td><img src="screenshots/03_food_recipe_detail.jpeg" width="200"/><br/>레시피 상세</td>
    <td><img src="screenshots/04_food_recipe_steps.jpeg" width="200"/><br/>조리 단계</td>
  </tr>
  <tr>
    <td><img src="screenshots/05_food_today.jpeg" width="200"/><br/>오늘의 추천</td>
  </tr>
</table>

---


## 📹 시연 영상

팀 발표 영상 중 본인 담당 구간과 앱 시연 구간입니다.

▶ [Food 모듈 설명 (01:50 ~ 05:00)](https://www.youtube.com/watch?v=U0qoGpxHvT4&t=110s)

▶ [애플리케이션 시연 (16:14 ~)](https://www.youtube.com/watch?v=U0qoGpxHvT4&t=974s)

---


## 🏗️ 시스템 아키텍처

원본 앱의 패키지 구성입니다. 이 저장소에는 `Food/`만 포함되어 있습니다.

```
com.termproject.godofselfliving/
├── MainActivity                 # 앱 메인 진입점
├── CommunityAndMember/          # 로그인·회원가입·커뮤니티
├── Clean/                       # 청소 카테고리
├── RealEstate/                  # 우리 동네 이야기
├── ToDo/                        # To-Do 리스트
└── Food/                        # 음식 카테고리 (본인 담당) ★
    ├── FoodActivity                # 음식 카테고리 메인 화면
    ├── FoodLeftoverActivity        # 남은 재료 활용법 (공공 API 연동)
    ├── FoodLeftoverAdapter
    ├── FoodLeftoverData
    ├── FoodTodayActivity           # 오늘의 추천
    ├── FoodRecipeActivity          # 레시피 상세
    ├── FoodRecipeAdapter
    ├── FoodRecipeData
    ├── FragmentFoodRecipeMain
    └── FragmentFoodRecipeDetail
```

`MainActivity`에서 각 카테고리 액티비티로 진입하며, Food 모듈 내부는
`FoodActivity`를 진입점으로 남은 재료 검색과 오늘의 추천 두 흐름으로 나뉩니다.

---


## 🛠️ 본인 담당 기능 상세

### 남은 재료 활용법 (FoodLeftover)

식품의약품안전처 공공 API('조리식품의 레시피 DB')를 연동하여, 사용자가 입력한
재료를 기준으로 레시피 리스트를 검색·표시합니다.

- `FoodLeftoverActivity`: API 비동기 호출(AsyncTask), 검색·새로고침(SwipeRefreshLayout) 처리
- `FoodLeftoverAdapter` / `FoodLeftoverData`: RecyclerView 리스트 및 데이터 모델

```java
// API 응답을 파싱해 RecyclerView에 표시하는 흐름
class TextAsyncTask extends AsyncTask<String, Integer, List> {
    protected List doInBackground(String... strings) {
        return addFoodList(); // 공공 API 호출 + JSON 파싱
    }
    protected void onPostExecute(List result) {
        init();
        getData(result); // 어댑터에 데이터 반영
    }
}
```

### 레시피 상세보기

선택한 레시피의 재료와 조리 단계를 보여주는 화면입니다.

- `FoodRecipeActivity` / `FoodRecipeAdapter` / `FoodRecipeData`
- `FragmentFoodRecipeMain` / `FragmentFoodRecipeDetail`


### 오늘의 추천 (FoodToday)

선택한 옵션에 맞춰 무작위로 메뉴를 추천하는 기능입니다.

- `FoodTodayActivity`


### 사용 기술

- Java, Android SDK
- 공공 데이터 API 연동 및 JSON 파싱
- RecyclerView, Adapter 패턴, Fragment
- AsyncTask 기반 비동기 네트워크 처리
- Glide (이미지 로딩)

---

## 🔧 트러블슈팅

<details>
<summary><b>API로 받아온 레시피가 RecyclerView에 표시되지 않던 문제</b></summary><br>

**문제**
'남은 재료 활용법' 화면에서 공공 API를 호출해도 레시피 리스트에 아무것도 표시되지 않았습니다. 디버깅 중에는 RecyclerView에 Adapter가 연결되지 않았다는 메시지가 계속 출력되었습니다.

**원인**
- Adapter 메시지는 API 응답을 파싱하기 전에 RecyclerView가 먼저 화면을 생성하면서 나오는 것으로, 그 자체는 문제가 되지 않았습니다.
- 실제 원인은 `AsyncccTask` 사용 방식이었습니다. 처음에는 API 호출/파싱과 결과를 리스트에 반영하는 코드를 `AsyncTask` 안에 넣자 파싱이 끝나기 전에 리스트 반영 코드가 실행되며 오류가 발생했습니다.

**해결**
시간이 걸리는 API 호출/파싱은 `doInBackground()`에서, 그 결과를 받아 RecyclerView에 반영하는 작업은 `onPostExecute()`에서 실행하도록 나누어, 데이터가 준비된 뒤에만 화면이 갱신되도록 했습니다.

**결과**
레시피 리스트가 정상적으로 표시되었습니다. API로 조리 단계를 불러오는 레시피 상세 화면(`FoodRecipeActivity`)도 같은 구조로 구현했습니다.
</details>


## ⚠️ 알려진 이슈 및 회고

- **API 키 만료**: 프로젝트 당시 발급받은 식약처 API 키가 만료되었고 만료 기한 연장이나 신규 이용신청 절차가 막혀 있어, '남은 재료 활용법'은 현재 동작하지 않습니다. 실제 동작은 [시연 영상](#-시연-영상)에서 확인할 수 있습니다. API 키는 현재 `YOUR_API_KEY`로 치환한 상태입니다.
- 추후 개선하고자 하는 방향
  - API 키를 소스 코드에서 분리하여 작성
  - Android 11(API 30)부터 deprecated된 `AsyncTask` 대신 `ExecutorService` 또는 Kotlin Coroutine 사용

---

## 📱 배포 이력

- 2022년 Google Play Store에 정식 출시했습니다. 개발자 계정 등록과 스토어 출시 단계를 직접 진행했습니다.
- 이후 운영을 중단하면서 개발자 계정이 장기간 미사용으로 해지되어(2024.03), 현재는 스토어에서 내려간 상태입니다.