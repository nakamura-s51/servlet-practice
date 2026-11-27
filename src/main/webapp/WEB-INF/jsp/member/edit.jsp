<%--
会員編集画面
呼び出しもと：MemberEditServlet#doGet / #doPost(入力エラー時)

[request]
 member : Member      編集対象の会員（入力エラー時は入力値）
 errors : List<String> 入力エラーメッセージ（無い時は null）

 [この画面からの遷移]
    更新するボタン → POST /member-edit（id, name, age, email） → MemberEditServlet#doPost
    一覧へ戻る     → GET  /members                             → MemberListServlet#doGet
 --%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<%@ include file="/WEB-INF/jsp/common/head.jsp" %>
<title>会員編集</title>
</head>
<body>
  <%-- 今いる画面（会員一覧の中の画面なので members） --%>
  <c:set var="menu" value="members" />
  <div class="layout">
    <%-- 左：サイドメニュー --%>
    <%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>

    <%-- 右：この画面の中身 --%>
    <main class="content">
      <div class="card">
        <h1>会員編集</h1>

        <%-- ==== エラーメッセージ（doPost の入力エラーで戻ってきたときだけ）==== --%>
        <%-- doGet で来たときは errors が無い（null）ので表示されない --%>
        <c:if test="${not empty errors}">
          <ul class="error">
            <c:forEach var="e" items="${errors}">
              <li><c:out value="${e}" /></li>
            </c:forEach>
          </ul>
        </c:if>

        <%-- === 編集フォーム === --%>
        <%-- 初期値：doGet なら DB の値、入力エラーなら入力した値（どちらも request の member） --%>
        <form action="member-edit" method="post">

          <%-- 更新対象の特定に使う（画面には出さずに送る）
               ※ hidden は書き換えられる
                 存在しない id → update の件数 0 で検知できる
                 他人の id     → 検知できない（本来は「編集してよい人か」をサーバー側で確認する） --%>
          <input type="hidden" name="id" value="${member.id}">

          <%-- 表示用（ただの文字なので送信されない。input にすると ID を変更できてしまう） --%>
          <p>ID：${member.id}</p>

          <%-- value の中も c:out でエスケープ（" で属性を閉じられて script を埋め込まれるのを防ぐ） --%>
          <p>名前：<input type="text" name="name" value="<c:out value='${member.name}'/>" ></p>

          <%-- ※ 年齢が数字でなくてエラーになったときは、member.age が null なので空欄で戻る --%>
          <p>年齢：<input type="text" name="age" value="<c:out value='${member.age}'/>" ></p>
          <p>メール：<input type="text" name="email" value="<c:out value='${member.email}'/>" ></p>
          <%-- ボタンを横に並べる --%>
          <div class="actions">
            <button type="submit">更新する</button>
            <%-- 見るだけの移動なので GET（リンク）。見た目だけボタンにする --%>
            <a href="members" class="btn secondary">一覧へ戻る</a>
          </div>
        </form>
      </div>
    </main>
  </div>
</body>
</html>
