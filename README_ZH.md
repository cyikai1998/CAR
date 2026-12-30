# IVI 智行桌面 — IVI-SYSTEM (Android 14 (API 34))

此專案是由互動預覽端匯出的完整 **Android 14 Kotlin / Jetpack Compose 車機桌面 Launcher** 專案。

## 取得可安裝 `.apk` 的兩種方式

### 方式一：免裝 Android Studio（GitHub Actions 雲端打包）
1. 在 GitHub 建立一個新的 Repository（可設為 Private）。
2. 將此 ZIP 解壓縮後的所有檔案上傳到 Repository 根目錄（包含 `.github/workflows/build-apk.yml`）。
3. 切換到 **Actions** 分頁，等待約 2–3 分鐘編譯完成。
4. 點進該次執行結果，在 **Artifacts** 區塊即可直接下載可安裝的 `.apk`！

### 方式二：使用 Android Studio 本機編譯
1. 以 Android Studio 開啟解壓縮後的資料夾。
2. 等待 Gradle 同步完成（JDK 17 / Android SDK 34）。
3. 點選 **Build > Build Bundle(s) / APK(s) > Build APK(s)**。
4. 產出位置：`app/build/outputs/apk/debug/app-debug.apk`

## 安裝至 IVI-SYSTEM 車機（ADB 指令）

```bash
# 透過 USB 或 Wi-Fi ADB 安裝
adb install -r app-debug.apk

# 授權通知讀取（供同步手機 Spotify / Google Maps / 神盾資訊）
adb shell cmd notification allow_listener com.ivisystem.launcher/com.ivisystem.launcher.MediaSyncService

# 允許懸浮視窗權限
adb shell appops set com.ivisystem.launcher SYSTEM_ALERT_WINDOW allow

# 開啟系統預設桌面選擇（選擇「IVI 智行桌面」）
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

## 倒車影像與行車紀錄器安全保證
- **不申請 `CAMERA` 權限**：絕對不會與行車紀錄器（DVR）搶奪前/後鏡頭資源。
- **不使用螢幕鎖定模式（`lockTaskMode`）**：切入 R 檔時原車 MCU 倒車影像可立即無延遲覆蓋畫面。
- **生命週期自動禮讓**：`onPause()` 時自動暫停 UI 動畫並禮讓系統焦點，切回 D 檔後自動恢復。
- **即時 WebSocket 雙向同步**：支援與手機配對頁面 (`/?role=phone&room=...`) 即時雙向同步神盾車速/測速警示、音樂播放/暫停/音量控制與遠端畫面切換。

## 注意事項
- **神盾測速照相套件名稱**：目前設定為 `com.aegislab.speedcam`。若你車機安裝版本不同，可執行 `adb shell pm list packages | grep -i speed` 查詢後修改 `app/build.gradle.kts`。
- **Android 14 車機相容性**：已配置 `QUERY_ALL_PACKAGES` 與 `CATEGORY_HOME`，安裝後按下方向盤或螢幕 Home 鍵即可選為預設桌面。
