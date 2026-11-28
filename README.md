# 会員管理アプリ（Servlet / JSP 学習ポートフォリオ）

Java の Servlet・JSP・JavaBeans を使って作った、**ログイン付きの会員管理 Web アプリ** です。
フレームワークを使わずに、リクエストを受けてから画面を返すまでの流れを自分で組み立てることを目標にしました。

![会員一覧](docs/images/list.png)

## できること

| 機能 | 内容 |
|---|---|
| ログイン / ログアウト | ID とパスワードでログイン。ログインしていないと会員の画面は開けない |
| 会員一覧 | 登録されている会員を表で表示 |
| 会員登録 | 入力 → 確認 → 完了 の3画面で登録 |
| 会員編集 | 名前・年齢・メールを変更 |
| 会員削除 | 確認ダイアログを出してから削除 |
| 入力チェック | 名前の未入力、年齢の範囲、メールの形式・重複をチェックしてエラーを表示 |

## 画面

| ログイン | 会員登録（入力） |
|---|---|
| ![ログイン](docs/images/login.png) | ![会員登録](docs/images/register.png) |

| 会員編集 | 会員一覧 |
|---|---|
| ![会員編集](docs/images/edit.png) | ![会員一覧](docs/images/list.png) |

## 使った技術

| 分類 | 技術 |
|---|---|
| 言語 | Java 25 |
| Web | Jakarta Servlet / JSP / JSTL / EL |
| サーバー | Apache Tomcat 11 |
| データベース | MySQL（JDBC） |
| 開発環境 | Eclipse |
| バージョン管理 | Git / GitHub（ブランチと Pull Request で開発） |

## 構成（MVC）

```
ブラウザ
  ↓ リクエスト
Filter（文字コード・ログイン確認）
  ↓
Servlet（Controller）… 入力を受け取り、処理を決める
  ↓              ↑
Validator      DAO … SQL を実行し、結果を Bean に詰める
                 ↓
               MySQL
  ↓
JSP（View）… Bean の値を画面に表示する
```

| パッケージ / フォルダ | 役割 |
|---|---|
| `servlet` | 画面ごとの Servlet（一覧・登録・編集・ログイン・ログアウト） |
| `dao` | データベースへのアクセス（`MemberDao`、`AccountDao`、接続用の `DBUtil`） |
| `model` | データを入れる JavaBeans（`Member`、`Account`） |
| `validator` | 入力チェック（`MemberValidator`） |
| `filter` | 全リクエストの文字コード設定、ログインしていない人のブロック |
| `util` | パスワードのハッシュ化など |
| `WEB-INF/jsp` | 画面（JSP）。`WEB-INF` の中に置き、URL から直接開けないようにしている |
| `WEB-INF/jsp/common` | 全画面で使う部品（`head.jsp`、`sidebar.jsp`） |

## 工夫したところ

### 安全面
- **パスワードはハッシュ化して保存**（PBKDF2 + ソルト）。DB にパスワードそのものは入れていない
- **SQL インジェクション対策**：SQL はすべて `PreparedStatement` の `?` で値を渡している
- **XSS 対策**：ユーザーが入力した値は `<c:out>` でエスケープして表示
- **セッション固定攻撃の対策**：ログイン成功時に `changeSessionId()` でセッション ID を変更
- **DB の接続情報を Git に入れない**：`db.properties` に分けて `.gitignore` で除外
- **ログアウト後の「戻る」対策**：`LoginFilter` に `response.setHeader("Cache-Control", "no-store");` を書いて画面が保存されないようにする

### 画面の流れ
- **PRG パターン**：登録・削除のあとはリダイレクトして、再読み込み（F5）で二重に処理されないようにした
- **ログインフィルター**：ログインが必要な画面を Filter でまとめて守る
- **データを変える操作は POST**：削除はリンクではなくフォームで送る

### 作り方
- 画面の共通部分（`head.jsp`・`sidebar.jsp`）を include して、全画面で同じ見た目にした
- 今いる画面のメニューを、EL の三項演算子で強調表示
- 機能ごとにブランチを作り、Pull Request でマージする流れで開発

## 動かし方

### 1. データベースを用意する

MySQL に `practice` データベースを作り、次のテーブルを用意します。

```sql
CREATE TABLE web_accounts (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  login_id      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  name          VARCHAR(50)  NOT NULL
);

CREATE TABLE web_members (
  id    INT AUTO_INCREMENT PRIMARY KEY,
  name  VARCHAR(50)  NOT NULL,
  age   INT          NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE
);
```

ログイン用のアカウントの `password_hash` は、`util.PasswordUtil` の `main` を実行して作った値を入れます。

### 2. 接続情報を設定する

`src/main/java/db.properties.example` をコピーして `db.properties` を作り、自分の環境の値を書きます。

```properties
db.url=jdbc:mysql://localhost:3306/practice
db.user=your_user
db.password=your_password
```

### 3. 起動する

Eclipse にプロジェクトを読み込み、Tomcat 11 に追加して起動します。
ブラウザで `http://localhost:8080/servlet-practice/` を開くと、ログイン画面が表示されます。

## AI の活用について

学習中は AI（Claude）に質問しながら進めました。

- **Java・JSP のコード**：自分で書き、AI にレビューしてもらって、間違いを直しながら理解しました
- **CSS のデザイン**：AI に任せて調整しました

## 今後やりたいこと

- 会員一覧の検索・ページ分け
- エラーページ（404 / 500）の用意
- 学校の規約（DAO ではコネクションを取らない、トランザクション）に合わせた書き方への変更
