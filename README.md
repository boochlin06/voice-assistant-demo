# Voice (Emotion Voice Assistant)

Voice 是一個專注於語音互動與說話者識別 (Speaker Identification) 的 Android 應用程式。專案具備完整的使用者註冊、錄音、即時語音辨識與聲紋分析的互動流程。

---

## 程式功能分析 (Program Feature Analysis)

1. **語音互動與聲紋識別**
   * **錄音與處理**：整合 `IdealRecorder` 提供高效率的 PCM/WAV 錄音功能，擷取使用者的語音特徵。
   * **即時通訊**：除了傳統 REST API 之外，採用 `Java-WebSocket` 進行雙向的語音資料流傳輸，達成低延遲的語音助理對話體驗。
2. **視覺化回饋**
   * 透過 `WaveLineView` 將即時輸入的音訊訊號轉化為平滑的動態波形 (Audio Visualization)，提升使用者體驗。
3. **使用者註冊與特徵綁定**
   * 提供 `RegisterActivity` 讓使用者建立設定檔 (Profile)，並可能上傳聲紋等特徵以建立說話者模型。
4. **歡迎與導覽畫面**
   * `WellcomeActivity` 作為 App 的 Launcher，負責非同步的初始化工作（包含權限請求與套件準備），並平滑過渡至主畫面。

---

## 檔案與目錄結構 (Directory Structure)

遵循典型的 Android MVP/MVC 分層架構，並以功能模組化區分 Package。

```text
voice/
├── app/src/main/
│   ├── AndroidManifest.xml          # 宣告網路、麥克風錄音、電話狀態等核心權限
│   ├── res/
│   │   ├── layout/                  # 包含各個 Activity 與 Widget 的 XML 佈局
│   │   └── xml/network_security_config.xml # 自定義網路安全配置，允許特定 HTTP 連線
│   └── java/com/emotionbot/voice/
│       ├── MyApplication.java       # 全域應用程式類別，負責 SDK、Log 與 WebSocket 的初始化
│       ├── Utility.java             # 通用的靜態工具類別
│       ├── activity/                # 畫面層 (MainActivity, SpeakerActivity, RegisterActivity...)
│       ├── adapter/                 # RecyclerView 的資料適配器
│       ├── constant/                # 統一管理 API URL、Intent Keys、常數設定
│       ├── fragment/                # 可重用的 UI 區塊
│       ├── model/                   # 網路 API 回傳的 GSON 資料模型 (POJO)
│       ├── network/                 # Retrofit 介面定義與網路請求封裝
│       └── widget/                  # 自定義的 UI 元件
└── build.gradle                     # 定義豐富的第三方依賴庫
```

---

## 使用到的 Design Pattern 與核心技術

1. **RESTful & WebSocket 雙軌網路通訊**
   * 採用 `Retrofit2` + `OkHttp3` + `Gson` 處理標準的 HTTP API 請求。
   * 採用 `Java-WebSocket` 處理長連線，適合語音流 (Audio Stream) 的即時發送與辨識結果回傳。
2. **Dependency Injection (View Layer)**
   * 全面採用 `ButterKnife` 進行視圖綁定 (View Injection)，簡化了大量 UI 尋找與事件綁定的樣板程式碼。
3. **Singleton Pattern (單例模式)**
   * `MyApplication` 與可能存在的網路管理類別 (NetworkManager) 使用單例模式，確保全域共用唯一的 WebSocket 連線與 Retrofit 實例。
4. **MVC / MVP 架構 (Model-View-Controller)**
   * 將資料模型 (`model` package) 與網路層 (`network` package) 獨立於 `activity` 之外，使業務邏輯更清晰。

---

## 專案亮點介紹 (Highlights)

* 🎙 **客製化語音介面與動態波形**
  * 使用者介面高度針對「語音助理」場景設計，結合 `IdealRecorder` 與 `WaveLineView`，讓無形的聲音擁有直覺的視覺回饋。
* 🌐 **彈性的網路安全配置 (Network Security Config)**
  * 在 Android 9.0 (API 28) 之後，系統預設禁止明文 HTTP 連線。專案透過自訂 `network_security_config.xml`，靈活處理了特定測試/內部開發伺服器的連線需求。
* 🚀 **自動化發佈配置 (Gradle Scripting)**
  * 在 `build.gradle` 中客製化了 APK 重新命名的腳本 (`renameReleaseAPK`, `renameDebugAPK`)，自動將輸出的 APK 檔名補上版本號 (`versionName`) 與時間戳記 (`yyyy_MM_dd_HH`)，大幅簡化了 CI/CD 與測試團隊的交付流程。
