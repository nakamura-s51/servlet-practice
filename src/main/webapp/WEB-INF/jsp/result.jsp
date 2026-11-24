<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>結果</title>
</head>
<body>
  <h1>結果</h1>
  
  <c:choose>
  <c:when test="${not empty error}">
    <p style="color:red"><c:out value="${error}"/></p>
  </c:when>
  <c:otherwise>
      <p>名前：<c:out value="${user.name}"></c:out></p>
      <p>年齢：${user.age}歳</p>
      <c:if test="${user.adult}">
        <p>成人です</p>
      </c:if>
      <c:if test="${not user.adult}">
        <p>未成年です</p>
      </c:if>
    </c:otherwise>
   </c:choose>
   
   <h2>これまでの入力履歴</h2>
   <c:if test="${empty history}">
     <p>まだ履歴はありません</p>
   </c:if>
   <ul>
     <!-- 繰り返す対象のリストから1件ずつ取り出したものをhとよぶ、 varStatusは今、繰り返し何周目か　という情報を入れておく箱-->   
     <c:forEach var="h" items="${history}" varStatus="st">
       <li>${st.count}. <c:out value="${h.name}" />(${h.age}歳)</li>
     </c:forEach>
   </ul>
   
  <a href="form.html">戻る</a>
  <a href="logout">ログアウト</a>
</body>
</html>