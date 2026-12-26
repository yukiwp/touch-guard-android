# Touch Guard for Android

動画視聴中の誤タッチを防ぐ試用版Androidアプリ。Android 8.0以上。

## 使い方

1. 起動して「重ね合わせ表示」を許可します。
2. 「解除ジェスチャーを登録・変更」を押し、入力枠に好きな形を一筆書きします。簡単な線でも登録できます。枠内で判定を試してください。
3. 「クイック設定にタイルを追加」を押します。Android 8〜12は通知パネルの編集から「タッチロック」を追加します。
4. YouTubeなどで動画を再生し、タイルを押すと通知パネルを閉じてロックを開始します。
5. 画面へ直接同じ形・同じ向き・同じ方向で描き、指を離すと解除します。位置・大きさ・速度の違いは許容します。不一致なら軌跡を消してロックを継続します。

**電源ボタンで画面を消すと終了します。再点灯してもロックしません。** 音量ボタンは通常どおり利用できます。画面上の設定ボタンから3秒後にロックする動作確認も可能です。

## ビルドとAPK

GitHub Actionsの **Android build** はmainへのpush/PR/手動実行で単体テスト・Lint・debug APKをビルドします。成功した実行のArtifactsから `touch-guard-debug-apk` を取得し、解凍した `app-debug.apk` をインストールしてください。

ローカルではJDK 17とAndroid SDK 35を用意し、`bash ./gradlew testDebugUnitTest lintDebug assembleDebug` を実行します。

CIのAPKは標準の一時的なdebug署名です。実行間で署名が変わり、上書きできない場合は旧版のアンインストールが必要です（登録ジェスチャーも消えます）。本番の鍵は含めていません。公開前に安定した署名管理とAAB配布を整備します。

## 制約

- 端末の完全ロックや本人認証を目的としたものではありません。通知領域・ホーム操作・システム画面は完全には遮断できません。
- オーバーレイを禁止する他アプリや、端末固有の省電力制御によって動作しないことがあります。
- タイル開始時は透明なActivityを経由します。動画の継続と開始タイミングは実機検証が必要です。
- 一筆書きの形状照合は近似判定です。簡単な形を含め誤一致の可能性があります。
- Play公開前の試用版です。実機試験・審査・公開署名は未完了です。

## 設計と検証

- [確定要件と未完了項目](docs/REQUIREMENTS.md)
- [実機テスト手順](docs/TESTING.md)
- [プライバシー](PRIVACY.md)

`SYSTEM_ALERT_WINDOW`とユーザーが開始する`specialUse` FGSを使用します。AccessibilityService、ネットワーク、画面キャプチャは使用しません。登録ジェスチャーは端末内だけに保存します。

参考: [Android Overlay](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)、[Quick Settings](https://developer.android.com/reference/android/service/quicksettings/TileService)、[FGS specialUse](https://developer.android.com/develop/background-work/services/fgs/service-types#special-use)。
