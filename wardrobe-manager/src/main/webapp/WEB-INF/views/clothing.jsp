<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <title>My Closet — Wardrobe Manager</title>
</head>
<body>

<div class="app-layout">

    <jsp:include page="/WEB-INF/views/layout/sidebar.jsp"/>

    <main class="main-content">

        <style>
            * { box-sizing: border-box; }

            /* Page header */
            .page-header {
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin-bottom: 28px;
            }
            .page-header h1 {
                font-size: 28px;
                font-weight: 700;
                color: #1a1a2e;
            }
            .add-btn {
                background: linear-gradient(135deg, #a855f7 0%, #8b5cf6 100%);
                color: white;
                text-decoration: none;
                padding: 12px 22px;
                border-radius: 12px;
                font-weight: 600;
                font-size: 14px;
                display: flex;
                align-items: center;
                gap: 6px;
                box-shadow: 0 4px 12px rgba(168, 85, 247, 0.3);
                transition: all 0.2s;
            }
            .add-btn:hover {
                transform: translateY(-1px);
                box-shadow: 0 6px 16px rgba(168, 85, 247, 0.4);
            }
            .add-btn .plus {
                font-size: 18px;
                font-weight: 600;
            }

            /* Search */
            .search-wrapper {
                position: relative;
                margin-bottom: 28px;
            }
            .search-wrapper .icon {
                position: absolute;
                left: 18px;
                top: 50%;
                transform: translateY(-50%);
                color: #999;
                font-size: 16px;
            }
            .search-input {
                width: 100%;
                padding: 14px 18px 14px 48px;
                border: 1px solid #e5e7eb;
                border-radius: 999px;
                font-size: 14px;
                background: white;
                outline: none;
                font-family: inherit;
                transition: all 0.2s;
            }
            .search-input:focus {
                border-color: #a855f7;
                box-shadow: 0 0 0 3px rgba(168, 85, 247, 0.1);
            }

            /* Filter row */
            .filter-section {
                margin-bottom: 18px;
            }
            .filter-label {
                font-size: 13px;
                color: #555;
                font-weight: 500;
                margin-bottom: 8px;
            }
            .filter-pills {
                background: #f1f3f5;
                border-radius: 999px;
                padding: 4px;
                display: flex;
                gap: 4px;
            }
            .filter-pills a {
                flex: 1;
                padding: 10px 16px;
                text-align: center;
                text-decoration: none;
                color: #555;
                border-radius: 999px;
                font-size: 13px;
                font-weight: 500;
                transition: all 0.2s;
            }
            .filter-pills a:hover { color: #1a1a2e; }
            .filter-pills a.active {
                background: white;
                color: #1a1a2e;
                font-weight: 600;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
            }

            /* Card grid */
            .grid {
                display: grid;
                grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
                gap: 20px;
                margin-top: 28px;
            }

            .card {
                background: white;
                border-radius: 16px;
                overflow: hidden;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
                cursor: pointer;
                transition: all 0.25s;
                border: 2px solid transparent;
            }
            .card:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
            }

            /* Status badge variants */
            .card.status-dirty { border-color: #ec4899; }

            .card .img-wrap {
                position: relative;
                aspect-ratio: 1;
                background: #f0f0f0;
                overflow: hidden;
            }
            .card .img-wrap img {
                width: 100%;
                height: 100%;
                object-fit: cover;
            }
            .card .img-wrap .placeholder {
                width: 100%;
                height: 100%;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #c0c0c0;
                font-size: 60px;
            }
            .status-badge {
                position: absolute;
                top: 12px;
                right: 12px;
                padding: 4px 10px;
                border-radius: 999px;
                font-size: 11px;
                font-weight: 700;
                letter-spacing: 0.3px;
            }
            .status-available {
                background: #dcfce7;
                color: #15803d;
            }
            .status-dirty-badge {
                background: #fce7f3;
                color: #be185d;
            }
            .status-not-available {
                background: #fef2f2;
                color: #b91c1c;
            }

            .card .info {
                padding: 14px 16px;
            }
            .card .info h3 {
                font-size: 15px;
                font-weight: 700;
                color: #1a1a2e;
                margin-bottom: 6px;
            }
            .card .info .meta {
                font-size: 12px;
                color: #888;
            }
            .card .info .meta strong {
                color: #555;
                font-weight: 600;
            }

            /* Empty */
            .empty {
                text-align: center;
                padding: 80px 20px;
                background: white;
                border-radius: 16px;
                color: #888;
            }
            .empty .emoji { font-size: 64px; margin-bottom: 16px; }
            .empty p { margin-bottom: 8px; }
        </style>

        <!-- Header -->
        <div class="page-header">
            <h1>My Closet</h1>
            <a href="${pageContext.request.contextPath}/clothing/new" class="add-btn">
                <span class="plus">+</span> Add
            </a>
        </div>

        <!-- Search + Filter form -->
        <form method="GET" action="${pageContext.request.contextPath}/clothing" id="filterForm">

            <!-- Search -->
            <div class="search-wrapper">
                <span class="icon">🔍</span>
                <input type="text" name="search" class="search-input" placeholder="Search clothes..."
                       value="<c:out value='${param.search}'/>"
                       onchange="this.form.submit()">
            </div>

            <!-- Hidden fields to keep filter values when one changes -->
            <input type="hidden" name="category" id="categoryHidden" value="<c:out value='${param.category}'/>">
            <input type="hidden" name="season" id="seasonHidden" value="<c:out value='${param.season}'/>">
            <input type="hidden" name="status" id="statusHidden" value="<c:out value='${param.status}'/>">

        </form>

        <!-- Category filter -->
        <div class="filter-section">
            <div class="filter-label">Category</div>
            <div class="filter-pills">
                <a href="?search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${empty param.category ? 'active' : ''}">All</a>
                <a href="?category=TOP&search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${param.category == 'TOP' ? 'active' : ''}">Tops</a>
                <a href="?category=BOTTOM&search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${param.category == 'BOTTOM' ? 'active' : ''}">Bottoms</a>
                <a href="?category=SHOES&search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${param.category == 'SHOES' ? 'active' : ''}">Shoes</a>
                <a href="?category=DRESSES&search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${param.category == 'DRESSES' ? 'active' : ''}">Dresses</a>
                <a href="?category=OUTERWEAR&search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${param.category == 'OUTERWEAR' ? 'active' : ''}">Outerwear</a>
                <a href="?category=ACCESSORIES&search=${param.search}&season=${param.season}&status=${param.status}"
                   class="${param.category == 'ACCESSORIES' ? 'active' : ''}">Accessories</a>
            </div>
        </div>

        <!-- Season filter -->
        <div class="filter-section">
            <div class="filter-label">Season</div>
            <div class="filter-pills">
                <a href="?category=${param.category}&search=${param.search}&status=${param.status}"
                   class="${empty param.season ? 'active' : ''}">All</a>
                <a href="?season=SUMMER&category=${param.category}&search=${param.search}&status=${param.status}"
                   class="${param.season == 'SUMMER' ? 'active' : ''}">Summer</a>
                <a href="?season=WINTER&category=${param.category}&search=${param.search}&status=${param.status}"
                   class="${param.season == 'WINTER' ? 'active' : ''}">Winter</a>
                <a href="?season=AUTUMN&category=${param.category}&search=${param.search}&status=${param.status}"
                   class="${param.season == 'AUTUMN' ? 'active' : ''}">Autumn</a>
                <a href="?season=SPRING&category=${param.category}&search=${param.search}&status=${param.status}"
                   class="${param.season == 'SPRING' ? 'active' : ''}">Spring</a>
            </div>
        </div>

        <!-- Status filter -->
        <div class="filter-section">
            <div class="filter-label">Status</div>
            <div class="filter-pills">
                <a href="?category=${param.category}&search=${param.search}&season=${param.season}"
                   class="${empty param.status ? 'active' : ''}">All</a>
                <a href="?status=AVAILABLE&category=${param.category}&search=${param.search}&season=${param.season}"
                   class="${param.status == 'AVAILABLE' ? 'active' : ''}">Available</a>
                <a href="?status=DIRTY&category=${param.category}&search=${param.search}&season=${param.season}"
                   class="${param.status == 'DIRTY' ? 'active' : ''}">Dirty</a>
                <a href="?status=NOT_AVAILABLE&category=${param.category}&search=${param.search}&season=${param.season}"
                   class="${param.status == 'NOT_AVAILABLE' ? 'active' : ''}">Not Available</a>
            </div>
        </div>

        <!-- Cards grid -->
        <c:choose>
            <c:when test="${empty clothingList}">
                <div class="empty">
                    <div class="emoji">📦</div>
                    <p style="font-size: 16px; font-weight: 600; color: #1a1a2e;">Хувцас алга байна</p>
                    <p>+ Add товчоор шинэ хувцас нэмнэ үү</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="grid">
                    <c:forEach var="c" items="${clothingList}">
                        <div class="card ${c.status == 'DIRTY' ? 'status-dirty' : ''}"
                             onclick="location.href='${pageContext.request.contextPath}/clothing/detail?id=${c.id.value}'">

                            <div class="img-wrap">
                                <c:choose>
                                    <c:when test="${not empty c.image}">
                                        <img src="${pageContext.request.contextPath}/clothing/image?id=${c.id.value}"
                                             alt="<c:out value='${c.name}'/>">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="placeholder">🖼️</div>
                                    </c:otherwise>
                                </c:choose>

                                <c:choose>
                                    <c:when test="${c.status == 'AVAILABLE'}">
                                        <span class="status-badge status-available">AVAILABLE</span>
                                    </c:when>
                                    <c:when test="${c.status == 'DIRTY'}">
                                        <span class="status-badge status-dirty-badge">DIRTY</span>
                                    </c:when>
                                    <c:when test="${c.status == 'NOT_AVAILABLE'}">
                                        <span class="status-badge status-not-available">NOT AVAILABLE</span>
                                    </c:when>
                                </c:choose>
                            </div>

                            <div class="info">
                                <h3><c:out value="${c.name}"/></h3>
                                <div class="meta">
                                    <strong><c:out value="${c.category}"/></strong> • <c:out value="${c.color}"/>
                                </div>
                            </div>

                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>

    </main>

</div>

</body>
</html>