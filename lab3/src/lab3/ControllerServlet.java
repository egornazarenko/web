package lab3;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Единственная точка входа приложения (GET /controller).
 * Если запрос содержит координаты точки и радиус, передаёт его AreaCheckServlet,
 * иначе показывает страницу с формой (JSP).
 */
public class ControllerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        boolean hasPoint = req.getParameterValues("x") != null
                && req.getParameter("y") != null
                && req.getParameter("r") != null;

        if (hasPoint) {
            // У AreaCheckServlet нет URL-адреса: добраться до него можно только отсюда, по имени
            getServletContext().getNamedDispatcher("AreaCheckServlet").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(req, resp);
        }
    }
}
