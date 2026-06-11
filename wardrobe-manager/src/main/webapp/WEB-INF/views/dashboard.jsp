<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <title>Wardrobe Manager — Home</title>
</head>
<body>

<div class="app-layout">

    <jsp:include page="/WEB-INF/views/layout/sidebar.jsp"/>

    <main class="main-content">

        <style>
            * { box-sizing: border-box; }

            .page-header {
                margin-bottom: 32px;
            }
            .page-header h1 {
                font-size: 28px;
                font-weight: 700;
                color: #1a1a2e;
            }
            .page-header p {
                color: #888;
                font-size: 14px;
                margin-top: 4px;
            }

            .section { margin-bottom: 48px; }
            .section-header {
                display: flex;
                align-items: center;
                gap: 8px;
                margin-bottom: 20px;
            }
            .section-header .icon {
                font-size: 22px;
            }
            .section-header h2 {
                font-size: 22px;
                font-weight: 700;
                color: #1a1a2e;
            }

            /* Trending grid */
            .trending-grid {
                display: grid;
                grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
                gap: 24px;
            }

            .trending-card {
                background: white;
                border-radius: 16px;
                overflow: hidden;
                box-shadow: 0 2px 12px rgba(0,0,0,0.06);
                cursor: pointer;
                transition: all 0.3s;
            }
            .trending-card:hover {
                transform: translateY(-4px);
                box-shadow: 0 8px 24px rgba(0,0,0,0.12);
            }
            .trending-card .img-wrap {
                position: relative;
                aspect-ratio: 3/4;
                background: #f0f0f0;
                overflow: hidden;
            }
            .trending-card img {
                width: 100%;
                height: 100%;
                object-fit: cover;
            }
            .trending-card .heart-badge {
                position: absolute;
                top: 12px;
                right: 12px;
                background: rgba(0,0,0,0.6);
                backdrop-filter: blur(8px);
                color: white;
                padding: 6px 12px;
                border-radius: 999px;
                font-size: 13px;
                font-weight: 600;
                display: flex;
                align-items: center;
                gap: 4px;
            }
            .trending-card .info {
                padding: 16px 20px;
            }
            .trending-card .info h3 {
                font-size: 17px;
                font-weight: 700;
                margin-bottom: 8px;
                color: #1a1a2e;
            }
            .trending-card .info .tag {
                display: inline-block;
                background: #f0f0f0;
                color: #555;
                padding: 4px 12px;
                border-radius: 999px;
                font-size: 12px;
                font-weight: 500;
            }

            /* Saved grid */
            .saved-grid {
                display: grid;
                grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
                gap: 20px;
            }
            .saved-card {
                background: white;
                border-radius: 16px;
                overflow: hidden;
                box-shadow: 0 2px 12px rgba(0,0,0,0.06);
                cursor: pointer;
                display: flex;
                transition: all 0.3s;
            }
            .saved-card:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 24px rgba(0,0,0,0.1);
            }
            .saved-card img,
            .saved-card .placeholder {
                width: 130px;
                height: 130px;
                object-fit: cover;
                flex-shrink: 0;
            }
            .saved-card .placeholder {
                background: #f0f0f0;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 44px;
                color: #ccc;
            }
            .saved-card .info {
                padding: 16px;
                flex: 1;
                display: flex;
                flex-direction: column;
                justify-content: center;
            }
            .saved-card .info h3 {
                font-size: 16px;
                font-weight: 700;
                margin-bottom: 8px;
                color: #1a1a2e;
            }
            .saved-card .info .tags {
                display: flex;
                gap: 6px;
                flex-wrap: wrap;
            }
            .saved-card .info .tag {
                background: #f3f4f6;
                color: #555;
                padding: 3px 10px;
                border-radius: 999px;
                font-size: 11px;
                font-weight: 500;
            }

            /* Empty state */
            .empty {
                background: white;
                border-radius: 16px;
                padding: 60px 20px;
                text-align: center;
                color: #888;
                box-shadow: 0 2px 12px rgba(0,0,0,0.06);
            }
            .empty .emoji { font-size: 60px; margin-bottom: 16px; }
            .empty p {
                margin-bottom: 6px;
            }
            .empty a {
                display: inline-block;
                margin-top: 16px;
                background: linear-gradient(90deg, #a855f7, #ec4899);
                color: white;
                text-decoration: none;
                padding: 12px 24px;
                border-radius: 12px;
                font-weight: 600;
            }
        </style>

        <div class="page-header">
            <h1>Сайн уу, <c:out value="${loggedInUser.username}"/>! 👋</h1>
            <p>Энэ өдөр өмсөх хувцасаа сонгоцгооё</p>
        </div>

        <!-- Trending Outfits -->
        <section class="section">
            <div class="section-header">
                <span class="icon">📈</span>
                <h2>Trending Outfits</h2>
            </div>
            <div class="trending-grid">

                <div class="trending-card">
                    <div class="img-wrap">
                        <img src="https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=600" alt="Summer Street Style">
                        <span class="heart-badge">❤️ 234</span>
                    </div>
                    <div class="info">
                        <h3>Summer Street Style</h3>
                        <span class="tag">Summer</span>
                    </div>
                </div>

                <div class="trending-card">
                    <div class="img-wrap">
                        <img src="https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600" alt="Business Casual">
                        <span class="heart-badge">❤️ 189</span>
                    </div>
                    <div class="info">
                        <h3>Business Casual</h3>
                        <span class="tag">All Season</span>
                    </div>
                </div>

                <div class="trending-card">
                    <div class="img-wrap">
                        <img src="https://images.unsplash.com/photo-1509631179647-0177331693ae?w=600" alt="Cozy Winter">
                        <span class="heart-badge">❤️ 312</span>
                    </div>
                    <div class="info">
                        <h3>Cozy Winter</h3>
                        <span class="tag">Winter</span>
                    </div>
                </div>

            </div>
        </section>

        <!-- My Saved Outfits -->
        <section class="section">
            <div class="section-header">
                <span class="icon">💎</span>
                <h2>Миний сүүлийн хувцас</h2>
            </div>

            <c:choose>
                <c:when test="${empty myOutfits}">
                    <div class="empty">
                        <div class="emoji">📦</div>
                        <p style="font-size: 16px; font-weight: 600; color: #1a1a2e;">Хувцас алга байна</p>
                        <p>Эхлээд хувцасаа нэмж эхлээрэй</p>
                        <a href="${pageContext.request.contextPath}/clothing/new">+ Хувцас нэмэх</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="saved-grid">
                        <c:forEach var="c" items="${myOutfits}">
                            <div class="saved-card" onclick="location.href='${pageContext.request.contextPath}/clothing/detail?id=${c.id.value}'">
                                <c:choose>
                                    <c:when test="${not empty c.image}">
                                        <img src="${pageContext.request.contextPath}/clothing/image?id=${c.id.value}"
                                             alt="<c:out value='${c.name}'/>">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="placeholder">👕</div>
                                    </c:otherwise>
                                </c:choose>
                                <div class="info">
                                    <h3><c:out value="${c.name}"/></h3>
                                    <div class="tags">
                                        <span class="tag"><c:out value="${c.color}"/></span>
                                        <span class="tag"><c:out value="${c.season}"/></span>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

    </main>

</div>

</body>
</html>