<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String contextPath = request.getContextPath();
    String currentURI = request.getRequestURI();
    String activeMenu = "";
    if (currentURI.endsWith("/dashboard") || currentURI.endsWith("/home")) activeMenu = "home";
    else if (currentURI.contains("/create")) activeMenu = "create";
    else if (currentURI.contains("/clothing")) activeMenu = "closet";
    request.setAttribute("activeMenu", activeMenu);
    request.setAttribute("ctx", contextPath);
%>

<style>
    body { padding-bottom: 90px; }

    .bottom-nav {
        position: fixed;
        bottom: 0;
        left: 0;
        right: 0;
        background: white;
        border-top: 1px solid #e5e5e5;
        display: flex;
        justify-content: space-around;
        align-items: center;
        padding: 10px 0;
        max-width: 600px;
        margin: 0 auto;
        box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
    }

    .bottom-nav a {
        text-decoration: none;
        color: #888;
        display: flex;
        flex-direction: column;
        align-items: center;
        font-size: 11px;
        padding: 6px 16px;
        transition: color 0.2s;
        flex: 1;
        text-align: center;
    }

    .bottom-nav a .icon {
        font-size: 24px;
        margin-bottom: 4px;
    }

    .bottom-nav a.active {
        color: #2864b4;
    }

    .bottom-nav a.active .icon {
        transform: scale(1.1);
    }

    .bottom-nav a:hover {
        color: #2864b4;
    }
</style>

<div class="bottom-nav">
    <a href="${ctx}/dashboard" class="${activeMenu == 'home' ? 'active' : ''}">
        <span class="icon">🏠</span>
        <span>Home</span>
    </a>
    <a href="${ctx}/create" class="${activeMenu == 'create' ? 'active' : ''}">
        <span class="icon">✨</span>
        <span>Create</span>
    </a>
    <a href="${ctx}/clothing" class="${activeMenu == 'closet' ? 'active' : ''}">
        <span class="icon">👔</span>
        <span>Closet</span>
    </a>
</div>