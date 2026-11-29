# 作業指示

## やること

- 開発作業は `mymods/` を対象とし、特に指定がなければ `mymods/step-input-next/` を開発対象とする。
- この PC での BML 起動や開発環境の詳細は、存在する場合 `local_docs/bml-startup.md` を確認する。`local_docs/` は Git 管理外の環境固有情報として扱う。
- 開発用 BML はリポジトリ直下の `BML-0.36.0-dev.17-windows/` を使う。Patchbay Launcher が管理する別のインストールと区別する。両者は mod の配置先が別で、有効状態などのユーザー設定を共有する。
- mod を使って Bitwig を起動するときは開発用 BML の `bml-ui.cmd` を開き、Maps と Mods の状態を確認してから Load する。既に起動中の Bitwig や Patchbay がある場合は状態を確認し、ユーザーの作業を妨げないようにする。
- `step-input-next` のビルドはリポジトリルートから `mise exec -- python scripts/build_mod.py step-input-next` を使い、必要に応じて `--check` で既存リリースと比較する。
- mod の開発時は、変更後に適切なビルドと確認を行い、原則として生成した mod を開発用 BML の `mods/` へ反映するところまで行う。既存版を更新する場合は復元できるよう旧版を Git 管理外に退避する。Bitwig が起動中でもファイル反映を試み、反映後の再起動はユーザーが行う。反映したバージョンと検証結果を報告する。
- Patchbay の UI 操作はユーザーが担当する。ファイル反映後、必要な Refresh、選択状態の確認、Load をユーザーに案内し、実際の入力動作を確認できていない場合はその旨を伝える。
- `prepare-mod.cmd` でオフライン検証する場合、第 2 引数には mod フォルダー自体ではなく、検証対象の mod フォルダーを含む専用の親ディレクトリを指定する。出力と対象 mod 数を確認する。
- 起動やロードの成否は BML の画面や `state/launch-console.log`、`sessions/` で確認し、Bitwig の起動確認と mod の実際の動作確認を区別して報告する。

## やってはいけないこと

- Bitwig のファイル、その派生物や解析ダンプ、BML のコンパイル用 JAR、mod のリリース ZIP、JAR、クラスファイルその他のビルド生成物を Git に追加・コミット・push しない。配布用の ZIP が必要な場合はローカルで生成し、Git 管理外に保つ。`.gitignore` を強制的に無視して追加しない。
- `step-input-next` と `step-input-arrow-advance` を同時にロードしない。同じ Bitwig メソッドをフックする。
- BML の `mods/` 直下に mod 以外のフォルダーを作らない。特に `mods/components` のような空フォルダーは、この BML では Mods 一覧の描画エラーの原因になる。正規の `components/` は BML 直下にある。
- 一覧が空になっただけで mod 本体が原因と決めつけない。`mods/` 内の構成とログを確認する。
- Launcher 側の mod や共有設定を、開発用 BML だけに影響するものと決めつけて変更しない。
- `local_docs/` の環境固有の実パスやメモを Git に追加しない。
