<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.time.LocalTime" %>
<% 
  String name = "sayaka";
int hour = LocalTime.now().getHour();
String greeting;
if (hour < 12) {
	greeting = "おはようございます";
} else if (hour < 18) {
	greeting = "こんにちは";
} else {
	greeting = "こんばんは";
}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Hello JSP! </title>
</head>
<body>
  <h1>Hello JSP!</h1>
  <p><%= greeting %>, <%= name %>さん</p>
  <p><%= LocalTime.now().withNano(0) %>です</p>
  
  <ul>
    <% for (int i = 1; i <= 5; i++) { %> 
      <li>項目<%= i %></li>
    <% } %>
  </ul>
</body>
</html>