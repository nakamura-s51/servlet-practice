<%--
  会員登録 完了画面
  呼び出し元：RegiterServlet#doGet（action=done）
              ← 登録後の redirect（PRG パターン）で来る

  [request]
    registeredName : String        登録した名前（session から移し替えたもの。F5 後は null）
    members        : List<Member>  会員一覧（0件のときは空リスト）

  [この画面からの遷移]
    続けて登録する → GET /register → 入力画面（session の member は削除済みなので空欄）
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<%@ include file="/WEB-INF/jsp/common/head.jsp" %>
<title>会員登録 ー 完了</title>
</head>
<body>
  <h1>会員登録 (3/3 完了)</h1>
  <p>登録が完了しました🎉</p>

  <%-- ==== 登録した人へのメッセージ ==== --%>
  <%-- registeredName は session から取り出してすぐ消している
       → F5 で再読み込みすると null になるので、この行だけ消える（一覧は残る） --%>
  <c:if test="${not empty registeredName}">
    <p><c:out value="${registeredName}" />さん。ようこそ！</p>
  </c:if>

  <%-- ==== 会員一覧 ==== --%>
  <%-- members.size()：EL では List のメソッドを直接呼べる --%>
  <h2>会員一覧 (${members.size()}名)</h2>
  <table >
    <tr><th>No</th><th>ID</th><th>名前</th><th>年齢</th><th>メール</th></tr>
    <%-- varStatus="st"：ループの状態。st.count で「今何件目か」（1, 2, 3…） --%>
    <c:forEach var="m" items="${members}" varStatus="st">
      <tr>
        <td>${st.count}</td>  <%-- 何件目か（画面上の連番） --%>
        <td>${m.id}</td>      <%-- DB の ID（削除があると番号が飛ぶ） --%>
        <td><c:out value="${m.name}" /></td>
        <td>${m.age}</td>
        <td><c:out value="${m.email}" /></td>
      </tr>
    </c:forEach>
  </table>

  <%-- 入力画面を開くだけなので GET（リンク） --%>
  <p><a href="register">続けて登録する</a></p>
   <%-- 会員一覧を開くだけなので GET（リンク） --%>
  <p><a href="members">会員一覧へ</a></p>

</body>
</html>