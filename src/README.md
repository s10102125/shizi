# 拾字 1.0.0-rc.3｜Android 實體鍵盤版

在三星平板等 Android 9 以上裝置搭配實體鍵盤使用。這是獨立開發的繁體中文輸入法，並非華碩官方產品。不要求網路權限，詞庫與快捷文字留在本機。

## 立即試用

1. 安裝「拾字 1.0.0-rc.3」，打開後點「啟用拾字」。在系統輸入法列表啟用「拾字 1.0.0-rc.3」。
2. 回到設定頁點「切換輸入法」，選「拾字 1.0.0-rc.3」，接上實體鍵盤，在試打區打 `su3cl3`。
3. 按 ↓ 可開直式選字浮窗，每頁最多 9 字，↑↓ 逐項移動，PgUp 或 PgDn 翻頁，按數字或 Enter 選擇；按 ↑ 可切換候選字、原始按鍵或注音；游標在尾端而且有建議時，→ 或 Tab 接受補全。
4. 按 Esc 下方的重音鍵開啟符號選單，Tab 或 Page Up／Page Down 換分類。符號選單裡按空白鍵，會開啟快捷文字本；原本的 `//代碼`＋Tab 仍可用。中英混合模式可用 Ctrl＋逗號／句點等輸入全形標點。

可直接更新同簽章的 0.9.3 至 0.9.14，與 0.9.2 並存。選字浮窗預設最小寬度為 100dp，依當頁最長詞自動延伸。深淺色採半透明漸層與高光邊框，Android 12 以上且開啟跨視窗模糊時，直式選字浮窗會嘗試使用系統背景模糊。玻璃折射由邊緣漸層模擬。

## 直式選字

輸入 g4 後按 ↓，再按 2 選「事」。也能用 ↑↓ 逐列移動後按 Enter，Esc 保留組字並收起選單。符號選單維持三欄。編輯器沒有回傳游標位置時，選單會靠近視窗底部。

## 測試
在 src 上層執行：
```sh
python3 src/probe.py
javac -encoding UTF-8 -d classes src/tw/keys/DeskMenu.java src/tw/keys/Engine.java src/tw/keys/Lexicon.java src/DeskTest.java src/Chaos.java Probe.java
java -cp classes tw.keys.DeskTest
java -cp classes tw.keys.Probe
java -cp classes tw.keys.Chaos
```
核心選單與模擬鍵序驗證不等同 Samsung One UI、DeX 或每個第三方編輯器的實機相容驗證。

## 0.9.1 歷史說明
實體鍵盤專用，無網路權限，與華碩無關。選字偏好和自訂英文詞存於本機。首次啟用後請先在空白筆記測試。避免敏感資料。
- 標準注音一聲空白，其餘 6、3、4、7。su3cl3 → 你好。單按 Shift 切換英文直通。混合模式 aul 空白為喵。
- 左右鍵在組字內移動，候選區的 │ 標示位置。↓ 進入選字，再用左右鍵和 Enter 或數字確認整段。Esc 退出選字，再按取消組字。
- Tab 接受候選區建議並確認整段，Enter 保留目前顯示。Pythno 按 Tab 改成 Python。銘傳按 Tab 補大學。英文糾錯針對內建常用詞和自訂詞，中文糾錯僅建議部分兩字詞的聲調修正。
- 可儲存 200 個自訂英文詞，空格分隔，重進輸入框生效。清空詞欄並儲存即可刪除。
- 詞頻動態規劃、相鄰字統計與有限代名詞規則。預測顯示在候選區。未實測三星平板、DeX、多視窗。游標位置由編輯器提供，浮窗異常可關閉並重進輸入框使用底部候選列。
- 簽署金鑰不隨附，自行重簽無法直接覆蓋。掃描測量解析完整性和空格歧義，無法推論自然語句準確率。於 src 上層執行 javac -encoding UTF-8 -cp classes -d classes src/Sweep.java && java -cp classes tw.keys.Sweep，先完成下方引擎編譯。
## 建置
Linux JDK 17+ 與 Android SDK Build Tools 35。設定絕對路徑環境變數 BT (build-tools/35.0.0)、ANDROID_JAR (platforms/android-35/android.jar)、KS (自行建立的單一金鑰 keystore)、KSPASS (密碼)，執行 bash build.sh。可選設 ECJ 指向 ecj-3.38.0.jar。從本資料夾上層執行 javac -encoding UTF-8 -d classes src/tw/keys/Engine.java src/tw/keys/Lexicon.java src/Test.java && java -cp classes tw.keys.Test。
詞庫已附。來源 https://github.com/openvanilla/McBopomofo/tree/master/Source/Data 的 BPMFBase.txt、BPMFMappings.txt、phrase.occ，授權見 assets/LICENSE.txt。從上層以 python3 src/builddict.py 讀取同目錄三個原始文字檔重建。
模擬按鍵測試（不含 Android 框架）在 src 上層執行 python3 src/probe.py，再執行 javac -encoding UTF-8 -d classes src/tw/keys/Engine.java src/tw/keys/Lexicon.java Probe.java 與 java -cp classes tw.keys.Probe。
重建中文詞庫後，還須取得 https://github.com/cmusphinx/cmudict 的 cmudict.dict 放在 src 上層並從該處執行 python3 src/enrich.py 一次。授權見 assets/CMU-LICENSE.txt。

