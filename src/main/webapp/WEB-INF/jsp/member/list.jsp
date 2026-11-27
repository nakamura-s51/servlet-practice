<%--
  会員一覧画面
  呼び出し元：MemberListServlet #doGet

  [request]
  members : List<Member> 会員一覧（0件の時は空リスト）
  message : String       処理結果メッセージ（削除しましたなど）（無い時は null）

  [この画面からの遷移]
    編集リンク → GET  /member-edit?id=xx              → MemberEditServlet#doGet
    削除ボタン → POST /members（action=delete, id=xx） → MemberListServlet#doPost
  --%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<%@ include file="/WEB-INF/jsp/common/head.jsp" %>
<title>会員一覧</title>
</head>
<body>
  <%-- 今いる画面（サイドメニューの色付けに使う） --%>
  <c:set var="menu" value="members" />
  <div class="layout">
    <%-- 左：サイドメニュー（ログイン中の人とログアウトもここ） --%>
    <%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>

    <%-- 右：この画面の中身 --%>
    <main class="content">
      <div class="card">
        <%-- 見出しと「新規登録」ボタンを左右に並べる --%>
        <div class="page-header">
          <h1>会員一覧</h1>
          <%-- 新規登録を開くだけなので GET（リンク）。見た目だけボタンにする --%>
          <a href="register" class="btn">＋ 新規登録</a>
        </div>

        <%-- ==== 処理結果メッセージ ==== --%>
        <%-- 削除・更新のあと、redirect 前に session に入れたもの（Servlet で request に移し替え済み） --%>
        <c:if test="${not empty message}">
          <p class="message"><c:out value="${message}" /></p>
        </c:if>

        <%-- ==== 会員一覧の表示 ==== --%>
        <%-- c:choose = if / else。0件なら「いません」、1件以上なら表 --%>
        <c:choose>
          <c:when test="${empty members}">
            <p>会員はいません</p>
          </c:when>

          <c:otherwise>
            <table>
              <tr>
                <th>ID</th>
                <th>名前</th>
                <th>年齢</th>
                <th>メール</th>
                <th>操作</th>
              </tr>
              <%-- members から1件ずつ m に取り出して、1行ずつ表示 --%>
              <c:forEach var="m" items="${members}">
                <%-- id / age は数字なので c:out 不要。name / email はユーザー入力なので c:out でエスケープ（XSS 対策） --%>
                <tr>
                  <td>${m.id}</td>
                  <td><c:out value="${m.name}" /></td>
                  <td>${m.age}</td>
                  <td><c:out value="${m.email}" /></td>
                  <td>
                    <%-- 編集：画面を表示するだけなので GET（リンク） --%>
                    <a href="member-edit?id=${m.id}" class="btn secondary small">編集</a>

                    <%-- 削除：データを変えるので POST（フォーム）。リンクだと先読み等で勝手に消える恐れがある --%>
                    <%-- onsubmit：送信する直前に JavaScript を実行する
                         confirm：確認ダイアログを出す（OK → true / キャンセル → false）return false なら送信を中止する → 削除ボタンの押し間違い防止
                         ※ ブラウザ側だけの確認なので、セキュリティ対策ではない --%>
                    <form action="members" method="post" style="display:inline;" onsubmit="return confirm('${m.id}番の会員を削除しますか？');">
                      <%-- hidden：画面には出さずに送る値。「何をするか」と「どの会員か」 --%>
                      <%-- ※ ユーザーが書き換えられるので、Servlet 側で数字チェック・件数チェックをしている --%>
                      <input type="hidden" name="action" value="delete">
                      <input type="hidden" name="id" value="${m.id}">
                      <button type="submit" class="danger small">削除</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </table>
          </c:otherwise>
        </c:choose>
      </div>
    </main>
  </div>
</body>
</html>
