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
    body {
        margin: 0;
        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
        background: #f8f9fb;
        color: #1a1a2e;
    }

    .app-layout {
        display: flex;
        min-height: 100vh;
    }

    /* Sidebar */
    .sidebar {
        width: 260px;
        background: white;
        border-right: 1px solid #ececec;
        display: flex;
        flex-direction: column;
        padding: 24px 16px;
        position: fixed;
        top: 0;
        left: 0;
        bottom: 0;
        z-index: 50;
    }

    .sidebar .brand {
        font-size: 18px;
        font-weight: 700;
        padding: 8px 12px 24px;
        color: #1a1a2e;
        border-bottom: 1px solid #f0f0f0;
        margin-bottom: 16px;
    }

    .sidebar nav {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 6px;
    }

    .sidebar nav a {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 14px;
        text-decoration: none;
        color: #555;
        border-radius: 12px;
        font-size: 14px;
        font-weight: 500;
        transition: all 0.2s;
    }

    .sidebar nav a:hover {
        background: #f5f5f7;
        color: #1a1a2e;
    }

    .sidebar nav a.active {
        background: linear-gradient(90deg, #a855f7 0%, #ec4899 100%);
        color: white;
        font-weight: 600;
        box-shadow: 0 4px 12px rgba(168, 85, 247, 0.3);
    }

    .sidebar nav a .icon {
        font-size: 20px;
        width: 24px;
        text-align: center;
    }

    /* Sidebar footer */
    .sidebar-footer {
        border-top: 1px solid #f0f0f0;
        padding-top: 16px;
        display: flex;
        flex-direction: column;
        gap: 6px;
    }

    .sidebar-footer .footer-link {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 14px;
        text-decoration: none;
        color: #555;
        border-radius: 12px;
        font-size: 14px;
        font-weight: 500;
        transition: background 0.2s;
    }

    .sidebar-footer .footer-link:hover { background: #f5f5f7; }
    .sidebar-footer .footer-link .icon { font-size: 20px; width: 24px; text-align: center; }

    .user-card {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 10px;
        background: #fafafa;
        border-radius: 12px;
        margin-top: 6px;
    }
    .user-avatar {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        background: linear-gradient(135deg, #a855f7 0%, #ec4899 100%);
        color: white;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: bold;
        font-size: 14px;
        flex-shrink: 0;
    }
    .user-info {
        flex: 1;
        min-width: 0;
    }
    .user-info .name {
        font-size: 13px;
        font-weight: 600;
        color: #1a1a2e;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }
    .user-info .role {
        font-size: 11px;
        color: #888;
    }
    .logout-btn {
        background: none;
        border: none;
        color: #888;
        cursor: pointer;
        padding: 6px 10px;
        border-radius: 6px;
        font-size: 16px;
        text-decoration: none;
        flex-shrink: 0;
    }
    .logout-btn:hover {
        background: #ffe5e5;
        color: #c0392b;
    }

    /* Main content */
    .main-content {
        flex: 1;
        margin-left: 260px;
        padding: 32px 40px;
    }
</style>

<div class="sidebar">
    <div class="brand">Wardrobe Manager</div>

    <nav>
        <a href="${ctx}/dashboard" class="${activeMenu == 'home' ? 'active' : ''}">
            <span class="icon">🏠</span>
            <span>Home</span>
        </a>
        <a href="${ctx}/create" class="${activeMenu == 'create' ? 'active' : ''}">
            <span class="icon">👕</span>
            <span>Create Outfit</span>
        </a>
        <a href="${ctx}/clothing" class="${activeMenu == 'closet' ? 'active' : ''}">
            <span class="icon">🛍️</span>
            <span>My Closet</span>
        </a>
    </nav>

    <div class="sidebar-footer">
        <div class="user-card">
            <div class="user-avatar">
                <c:out value="${loggedInUser.username.substring(0, 1).toUpperCase()}"/>
            </div>
            <div class="user-info">
                <div class="name"><c:out value="${loggedInUser.username}"/></div>
                <div class="role"><c:out value="${loggedInUser.role}"/></div>
            </div>
            <a href="${ctx}/logout" class="logout-btn" title="Гарах">↪</a>
        </div>
    </div>
</div>