## 0.7.2 候選框定位
- 以編輯器回報的插入點與矩陣計算螢幕座標。預設放在文字下方，底部不足時移到上方。
- 只有組字期間請求游標更新，結束時取消。不需額外懸浮視窗權限。浮窗為非觸控，使用方向鍵和數字選字。
- 三星 DeX、多視窗、旋轉與第三方 App 的游標支援仍需實機驗證。若位置異常，可在拾字在輸入設定取消「游標旁顯示候選詞」後重新進入輸入欄。
- 在輸入法自己的透明圖層內顯示候選框，使用螢幕座標減去圖層起點。不要求觸控區域。
舊版 0.7.2 測試紀錄。Android 9 模擬器，960×600。qa/top2.png 與 down2.png 為兩次組字，pick2.png 為按下方向鍵下和數字 2 後，touch.png 為組字途中點選另一個欄位並繼續輸入。

## 0.8.0 介面更新
設定頁寬度達 740 dp 時使用左側導覽，較窄視窗使用頂部分頁。輸入設定可啟用或切換輸入法、試打與設定候選框位置。常用詞頁可管理英文詞與清除選字偏好。快捷鍵頁提供操作對照表。候選框的高亮區為目前選取的詞，使用實體鍵盤操作。設定頁和候選區配色跟隨系統明暗模式。

## 0.9.0 個人詞庫、快捷文字本與英漢查詢
- 個人詞庫 → 新增詞彙。短碼 mcu 對應「銘傳大學」。中英混合模式從空白組字狀態輸入 mcu 按 Tab。可直接輸入注音對應的實體按鍵碼，第一聲以 _ 儲存（輸入時按空白）。每個詞最多 80 字。個人詞庫頁面下方保留原有的英文補全清單與選字偏好。
- 快捷文字本 → 新增文字。輸入代碼 mail，文字可換行，最多 4000 字。中英混合模式輸入 //mail 按 Tab，Esc 取消。代碼以英文字母開頭，可含數字與連字號。兩個頁面都能搜尋、修改及刪除。切換回原本的編輯器後重新進入輸入欄載入變更。
- 先選取單一英文單字，再連按兩下 Ctrl（兩次放開相隔不超過 550 毫秒）。支援傳回選取文字的標準 Android 文字編輯欄。沒有選取時會嘗試用正在組字的英文查找。按 Esc 關閉、F2 聽發音、F3 加入快捷文字本，也可點選面板上的按鈕。使用 Android 的本機英文語音，無可用語音時請先下載英文語音包。拾字不要求網路權限。查詢不自動儲存，選擇收藏才寫入裝置。
- 收藏以單字為代碼，插入時包含英文和中文解釋；可到快捷文字本編輯。遇到同名但內容不同會附加數字。所有功能不在密碼欄、數字欄等原本略過的欄位內執行。App 攔截 Ctrl 或不提供選取文字時可能無法跨 App 查字。
- 英漢資料使用 https://github.com/skywind3000/ECDICT 的 ecdict.csv（MIT，見 assets/ECDICT-LICENSE.txt），以 OpenCC 轉為繁體，專業術語、異體字和音標可能不完整。重建時將檔案另存為 dict.csv，在 src 上層安裝 opencc-python-reimplemented 並執行 python3 src/dictionary.py。與輸入用拼字詞庫獨立。

