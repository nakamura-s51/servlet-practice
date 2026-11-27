<%--
全画面で使うサイドメニュー
使い方：<c:set var="menu" value="members" />で今いる画面を決めてから include する
menu : 今いる画面（members / register）。そのメニューに色をつける
※ include される部品なので、<html> や <body> は書かない
 --%>
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="sidebar">
  <p class="sidebar-title">会員管理</p>

  <%-- 今いる画面なら class="active" にして色を付ける（条件 ? 真の時 : 偽の時） --%>
  <a href="${pageContext.request.contextPath}/members" class="${menu == 'members' ? 'active' : ''}">会員一覧</a>
  <a href="${pageContext.request.contextPath}/register" class="${menu == 'register' ? 'active' : ''}">新規登録</a>

  <%-- ログイン中の人とログアウト --%>
  <div class="sidebar-user">
    <c:out value="${loginAccount.name}" />さん
    <%-- ログアウト：状態を変えるので POST --%>
    <form action="${pageContext.request.contextPath}/logout" method="post">
      <button type="submit">ログアウト</button>
    </form>
  </div>
</nav>
