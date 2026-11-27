<%--
  会員登録 入力画面
  呼び出し元：RegiterServlet#doGet / #doPost（confirm でエラー時、back 時）

  [request]
    errors : List<String>  入力エラーメッセージ（エラーが無いときは null）
    member : Member        エラー時の入力値（無いときは null）

  [session]
    member : Member        確認画面から「戻る」、または登録時の重複エラーで戻ったときの入力値
                           （request に member が無いときに、EL が session から見つける）
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<%@ include file="/WEB-INF/jsp/common/head.jsp" %>
<title>会員登録 ー 入力</title>
</head>
<body>
  <%-- 今いる画面（サイドメニューの色付けに使う） --%>
  <c:set var="menu" value="register" />
  <div class="layout">
    <%-- 左：サイドメニュー --%>
    <%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>

    <%-- 右：この画面の中身 --%>
    <main class="content">
      <div class="card">
        <h1>会員登録 (1/3 入力)</h1>

        <%-- ==== エラーメッセージ ==== --%>
        <c:if test="${not empty errors}">
          <ul class="error">
            <c:forEach var="e" items="${errors}">
              <li><c:out value="${e}" /></li>
            </c:forEach>
          </ul>
        </c:if>

        <%-- ==== 入力フォーム ==== --%>
        <%-- 送信先：/register（RegisterServlet）の doPost --%>
        <form action="register" method="post">
          <p>名前：<input type="text" name="name" value="<c:out value='${member.name}'/>"></p>
          <p>年齢：<input type="text" name="age" value="<c:out value='${member.age}'/>"></p>
          <p>メール：<input type="text" name="email" value="<c:out value='${member.email}'/>"></p>
          <input type="hidden" name="action" value="confirm">
          <div class="actions">
            <button type="submit">確認画面へ</button>
          </div>
        </form>
      </div>
    </main>
  </div>
</body>
</html>