## 0.9.1 拾字
- 沿用 tw.keys 套件與簽章，直接更新可保留現有詞庫、快捷文字和選字偏好。預設跟隨系統，選擇「淺色」或「深色」會記住偏好；在窄視窗下切換鈕移到頁首。
- 原生 Canvas 繪製柔和漸層、弧線及玻璃邊緣高光。輸入設定、個人詞庫、快捷文字本、快捷鍵及彈窗共用深淺色樣式，不讀取背後畫面。
- 簽署金鑰不含於原始碼。自行建置請執行 bash build.sh，並以自己的憑證簽署。舊版畫面僅作歷史測試參考。

## 0.9.7 鍵盤切換

先在系統啟用三星鍵盤和拾字，接上實體鍵盤後選擇拾字。拾字服務運行時，最後一把英文字母實體鍵盤斷線 1.2 秒後會嘗試切回三星鍵盤。若鍵盤保護套折起仍被系統視為連線，可能不會觸發。可從輸入設定關閉。重新連接需從快速設定的「切換鍵盤」選擇拾字。若無法從 App 加入按鈕，請編輯快速設定面板手動加入。尚未在 One UI 和 DeX 驗證。

## 0.9.9 選字外觀

在輸入設定下方選「跟隨、曜黑、霧白、暖灰」。跟隨模式依照拾字主題自動選擇曜黑或霧白。游標旁組字列與直式選字窗同步換色，直式清單保留 100dp 最小寬度與 17dp 圓角。

## 0.9.10 玻璃選字
選字窗及游標旁組字列使用半透明漸層反白與雙層邊緣光。系統支援跨視窗模糊時，直式選字窗使用更透明的底色及 26dp 模糊半徑。其他情況使用較厚的底色。折射以漸層模擬。

## 0.9.11 注音修正與選字

- 雙音節詞有一個無法解析的音節時，嘗試相鄰鍵位、連按及相鄰字母順序的修正。只在有詞庫依據時給建議，按 Tab 或 → 接受，Enter 保留原組字。
- 「程式開發」「程式測試」「程式介面」「程式工程師」加入上下文判斷，保留手動選字優先順序。提供深度學習、資料探勘、期末報告、校園大使等補全。
- 限制英文拼字修正，避免 Python3 等版本號被當作拼錯的英文。
- 96 組按鍵、24 組選單與引擎、11 組切換規則測試。掃描仍有 aul 與「喵」一聲的空格歧義。測試不涵蓋實機視窗與 DeX。

## 0.9.12 選字框個人化

在「輸入設定」往下滑到「選字框外觀」。透明度 0–50%、背景模糊 0–40 dp、候選字 14–22 sp、最小寬度 84–160 dp、圓角 4–24 dp。反白可選原色、杏仁、紫藤或櫻花。點預覽可移動反白，修改自動儲存。還原只影響外觀，不清除詞庫。預覽使用範例文字，實際模糊由系統決定，模糊關閉時會降低透明度。
參數測試可在 src 上層執行 javac -encoding UTF-8 -d classes src/tw/keys/Appearance.java src/AppearanceTest.java && java -cp classes tw.keys.AppearanceTest。

## 0.9.13 備份與自訂快捷鍵

個人詞庫 → 備份與還原。匯出包含已儲存的個人詞彙、英文常用詞與快捷文字，不包含選字偏好、外觀或按鍵設定。備份使用 SHIZI-1 格式，SHA-256 檢查檔案完整性，沒有加密。每檔上限 4 MiB，個人詞彙及快捷文字各最多 10,000 筆，英文常用詞最多 200 個。匯入先驗證，再顯示合併摘要，同名代碼保留本機內容。

快捷鍵 → 自訂功能鍵。F4–F12 可分別綁定查單字、符號選單及快捷文字本，預設全部未指定。外接鍵盤可能需配合 Fn。輸入設定下方的「檢查更新」會開啟對應版本的 GitHub 說明頁，未新增網路權限。發行新版時需同步維護 updates/ 下舊版的更新提示。

## 0.9.14 視窗與鍵盤切換

選字與快捷文字本按輸入法視窗和游標上下空間調整每頁筆數，最多九筆。調整時保留目前選取的候選項，數字依當頁重新編號。第三方程式未提供游標座標時，浮窗靠輸入法視窗下方。輸入法視窗可能與 DeX 應用程式視窗大小不同，實際位置依系統而定。

