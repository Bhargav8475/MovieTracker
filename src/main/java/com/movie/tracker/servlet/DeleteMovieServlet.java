package com.movie.tracker.servlet;

import com.movie.tracker.dao.MovieDAO;
import com.movie.tracker.dao.MovieDAOImpl;
import com.movie.tracker.util.DBUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/delete")
public class DeleteMovieServlet extends HttpServlet {

    private MovieDAO movieDAO;    @Override
    public void init() {
        movieDAO = new MovieDAOImpl(DBUtil.getDataSource());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");

        if (idStr == null || idStr.trim().isEmpty()) {
            request.setAttribute("error", "Movie ID is required");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            movieDAO.deleteMovie(id);
            response.sendRedirect("jsp/index.jsp");
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid movie ID");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error while deleting movie", e);
        }
    }
}
