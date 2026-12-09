<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>MVC Calculator</title>
  <style>
    body { font-family: Arial, sans-serif; margin: 40px; }
    input { padding: 6px; margin: 4px; }
    button { padding: 6px 14px; font-size: 16px; }
    .result { margin-top: 15px; font-size: 20px; color: green; }
    .error  { margin-top: 15px; font-size: 18px; color: red; }
  </style>
</head>
<body>
  <h2>Calculator (MVC)</h2>

  <!-- VIEW: only collects input and displays output. No logic here. -->
  <form action="calculate" method="post">
    <input type="number" step="any" name="num1" value="${num1}" placeholder="First number" required>
    <input type="number" step="any" name="num2" value="${num2}" placeholder="Second number" required>
    <br>
    <button type="submit" name="operation" value="add">+</button>
    <button type="submit" name="operation" value="subtract">-</button>
    <button type="submit" name="operation" value="multiply">*</button>
    <button type="submit" name="operation" value="divide">/</button>
  </form>

  <div class="result">${not empty result ? "Result = " : ""}${result}</div>
  <div class="error">${error}</div>
</body>
</html>
