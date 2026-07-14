# Voice (Emotion Voice Assistant)

這是一款專注於語音互動與身份識別的 Android 應用程式，具備使用者註冊、語音互動以及歡迎導覽等完整的使用者流程。

---

## 程式功能分析 (Program Feature Analysis)

1. **語音互動介面**
   * 透過 `SpeakerActivity` 處理講者（Speaker）的聲音收集、語音推論或是指令互動。
   * 搭配 `MainActivity` 作為語音應用的主要面板。
2. **使用者註冊系統**
   * 提供 `RegisterActivity` 讓使用者建立設定檔（Profile）或是進行聲紋/人臉等特徵註冊。
3. **歡迎與導覽畫面**
   * `WellcomeActivity` 作為 App 的 Launcher，處理初始化工作並引導使用者進入主流程。

---

## 檔案與目錄結構 (Directory Structure)

```text
voice/
├── app/src/main/
│   ├── AndroidManifest.xml          # 宣告網路與電話狀態等核心權限
│   └── java/com/emotionbot/voice/
│       ├── MyApplication.java       # 全域應用程式類別，負責全域套件的初始化
│       └── activity/                # 畫面層
│           ├── MainActivity.java
│           ├── SpeakerActivity.java
│           ├── RegisterActivity.java
│           └── WellcomeActivity.java
└── build.gradle                     # 建置設定
```

---

## 使用到的 Design Pattern

1. **Singleton Pattern (單例模式)**
   * 透過自定義的 `MyApplication` 管理全域變數與第三方語音 SDK 的單一實例。
2. **MVC 架構 (Model-View-Controller)**
   * 依賴 Activity 來負責各個頁面的生命週期管理與業務邏輯流轉。

---

## 專案亮點介紹 (Highlights)

* 🎤 **針對語音場景的客製化流程**：將「註冊」、「講者互動」與「主介面」清晰地拆分為不同的 Activity，使得語音指令或聲紋錄製的流程邏輯獨立且好維護。
* 🌐 **自定義網路安全配置**：在 Manifest 中引入了 `network_security_config`，允許更靈活的 HTTP/HTTPS 流量控制，增強語音傳輸時的安全性與相容性。
