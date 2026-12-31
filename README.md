# 食記營養師（NutriTrack）

專為 Android 手機設計的個人化飲食與營養追蹤 App（繁體中文介面），使用原生 **Kotlin + Jetpack Compose + Material 3 + Room + Firebase AI Logic** 建置，可直接編譯為 Android APK。

> 註：此環境為原生 Android Gradle 專案，因此所有功能均以原生 Kotlin / Jetpack Compose 實作（無需 Capacitor WebView 包裝），效能更流暢、拍照與系統相簿整合更完整，且可避免 WebView 白畫面問題。

## 核心功能與檔案結構

- `app/src/main/java/com/example/data/NutritionModels.kt`：完整資料模型（個人檔案、每日目標、餐點、模板、雙語菜名庫、菜單推薦）
- `app/src/main/java/com/example/data/NutritionCalculator.kt`：Mifflin-St Jeor 每日基準計算（熱量、巨量、維生素 A/B12/葉酸/C/D/E/K、礦物質鈣/鐵/鎂/鉀/鈉上限/鋅、Omega-3/6/9）、缺口排行與快捷修正
- `app/src/main/java/com/example/data/ImageUtils.kt`：EXIF 方向修正與分流壓縮（拍餐點約 `1024px`、拍菜單高解析約 `1800px`）及縮圖儲存
- `app/src/main/java/com/example/data/GeminiVisionService.kt`：透過 **Firebase AI Logic**（`gemini-4-hydrogen` + `gemini-3.5-flash-lite` 容錯備援）進行嚴格 JSON Schema 多模態辨識，支援拍餐點分析與自動偵測語言之菜單推薦
- `app/src/main/java/com/example/data/NutriDatabase.kt` / `NutritionDao.kt` / `NutritionRepository.kt`：Room 本機離線資料庫、`targetSnapshot` 歷史基準鎖定、複製昨日與 JSON 匯出／匯入備份
- `app/src/main/java/com/example/ui/screens/`：今日總覽、雙模式拍照辨識、月曆回溯、趨勢與常用模板／雙語庫、個人檔案與備份設定

## 在 AI Studio 或本機編譯 APK

1. 在 **AI Studio** 中，可直接透過右上角選單匯出 APK / AAB，或將專案推送至 GitHub / 下載 ZIP。
2. 若在本機使用 Android Studio 或指令列編譯 Debug APK：
   ```bash
   ./gradlew :app:assembleDebug
   ```
   輸出位置：`app/build/outputs/apk/debug/app-debug.apk`
3. 編譯 Release APK（請先設定簽章環境變數 `KEYSTORE_PATH`、`STORE_PASSWORD`、`KEY_PASSWORD`）：
   ```bash
   ./gradlew :app:assembleRelease
   ```

## 資料安全與免責聲明

- 所有餐點紀錄、縮圖、模板與個人目標快照皆儲存於手機本機 Room SQLite 資料庫，並支援透過 Android SAF 匯出／匯入 JSON 備份。
- 介面內所有營養素目標與 AI 辨識結果皆為「估算參考值」，**非醫療診斷建議**。
