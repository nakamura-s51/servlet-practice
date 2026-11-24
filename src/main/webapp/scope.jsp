<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>スコープ確認</title>
</head>
<body>
	<h1>スコープ確認</h1>
	<p>request の user : [${requestScope.user.name}]</p>
	<p>sssion の user : [${loginUser.name}]</p>
	<p>application の user : [${applicationScope.count}]</p>
	<a href="form.html">フォームへ</a>
	<form action="logout" method="post">
	  <button type="submit">ログアウト</button>
	</form>
</body>
</html>