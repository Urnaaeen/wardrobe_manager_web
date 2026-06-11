<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <title>Wardrobe Manager — Бүртгүүлэх</title>
    <style>
        * { box-sizing: border-box; }
        body {
            font-family: Arial, sans-serif;
            background: #f5f5f5;
            margin: 0;
            padding: 0;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .container {
            background: white;
            padding: 40px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            width: 380px;
        }
        h1 {
            text-align: center;
            color: #28324a;
            margin: 0 0 8px 0;
        }
        .subtitle {
            text-align: center;
            color: #888;
            font-size: 13px;
            margin-bottom: 24px;
        }
        .error {
            background: #fee;
            color: #c33;
            padding: 10px;
            border-radius: 4px;
            margin-bottom: 16px;
            font-size: 13px;
        }
        label {
            display: block;
            color: #555;
            font-size: 13px;
            margin-bottom: 4px;
        }
        .hint {
            color: #999;
            font-size: 11px;
            font-weight: normal;
        }
        input[type="text"], input[type="password"] {
            width: 100%;
            padding: 10px;
            border: 1px solid #d0d0d0;
            border-radius: 4px;
            font-size: 14px;
            margin-bottom: 14px;
        }
        button {
            width: 100%;
            padding: 12px;
            background: #28824a;
            color: white;
            border: none;
            border-radius: 4px;
            font-size: 14px;
            font-weight: bold;
            cursor: pointer;
            margin-top: 8px;
        }
        button:hover { background: #1a6238; }
        .link {
            text-align: center;
            margin-top: 16px;
            font-size: 13px;
        }
        .link a {
            color: #2864b4;
            text-decoration: none;
        }
        .link a:hover { text-decoration: underline; }
    </style>
</head>
<body>
    <div class="container">
        <h1>📝 Бүртгүүлэх</h1>
        <p class="subtitle">Шинэ хэрэглэгчийн бүртгэл үүсгэнэ</p>

        <c:if test="${not empty error}">
            <div class="error">
                <c:out value="${error}"/>
            </div>
        </c:if>

        <form method="POST" action="${pageContext.request.contextPath}/register">
            <label for="username">Нэвтрэх нэр <span class="hint">(3-50 тэмдэгт)</span></label>
            <input type="text" id="username" name="username" required autofocus
                   value="<c:out value='${param.username}'/>">

            <label for="password">Нууц үг <span class="hint">(хамгийн багадаа 6 тэмдэгт)</span></label>
            <input type="password" id="password" name="password" required>

            <label for="passwordConfirm">Нууц үгээ давтах</label>
            <input type="password" id="passwordConfirm" name="passwordConfirm" required>

            <button type="submit">Бүртгүүлэх</button>
        </form>

        <div class="link">
            Бүртгэлтэй юу? <a href="${pageContext.request.contextPath}/login">Нэвтрэх</a>
        </div>
    </div>
</body>
</html>