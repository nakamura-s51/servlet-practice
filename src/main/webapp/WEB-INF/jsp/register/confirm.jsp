<%--
  会員登録 確認画面
  呼び出し元：RegiterServlet#doPost（action=confirm で入力チェック OK のとき）

  [session]
    member : Member  入力チェック済みの会員情報（登録するまで session に置いておく）

  [この画面からの遷移]
    戻る     → POST /register（action=back）     → 入力画面（session の member で値が出る）
    登録する → POST /register（action=register） → DB に登録 → 完了画面へ redirect
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<%@ include file="/WEB-INF/jsp/common/head.jsp" %>
<title>会員登録 ー 確認</title>
</head>
<body>
  <h1>会員登録 (2/3 確認)</h1>
  <p>以下の内容で登録します。よろしいですか？</p>

  <%-- ==== 確認内容 ==== --%>
  <%-- ${member} は request には無いので、session から見つかる（EL は request → session の順に探す） --%>
  <table >
    <tr><th>名前</th><td><c:out value="${member.name}" /></td></tr>
    <tr><th>年齢</th><td>${member.age}</td></tr>
    <tr><th>メール</th><td><c:out value="${member.email}" /></td></tr>
  </table>

  <%-- ==== ボタン ==== --%>
  <%-- どちらも同じ /register に POST する。どのボタンかは hidden の action で区別する --%>
  <%-- ※ 入力値（名前など）は送らない。session の member を使うので、確認後に書き換えられない --%>
  <%-- style="display:inline;"：form は本来改行されるので、ボタンを横に並べるため --%>
  <form action="register" method="post" style="display:inline;">
    <input type="hidden" name="action" value="back">
    <button type="submit">戻る</button>
  </form>
  <form action="register" method="post" style="display:inline;">
    <input type="hidden" name="action" value="register">
    <button type="submit">登録する</button>
  </form>
</body>
</html>