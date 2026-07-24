# gitbucket-html-preview-plugin

[GitBucket](https://github.com/gitbucket/gitbucket) 用プラグイン。リポジトリのファイルビュー画面で `.html` / `.htm` ファイルを開いたとき、生ソースの代わりにレンダリング結果をその場でプレビュー表示します。

対応バージョン: GitBucket 4.46.1 以降

## インストール

1. [Releases](../../releases) または `sbt assembly` でビルドしたプラグインjarを用意する
2. `$GITBUCKET_HOME/plugins/` にjarを配置する
3. GitBucketを起動（または既に起動中なら再配置後に自動リロード、反映されない場合は再起動）する

## 使い方

リポジトリ内の `.html` / `.htm` ファイルをファイルビューで開くと、自動的にプレビューが表示されます。生ソースを見たい場合は従来通り「Raw」ボタンを使用してください。

## セキュリティについて

プレビューは `<iframe sandbox="allow-scripts">` の中で表示されます。`allow-same-origin` は付与していないため、プレビュー内で実行されるスクリプトは GitBucket 本体とは別のオペークオリジンとして扱われ、GitBucket のセッションCookieやDOMへはアクセスできません。プレビュー配信専用のHTTPレスポンスにも `Content-Security-Policy: sandbox allow-scripts` と `X-Content-Type-Options: nosniff` を付与しており、iframeを介さずURLへ直接アクセスした場合も同じ保護が働きます。

ただし、これは GitHub Pages のような別ドメインでの配信に比べると保護は弱く、同一オリジン内でのフィッシング的な見た目の偽装（GitBucketの画面に見せかけたコンテンツ表示）までは防げません。信頼できないコントリビューターが任意にpushできるリポジトリでは、その点を踏まえてご利用ください。

リポジトリ設定の `safeMode` が有効な場合は、プレビューを表示せず標準の生ソース表示にフォールバックします。

## 既知の制限

- プレビュー対象のHTMLファイル自体のみを配信します。同一ディレクトリの隣接CSS/JS/画像ファイルへの相対参照（`<link>`, `<script src="./x.js">` 等）は解決されません。
- Git LFSで管理されたHTMLファイルには対応していません。

## リリース手順（メンテナ向け）

`build.sbt` の `version` を更新してコミットし、`vX.Y.Z` 形式のタグをpushすると、GitHub Actions（`.github/workflows/release.yml`）が `sbt assembly` でjarをビルドし、GitHub Releaseに自動添付します。

```
git tag v1.0.0
git push origin v1.0.0
```

## ライセンス

[Apache License 2.0](./LICENSE)
