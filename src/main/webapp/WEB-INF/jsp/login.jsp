<%--
  ログイン画面
  呼び出し元：LoginServlet#doGet / #doPost（ログイン失敗時）

  [request]
    error   : String  エラーメッセージ（無いときは null）
    loginId : String  失敗したときに入力していたログイン ID（無いときは null）

  [この画面からの遷移]
    ログインボタン → POST /login（loginId, password） → LoginServlet#doPost
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<%@ include file="/WEB-INF/jsp/common/head.jsp" %>
<title>ログイン</title>
</head>
<body>
  <%-- ログイン前なのでサイドメニューは出さない。小さいカードを画面の真ん中に置く --%>
  <main class="card narrow">
    <h1>ログイン</h1>

    <%-- ==== エラーメッセージ（ログイン失敗時だけ） ==== --%>
    <c:if test="${not empty error}">
      <p class="error"><c:out value="${error}" /></p>
    </c:if>

    <%-- ==== ログインフォーム ==== --%>
    <%-- パスワードをURLに載せないため、必ずpost --%>
    <form action="login" method="post">
      <%-- ユーザー入力を戻すので c:out でエスケープ（XSS 対策） --%>
      <p>ログインID：<input type="text" name="loginId" value="<c:out value='${loginId}'/>" ></p>

      <%-- type="password" : 入力した文字が●で表示される（隠すのは画面だけで暗号化では無い）--%>
      <%-- valueは書かない：パスワードをHTMLに埋め込まないため --%>
      <p>パスワード：<input type="password" name="password"></p>

      <button type="submit">ログイン</button>
    </form>
  </main>
</body>
</html>
