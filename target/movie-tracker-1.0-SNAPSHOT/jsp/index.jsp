<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.movie.tracker.dao.*, com.movie.tracker.model.Movie, com.movie.tracker.util.DBUtil" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

<%
    MovieDAO dao = new MovieDAOImpl(DBUtil.getDataSource());
    request.setAttribute("wantList", dao.getAllMovies().stream().filter(Movie::isWantToWatch).toList());
    request.setAttribute("watchedList", dao.getAllMovies().stream().filter(m -> !m.isWantToWatch()).toList());
%>

<!DOCTYPE html>
<html lang="en" class="bg-[#f8fafc] dark:bg-[#0f172a]">
<head>
    <title>Movie Tracker</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        body {
            font-family: 'Outfit', sans-serif;
        }
        .glass-morphism {
            background: rgba(255, 255, 255, 0.05);
            backdrop-filter: blur(10px);
            border: 1px solid rgba(255, 255, 255, 0.1);
        }
        .custom-shadow {
            box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
        }
    </style>
</head>
<body class="min-h-screen p-6 md:p-10 bg-gradient-to-br from-slate-50 to-slate-100 dark:from-slate-900 dark:to-slate-800 text-slate-900 dark:text-slate-100">

    <!-- Header -->
    <header class="max-w-5xl mx-auto text-center mb-16">
        <!-- Main Title Container -->
        <div class="glass-morphism p-8 rounded-3xl custom-shadow bg-white/90 dark:bg-slate-800/90">
            <!-- Icon and Title -->
            <div class="flex items-center justify-center mb-4">
                <div class="relative">
                    <span class="text-5xl animate-pulse">🎬</span>
                    <div class="absolute -top-1 -right-1 w-3 h-3 bg-green-500 rounded-full animate-ping"></div>
                </div>
                <h1 class="text-4xl md:text-6xl font-bold ml-4 bg-gradient-to-r from-violet-600 via-fuchsia-500 to-indigo-600 bg-clip-text text-transparent">
                    Movie Tracker
                </h1>
            </div>

            <!-- Tagline -->
            <p class="text-slate-600 dark:text-slate-300 text-lg md:text-xl mt-4 max-w-2xl mx-auto">
                Your personal cinema companion. Track what you've watched and discover what's next.
            </p>

            <!-- Stats Bar -->
            <div class="flex justify-center gap-8 mt-6 text-sm">
                <div class="flex items-center gap-2">
                    <span class="w-2 h-2 bg-amber-400 rounded-full"></span>
                    <span class="text-slate-600 dark:text-slate-300">
                        ${wantList.size()} Movies to Watch
                    </span>
                </div>
                <div class="flex items-center gap-2">
                    <span class="w-2 h-2 bg-emerald-400 rounded-full"></span>
                    <span class="text-slate-600 dark:text-slate-300">
                        ${watchedList.size()} Movies Watched
                    </span>
                </div>
            </div>
        </div>
    </header>

    <!-- Add Movie Button -->
    <div class="text-center mb-12">
        <a href="${pageContext.request.contextPath}/jsp/add_movie.jsp"
           class="inline-flex items-center gap-2 bg-gradient-to-r from-violet-600 to-indigo-600 text-white font-medium py-3 px-8 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200">
            <span class="text-xl">➕</span>
            <span class="text-lg">Add Movie</span>
        </a>
    </div>

    <!-- Tab Switch Buttons -->
    <div class="flex justify-center gap-6 mb-12">
        <button onclick="showTab('wantTab')" id="btnWant"
                class="flex items-center gap-2 bg-amber-400 text-amber-900 font-medium px-8 py-3 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200">
            <span>📌</span> Want to Watch
        </button>
        <button onclick="showTab('watchedTab')" id="btnWatched"
                class="flex items-center gap-2 bg-slate-700 text-white font-medium px-8 py-3 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200">
            <span>✅</span> Watched
        </button>
    </div>

    <!-- Want to Watch Tab -->
    <div id="wantTab" class="tab">
        <div class="glass-morphism rounded-2xl p-8 shadow-xl max-w-7xl mx-auto mb-12 bg-white/90 dark:bg-slate-800/90">
            <h2 class="text-2xl font-semibold text-amber-500 mb-6 flex items-center gap-3">
                <span>📌</span> Movies to Watch
            </h2>
            <div class="overflow-x-auto">
                <table class="w-full border-collapse">
                    <thead>
                        <tr class="border-b border-slate-200 dark:border-slate-700">
                            <th class="p-4 text-left font-semibold">Title</th>
                            <th class="p-4 text-left font-semibold">Language</th>
                            <th class="p-4 text-left font-semibold">Genre</th>
                            <th class="p-4 text-left font-semibold">Release Year</th>
                            <th class="p-4 text-left font-semibold">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${wantList}">
                            <tr class="border-b border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors">
                                <td class="p-4">${fn:escapeXml(m.title)}</td>
                                <td class="p-4">${fn:escapeXml(m.language)}</td>
                                <td class="p-4">${fn:escapeXml(m.genre)}</td>
                                <td class="p-4">${m.releaseYear}</td>
                                <td class="p-4">
                                    <div class="flex gap-3">
                                        <form method="get" action="${pageContext.request.contextPath}/edit">
                                            <input type="hidden" name="id" value="${m.id}">
                                            <button class="bg-emerald-500 hover:bg-emerald-600 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors">Edit</button>
                                        </form>
                                        <form method="post" action="${pageContext.request.contextPath}/delete" onsubmit="return confirm('Are you sure?');">
                                            <input type="hidden" name="id" value="${m.id}">
                                            <button class="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors">Delete</button>
                                        </form>
                                        <button type="button" class="bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors" onclick="openMoveToWatchedDialog(${m.id}, '${fn:escapeXml(m.title)}')">Move to Watched</button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Watched Tab -->
    <div id="watchedTab" class="tab hidden">
        <div class="glass-morphism rounded-2xl p-8 shadow-xl max-w-7xl mx-auto bg-white/90 dark:bg-slate-800/90">
            <h2 class="text-2xl font-semibold text-emerald-500 mb-6 flex items-center gap-3">
                <span>✅</span> Watched Movies
            </h2>
            <div class="overflow-x-auto">
                <table class="w-full border-collapse">
                    <thead>
                        <tr class="border-b border-slate-200 dark:border-slate-700">
                            <th class="p-4 text-left font-semibold">Title</th>
                            <th class="p-4 text-left font-semibold">Language</th>
                            <th class="p-4 text-left font-semibold">Genre</th>
                            <th class="p-4 text-left font-semibold">Year</th>
                            <th class="p-4 text-left font-semibold">Watched On</th>
                            <th class="p-4 text-left font-semibold">Rating</th>
                            <th class="p-4 text-left font-semibold">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${watchedList}">
                            <tr class="border-b border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors">
                                <td class="p-4">${fn:escapeXml(m.title)}</td>
                                <td class="p-4">${fn:escapeXml(m.language)}</td>
                                <td class="p-4">${fn:escapeXml(m.genre)}</td>
                                <td class="p-4">${m.releaseYear}</td>
                                <td class="p-4">${m.dateWatched}</td>
                                <td class="p-4">
                                    <span class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm">
                                        ${m.rating}/10
                                    </span>
                                </td>
                                <td class="p-4">
                                    <form method="post" action="${pageContext.request.contextPath}/delete" onsubmit="return confirm('Delete this watched movie?');">
                                        <input type="hidden" name="id" value="${m.id}">
                                        <button class="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors">Delete</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Add Move to Watched Modal -->
    <div id="moveToWatchedModal" class="fixed inset-0 bg-black bg-opacity-40 flex items-center justify-center z-50 hidden">
        <div class="bg-white dark:bg-slate-800 rounded-xl p-8 w-full max-w-md shadow-2xl relative">
            <button onclick="closeMoveToWatchedDialog()" class="absolute top-3 right-3 text-gray-400 hover:text-gray-700 dark:hover:text-white text-2xl">&times;</button>
            <h3 class="text-xl font-semibold mb-4 text-center text-blue-600 dark:text-blue-300">Move to Watched</h3>
            <form id="moveToWatchedForm" method="post" action="${pageContext.request.contextPath}/edit" class="space-y-4">
                <input type="hidden" name="id" id="moveMovieId">
                <div class="mb-2">
                    <label class="block text-sm font-medium mb-1">Movie</label>
                    <input type="text" id="moveMovieTitle" class="w-full px-3 py-2 rounded bg-slate-100 dark:bg-slate-700 text-slate-900 dark:text-white" readonly>
                </div>
                <div>
                    <label for="date_watched" class="block text-sm font-medium mb-1">Date Watched<span class="text-red-500">*</span></label>
                    <input type="date" id="moveDateWatched" name="date_watched" required class="w-full px-3 py-2 rounded border border-slate-300 dark:border-slate-600 bg-slate-100 dark:bg-slate-700 text-slate-900 dark:text-white">
                </div>
                <div>
                    <label for="rating" class="block text-sm font-medium mb-1">Rating (1–10)<span class="text-red-500">*</span></label>
                    <input type="number" id="moveRating" name="rating" min="1" max="10" required class="w-full px-3 py-2 rounded border border-slate-300 dark:border-slate-600 bg-slate-100 dark:bg-slate-700 text-slate-900 dark:text-white">
                </div>
                <input type="hidden" name="title" id="moveHiddenTitle">
                <input type="hidden" name="language" id="moveHiddenLanguage">
                <input type="hidden" name="genre" id="moveHiddenGenre">
                <input type="hidden" name="release_year" id="moveHiddenReleaseYear">
                <button type="submit" class="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg transition">Submit</button>
            </form>
        </div>
    </div>

    <!-- Tab JS -->
    <script>
        function showTab(tabId) {
            document.getElementById('wantTab').classList.add('hidden');
            document.getElementById('watchedTab').classList.add('hidden');
            document.getElementById(tabId).classList.remove('hidden');

            const btnWant = document.getElementById('btnWant');
            const btnWatched = document.getElementById('btnWatched');

            if (tabId === 'wantTab') {
                btnWant.className = 'flex items-center gap-2 bg-amber-400 text-amber-900 font-medium px-8 py-3 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200';
                btnWatched.className = 'flex items-center gap-2 bg-slate-700 text-white font-medium px-8 py-3 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200';
            } else {
                btnWatched.className = 'flex items-center gap-2 bg-emerald-500 text-white font-medium px-8 py-3 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200';
                btnWant.className = 'flex items-center gap-2 bg-slate-700 text-white font-medium px-8 py-3 rounded-xl shadow-lg hover:shadow-xl transition-all duration-200';
            }
        }

        function openMoveToWatchedDialog(id, title) {
            // Find the row for this movie and get its data
            const row = Array.from(document.querySelectorAll('#wantTab tbody tr')).find(tr => tr.querySelector('input[name="id"]').value == id);
            document.getElementById('moveMovieId').value = id;
            document.getElementById('moveMovieTitle').value = title;
            // Fill hidden fields for title, language, genre, release_year
            const tds = row.querySelectorAll('td');
            document.getElementById('moveHiddenTitle').value = tds[0].innerText;
            document.getElementById('moveHiddenLanguage').value = tds[1].innerText;
            document.getElementById('moveHiddenGenre').value = tds[2].innerText;
            document.getElementById('moveHiddenReleaseYear').value = tds[3].innerText;
            document.getElementById('moveToWatchedModal').classList.remove('hidden');
        }

        function closeMoveToWatchedDialog() {
            document.getElementById('moveToWatchedModal').classList.add('hidden');
        }
    </script>
</body>
</html>