鍵盤斷線倒數只啟動一次。倒數期間若接回實體鍵盤就取消。重新接上後仍需使用快速面板手動切回拾字。

測試指令（在 src 上層執行）

```sh
javac -encoding UTF-8 -d classes src/tw/keys/DeskMenu.java src/tw/keys/PopupBounds.java src/tw/keys/RouteState.java src/WindowTest.java RouteTest.java
java -cp classes tw.keys.WindowTest
java -cp classes tw.keys.RouteTest
```

實機驗證待辦

- 一般模式、分割畫面、DeX 視窗中試打 g4，按 ↓。檢查上、下、右邊界，切換 16 與 22 sp，確認 PgDn 後能按頁面編號選字。
- 連接兩把實體鍵盤並拔掉其中一把，確認維持拾字。拔掉最後一把時切換文字欄位，確認等待後嘗試切回已啟用的三星鍵盤。
- 短暫斷線後立即重連、關閉自動切換，以及在輸入中旋轉平板，確認選字與查字視窗不會殘留。

## 1.0.0-rc.1 測試

OpenJDK 21，Serial GC，固定 128 MiB 堆積。每版啟動三次，表內為中位數。量測引擎載入前後 GC 後的堆積差，不含 Android 介面或整個程序。每輪取 5,550 次解析與建議的第 95 百分位數。

| 版本 | 引擎堆積差 | 載入 | 解析與建議 P95 |
| --- | ---: | ---: | ---: |
| 0.9.14 | 27.88 MiB | 258.5 ms | 25.3 µs |
| 1.0.0-rc.1 | 9.62 MiB | 156.3 ms | 53.0 µs |

新版減少約 65.5% 的常駐堆積，但 P95 增加。三次結果有波動，不能據此推估平板打字延遲。逐筆比對 135,187 組讀音的顯示文字及候選順序，兩版摘要相同。英文 aul 空格仍有歧義。三星實機與 DeX 待驗證。

在 src 上層執行，若要與舊版比較，請將兩個測試檔放入舊版並省略 Lexicon.java。

```sh
javac -encoding UTF-8 -d classes src/tw/keys/Engine.java src/tw/keys/Lexicon.java src/Bench.java src/LexCheck.java
java -Xmx210m -cp classes tw.keys.LexCheck
java -Xms128m -Xmx128m -XX:+UseSerialGC -cp classes tw.keys.Bench
```
# 拾字 1.0.0-rc.2 候選版

[下載 APK](https://github.com/s10102125/shizi/raw/refs/heads/main/Shizi-1.0.0-rc.2.apk) · [歷代版本](https://github.com/s10102125/shizi/tree/main/archive)

安裝後，設定頁和快捷設定磚都會使用新的幾何鍵盤標誌。設定頁跟隨拾字的外觀選項，桌面圖示則使用系統的亮暗資源。Android 13 以上另提供單色圖層，供支援主題圖示的啟動器配色。

可直接從同簽章的 rc.1 更新。已驗證 APK 簽章與圖示資源，尚未在三星平板或 DeX 實測。輸入引擎沿用 rc.1，英文 aul 加空格仍可能轉為「喵」。
# 拾字 1.0.0-rc.3 候選版

[下載 APK](https://github.com/s10102125/shizi/raw/refs/heads/main/Shizi-1.0.0-rc.3.apk)

| 按鍵 | 注音小框 | 正文 |
| --- | --- | --- |
| `e` | ㄍ | 空白 |
| `e0` | ㄍㄢ | 空白 |
| `e04` | 收起 | 幹 |
| 接著按 ↓ 再按 2 | 選字後收起 | 淦 |

表格以預設詞序為例。完成聲調時先在正文顯示首選字，保留組字狀態，按 ↓ 改字或按 Enter 確認。按 Backspace 可退回未完成的注音。一聲用空白鍵。若編輯器未提供游標座標或已關閉浮窗，注音改在底部顯示。

測試涵蓋按鍵流程與顯示狀態。三星平板和 DeX 的實際浮窗位置仍待確認。
在 src 上層執行 javac -encoding UTF-8 -d classes src/tw/keys/{Engine,Lexicon}.java src/PreviewTest.java && java -cp classes tw.keys.PreviewTest 可測試注音顯示狀態。
