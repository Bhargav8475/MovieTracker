<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html lang="en" class="bg-[#1E1E2F] text-white">
<head>
    <title>Add Movie - Movie Tracker</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Poppins', sans-serif; }
    </style>
</head>
<body class="min-h-screen flex items-center justify-center px-4 py-12">

    <div class="bg-[#2A2A40] rounded-2xl p-8 shadow-xl w-full max-w-lg">
        <h2 class="text-2xl font-bold text-center text-yellow-400 mb-8">🎬 Add New Movie</h2>

        <form method="post" action="${pageContext.request.contextPath}/add" class="space-y-5">
            <!-- Title -->
            <div>
                <label for="title" class="block mb-1 text-sm font-medium text-gray-200">Title*</label>
                <input type="text" id="title" name="title" required
                       class="w-full px-4 py-2 rounded-lg bg-[#1E1E2F] border border-gray-600 focus:ring-2 focus:ring-blue-500 outline-none">
            </div>

            <!-- Language -->
            <div>
                <label for="language" class="block mb-1 text-sm font-medium text-gray-200">Language*</label>
                <input type="text" id="language" name="language" required
                       class="w-full px-4 py-2 rounded-lg bg-[#1E1E2F] border border-gray-600 focus:ring-2 focus:ring-blue-500 outline-none">
            </div>

            <!-- Genre -->
            <div>
                <label for="genre" class="block mb-1 text-sm font-medium text-gray-200">Genre*</label>
                <input type="text" id="genre" name="genre" required
                       class="w-full px-4 py-2 rounded-lg bg-[#1E1E2F] border border-gray-600 focus:ring-2 focus:ring-blue-500 outline-none">
            </div>
        
            <!-- Release Year -->
            <div>
                <label for="release_year" class="block mb-1 text-sm font-medium text-gray-200">Release Year*</label>
                <input type="number" id="release_year" name="release_year" required
                       class="w-full px-4 py-2 rounded-lg bg-[#1E1E2F] border border-gray-600 focus:ring-2 focus:ring-blue-500 outline-none">
            </div>

            
            <!-- Date Watched -->
            <!--
            <div>
                <label for="date_watched" class="block mb-1 text-sm font-medium text-gray-200">Date Watched</label>
                <input type="date" id="date_watched" name="date_watched"
                       class="w-full px-4 py-2 rounded-lg bg-[#1E1E2F] border border-gray-600 focus:ring-2 focus:ring-blue-500 outline-none">
            </div>
            -->

            <!-- Rating -->
            <!--
            <div>
                <label for="rating" class="block mb-1 text-sm font-medium text-gray-200">Rating (1–10)</label>
                <input type="number" id="rating" name="rating" min="1" max="10"
                       class="w-full px-4 py-2 rounded-lg bg-[#1E1E2F] border border-gray-600 focus:ring-2 focus:ring-blue-500 outline-none">
            </div>
            -->
            

            <!-- Buttons -->
            <div class="flex gap-4 pt-4">
                <button type="submit"
                        class="w-1/2 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg transition">
                    Add Movie
                </button>
                <a href="${pageContext.request.contextPath}/jsp/index.jsp"
                   class="w-1/2 bg-red-600 hover:bg-red-700 text-white font-semibold text-center py-2 rounded-lg transition">
                    Cancel
                </a>
            </div>
        </form>

        <!-- Error message -->
        <c:if test="${error != null}">
            <div class="mt-6 bg-red-100 text-red-700 px-4 py-3 rounded-md text-center">
                ${error}
            </div>
        </c:if>

        <!-- Back Link -->
        <div class="text-center mt-6">
            <a href="${pageContext.request.contextPath}/jsp/index.jsp"
               class="text-sm text-gray-400 hover:text-white transition">← Back to Home</a>
        </div>
    </div>

</body>
</html>
