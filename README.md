<p align="center"><img src="images/banner.png" alt="MyLuxCar UI 介面元件" width="100%"></p>

<p align="center">
<a href="#使用"><b>使用</b></a>　・　
<a href="#檢查"><b>檢查</b></a>　・　
<a href="#參與"><b>參與</b></a>　・　
<a href="https://github.com/haomaitw/myluxcar-community"><b>社群</b></a>
</p>

[![自動檢查](https://github.com/haomaitw/myluxcar-ui/actions/workflows/build.yml/badge.svg)](https://github.com/haomaitw/myluxcar-ui/actions/workflows/build.yml)

# MyLuxCar UI

適合車內大螢幕的 Android 介面元件，以純 Java 撰寫，沒有其他相依。支援 Android 12（API 31）以上。

與 [MyLuxCar 開放標準](https://github.com/haomaitw/myluxcar-sdk)搭配時，App 的外觀可以和車上其他畫面一致。也可以單獨使用。

| 元件 | 用途 |
|---|---|
| `Tokens`、`Scale` | 色彩（深色、淺色）、字級、圓角、尺寸 |
| `CarButton` | 主要、次要、危險按鈕 |
| `CarSlider` | 滑桿 |
| `CarDialog` | 確認、輸入、單選與多選視窗 |
| `Motion` | 按壓、進場與離場動效 |
| `HoldRing` | 長按進度外框 |
| `Sheen` | 按鍵柔光 |
| `LineIcon`、`SvgPath` | 單色圖示、SVG 路徑轉換 |

## 使用

將 `src/` 加入專案的原始碼資料夾。

```java
CarButton.Palette p = CarButton.Palette.settingsDark();

TextView save = CarButton.make(this, "儲存", CarButton.PRIMARY, CarButton.PILL, false, p, v -> save());

CarDialog d = new CarDialog(this, p);
d.title("移除這個地點？");
d.message("移除後可以重新加入。", 36);
d.actions("取消", "移除", CarButton.DANGER, null, this::remove);
d.showAsDialog(Scale.DIALOG_W);
```

尺寸以像素為單位，依 1080 寬、240 dpi 的直式中控設計。用在其他螢幕時請自行調整。

## 檢查

```bash
ANDROID_JAR=/path/to/platforms/android-35/android.jar ./build.sh
```

## 參與

參與方式見 [CONTRIBUTING](CONTRIBUTING.md)，安全問題見 [SECURITY](SECURITY.md)。所有公開專案的入口為 [myluxcar-community](https://github.com/haomaitw/myluxcar-community)。

## 授權

[Apache License 2.0](LICENSE)，圖示來源見 [NOTICE](NOTICE)。本專案為獨立開發，與車廠無關。
