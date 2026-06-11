<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <title>Хувцас нэмэх</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }

        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            background: rgba(0, 0, 0, 0.5);
            backdrop-filter: blur(8px);
            -webkit-backdrop-filter: blur(8px);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
            color: #1a1a2e;
        }

        /* Modal */
        .modal {
            background: white;
            border-radius: 24px;
            width: 100%;
            max-width: 480px;
            max-height: 90vh;
            overflow-y: auto;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            animation: slideUp 0.3s ease-out;
        }

        @keyframes slideUp {
            from {
                opacity: 0;
                transform: translateY(40px) scale(0.95);
            }
            to {
                opacity: 1;
                transform: translateY(0) scale(1);
            }
        }

        /* Modal header */
        .modal-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 20px 24px 16px;
            border-bottom: 1px solid #f0f0f0;
            position: sticky;
            top: 0;
            background: white;
            z-index: 10;
            border-radius: 24px 24px 0 0;
        }

        .modal-header h1 {
            font-size: 18px;
            font-weight: 700;
            color: #1a1a2e;
        }

        .close-btn {
            text-decoration: none;
            color: #666;
            font-size: 22px;
            width: 36px;
            height: 36px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            transition: background 0.2s;
        }

        .close-btn:hover {
            background: #f0f0f0;
            color: #1a1a2e;
        }

        /* Modal body */
        .modal-body {
            padding: 20px 24px;
        }

        /* Image upload */
        .image-upload {
            border: 2px dashed #d8dde6;
            border-radius: 16px;
            padding: 32px 20px;
            text-align: center;
            cursor: pointer;
            transition: all 0.25s;
            margin-bottom: 20px;
            background: #fafbfc;
            position: relative;
            display: block;
        }

        .image-upload:hover {
            border-color: #4a7cc8;
            background: #f5f9ff;
        }

        .image-upload .icon {
            font-size: 40px;
            margin-bottom: 8px;
            opacity: 0.7;
        }

        .image-upload .text {
            font-size: 14px;
            color: #666;
            font-weight: 500;
        }

        .image-upload .subtext {
            font-size: 12px;
            color: #999;
            margin-top: 4px;
        }

        .image-upload input[type="file"] {
            display: none;
        }

        .image-preview {
            width: 100%;
            max-height: 240px;
            object-fit: cover;
            border-radius: 12px;
            display: none;
            margin-top: 12px;
        }

        .image-preview.show {
            display: block;
        }

        /* Form */
        .form-group {
            margin-bottom: 16px;
        }

        label {
            display: block;
            font-size: 13px;
            color: #555;
            margin-bottom: 6px;
            font-weight: 500;
        }

        label .required {
            color: #e74c3c;
            margin-left: 2px;
        }

        input[type="text"], select {
            width: 100%;
            padding: 12px 14px;
            border: 1.5px solid #e8ebf0;
            border-radius: 12px;
            font-size: 14px;
            outline: none;
            background: #fafbfc;
            color: #1a1a2e;
            transition: all 0.2s;
            font-family: inherit;
        }

        input[type="text"]:focus, select:focus {
            border-color: #4a7cc8;
            background: white;
            box-shadow: 0 0 0 3px rgba(74, 124, 200, 0.1);
        }

        select {
            appearance: none;
            background-image: url("data:image/svg+xml;charset=UTF-8,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23888' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3e%3cpolyline points='6 9 12 15 18 9'%3e%3c/polyline%3e%3c/svg%3e");
            background-repeat: no-repeat;
            background-position: right 14px center;
            background-size: 18px;
            padding-right: 40px;
            cursor: pointer;
        }

        /* Two columns */
        .row-2 {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px;
        }

        /* Modal footer */
        .modal-footer {
            display: flex;
            gap: 10px;
            padding: 16px 24px 24px;
            position: sticky;
            bottom: 0;
            background: white;
            border-top: 1px solid #f0f0f0;
            border-radius: 0 0 24px 24px;
        }

        .btn {
            flex: 1;
            padding: 13px;
            border: none;
            border-radius: 12px;
            font-size: 14px;
            font-weight: 600;
            cursor: pointer;
            text-align: center;
            text-decoration: none;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 6px;
            transition: all 0.2s;
            font-family: inherit;
        }

        .btn-primary {
            background: linear-gradient(135deg, #4a7cc8 0%, #2864b4 100%);
            color: white;
            box-shadow: 0 4px 12px rgba(40, 100, 180, 0.3);
        }

        .btn-primary:hover {
            transform: translateY(-1px);
            box-shadow: 0 6px 16px rgba(40, 100, 180, 0.4);
        }

        .btn-secondary {
            background: #f0f0f0;
            color: #555;
        }

        .btn-secondary:hover {
            background: #e0e0e0;
        }

        /* Error */
        .error {
            background: #fff0f0;
            color: #c0392b;
            padding: 12px 14px;
            border-radius: 10px;
            margin-bottom: 16px;
            font-size: 13px;
            border-left: 3px solid #c0392b;
        }
    </style>
</head>
<body>

<!-- Backdrop click closes modal -->
<a href="${pageContext.request.contextPath}/clothing" 
   style="position: fixed; top:0; left:0; right:0; bottom:0; z-index:1;"></a>

<div class="modal" style="position:relative; z-index:2;">

    <div class="modal-header">
        <h1>+ Шинэ хувцас</h1>
        <a href="${pageContext.request.contextPath}/clothing" class="close-btn">×</a>
    </div>

    <form method="POST" action="${pageContext.request.contextPath}/clothing/new"
          enctype="multipart/form-data">

        <div class="modal-body">

            <c:if test="${not empty error}">
                <div class="error">⚠️ <c:out value="${error}"/></div>
            </c:if>

            <!-- Image upload -->
            <label class="image-upload" for="imageInput">
                <div class="icon">📷</div>
                <div class="text">Зураг сонгох</div>
                <div class="subtext">JPG, PNG (5MB хүртэл)</div>
                <img id="imagePreview" class="image-preview" alt="Preview">
                <input type="file" id="imageInput" name="image" accept="image/*"
                       onchange="previewImage(this)">
            </label>

            <!-- Name -->
            <div class="form-group">
                <label for="name">Нэр <span class="required">*</span></label>
                <input type="text" id="name" name="name" required maxlength="100"
                       placeholder="Жишээ: White T-Shirt"
                       value="<c:out value='${param.name}'/>">
            </div>

            <!-- Color -->
            <div class="form-group">
                <label for="color">Өнгө <span class="required">*</span></label>
                <input type="text" id="color" name="color" required maxlength="50"
                       placeholder="Жишээ: White, Blue, Black"
                       value="<c:out value='${param.color}'/>">
            </div>

            <!-- Category -->
            <div class="form-group">
                <label for="category">Төрөл <span class="required">*</span></label>
                <select id="category" name="category" required>
                    <option value="">-- Сонгох --</option>
                    <option value="TOP">👕 Цамц</option>
                    <option value="BOTTOM">👖 Өмд/Юбка</option>
                    <option value="DRESSES">👗 Даашинз</option>
                    <option value="OUTERWEAR">🧥 Гадуур хувцас</option>
                    <option value="SHOES">👟 Гутал</option>
                    <option value="ACCESSORIES">👜 Чимэглэл</option>
                </select>
            </div>

            <!-- Season + Status (2 баганатай) -->
            <div class="row-2">
                <div class="form-group">
                    <label for="season">Улирал <span class="required">*</span></label>
                    <select id="season" name="season" required>
                        <option value="">-- Сонгох --</option>
                        <option value="SPRING">🌸 Хавар</option>
                        <option value="SUMMER">☀️ Зун</option>
                        <option value="AUTUMN">🍂 Намар</option>
                        <option value="WINTER">❄️ Өвөл</option>
                        <option value="SPRING_AUTUMN">🌿 Хавар, намар</option>
                        <option value="ALL">🌐 Бүх улирал</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="status">Төлөв <span class="required">*</span></label>
                    <select id="status" name="status" required>
                        <option value="AVAILABLE">✓ Боломжтой</option>
                        <option value="DIRTY">🫧 Халтар</option>
                        <option value="NOT_AVAILABLE">❌ Байхгүй</option>
                    </select>
                </div>
            </div>

        </div>

        <div class="modal-footer">
            <a href="${pageContext.request.contextPath}/clothing" class="btn btn-secondary">
                Цуцлах
            </a>
            <button type="submit" class="btn btn-primary">
                💾 Хадгалах
            </button>
        </div>

    </form>

</div>

<script>
    function previewImage(input) {
        const file = input.files[0];
        if (file) {
            const reader = new FileReader();
            const preview = document.getElementById('imagePreview');
            reader.onload = function(e) {
                preview.src = e.target.result;
                preview.classList.add('show');
            };
            reader.readAsDataURL(file);
        }
    }

    // ESC товч дарвал closet руу буцаах
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            window.location.href = '${pageContext.request.contextPath}/clothing';
        }
    });
</script>

</body>
</html>