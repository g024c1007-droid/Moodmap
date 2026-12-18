# Moodmap

日々の気分と生活習慣を記録・可視化し、自分の調子の傾向を振り返るAndroidアプリの学校課題制作です。気分スコア（1〜10）、コメント、睡眠時間、歩数、タグを記録し、日付別一覧、カレンダー、直近7日間のグラフ、基本統計、睡眠時間別の気分スコア比較を表示します。

記録のある日を対象に集計し、分析結果を記録に基づく関連傾向として表示することで、日々の振り返りを支援します。医療診断・治療ではなく、生活記録と自己理解を目的としています。公開版の機能は記録・可視化・統計分析を中心とし、通知、外部API連携、複数要因のトリガーマップなどは拡張項目です。

## 技術スタック

- Kotlin / Jetpack Compose / Material 3
- MVVM / Repository Pattern / StateFlow
- Room（SQLite、DBスキーマ version 2）/ Hilt / DataStore Preferences
- Gradle 9.4.1 / Android Gradle Plugin 9.2.1 / Kotlin 2.2.10
- JUnit / Android Instrumented Test
- Codex等の生成AIを開発支援に使用

## 起動方法

Android Studioでこのリポジトリを開き、JDK 21とAndroid SDK（compileSdk 37、minSdk 29、targetSdk 34）を用意してください。SDKのローカルパスは環境に合わせて設定します。Gradle Sync後にAndroidエミュレーターまたは検証用端末でDebugビルドを実行してください。

Windows:
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

macOS/Linux: `./gradlew assembleDebug` などの形式で、同じGradleタスクを実行してください。最後のコマンドには接続済みのエミュレーターまたは端末が必要です。

## ディレクトリ

- `app/src/main/`：アプリ本体（UI、Navigation、ViewModel、Repository、Room、分析ロジック）
- `app/src/debug/`：デモ用の架空ログ30件の生成・削除機能（Debug限定）
- `app/src/test/`：単体テスト
- `app/src/androidTest/`：Room、Migrationなどの端末・エミュレーター上のテスト
- `app/schemas/`：Roomのスキーマ履歴（1、2）
- `gradle/`：依存バージョン管理、Gradle Wrapper

## 開発時の検証記録

添付された元プロジェクトの生成済みテストレポートを2026年12月18日に確認しました。

| 項目 | 結果 |
| --- | --- |
| 単体テスト | 80件成功、失敗・エラー・スキップ0件 |
| Instrumented test | 8件成功、失敗・エラー・スキップ0件 |
| Android Lint | エラー0件、警告16件（未使用リソース、依存バージョン、targetSdkなど） |

開発レポートにはDebug・Releaseビルド成功の記録があります。公開準備時は元プロジェクトの生成済みレポートを照合しました。ビルドやテストの再実行はAndroid SDKとエミュレーターを設定した環境で、上記コマンドを使用して確認できます。

## 公開用の整理

Android Studioプロジェクトのアプリ本体、Gradle設定、テスト、Roomスキーマを整理したソース公開版です。元ZIPのビルド生成物、キャッシュ、ローカルSDK設定、IDE固有設定、学校提出用資料、スクリーンショット、内部開発記録等は含めていません。実装ロジックは変更せず、公開用READMEと除外設定を整備しました。
