package lab3;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Проверяет попадание точки в область и формирует HTML-страницу с результатом.
 * Вызывается только из ControllerServlet (собственного URL у сервлета нет).
 * Для каждого значения X строится отдельная проверка (X можно выбрать несколько).
 */
public class AreaCheckServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String BEAN_ATTRIBUTE = "resultsBean";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        String controller = req.getContextPath() + "/controller";

        List<PointResult> checked = new ArrayList<>();
        BigDecimal y;
        BigDecimal r;
        try {
            String[] xs = req.getParameterValues("x");
            if (xs.length > AreaChecker.MAX_X_COUNT) {
                throw new AreaChecker.ValidationException("Слишком много значений X (не более " + AreaChecker.MAX_X_COUNT + ")");
            }
            y = AreaChecker.parseY(req.getParameter("y"));
            r = AreaChecker.parseR(req.getParameter("r"));

            // Повторяющиеся значения X проверяем один раз
            Set<BigDecimal> distinct = new LinkedHashSet<>();
            for (String raw : xs) {
                BigDecimal x = AreaChecker.parseX(raw);
                boolean duplicate = false;
                for (BigDecimal seen : distinct) {
                    if (seen.compareTo(x) == 0) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    distinct.add(x);
                }
            }

            long now = System.currentTimeMillis();
            for (BigDecimal x : distinct) {
                checked.add(new PointResult(AreaChecker.format(x), AreaChecker.format(y), AreaChecker.format(r),
                        AreaChecker.isHit(x, y, r), now));
            }
        } catch (AreaChecker.ValidationException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            try (PrintWriter out = resp.getWriter()) {
                out.print(errorPage(e.getMessage(), controller));
            }
            return;
        }

        // Сохраняем результаты в Bean-компоненте (в сессии)
        ResultsBean bean = beanOf(req.getSession(true));
        for (PointResult result : checked) {
            bean.add(result);
        }

        try (PrintWriter out = resp.getWriter()) {
            out.print(resultPage(checked, controller));
        }
    }

    private static ResultsBean beanOf(HttpSession session) {
        synchronized (session) {
            ResultsBean bean = (ResultsBean) session.getAttribute(BEAN_ATTRIBUTE);
            if (bean == null) {
                bean = new ResultsBean();
                session.setAttribute(BEAN_ATTRIBUTE, bean);
            }
            return bean;
        }
    }


    private static String resultPage(List<PointResult> results, String controller) {
        StringBuilder rows = new StringBuilder();
        int hits = 0;
        for (PointResult p : results) {
            if (p.isHit()) {
                hits++;
            }
            rows.append("<tr class=\"result-row\" data-x=\"").append(esc(p.getX()))
                    .append("\" data-y=\"").append(esc(p.getY()))
                    .append("\" data-r=\"").append(esc(p.getR()))
                    .append("\" data-hit=\"").append(p.isHit()).append("\">")
                    .append("<td>").append(esc(p.getX())).append("</td>")
                    .append("<td>").append(esc(p.getY())).append("</td>")
                    .append("<td>").append(esc(p.getR())).append("</td>")
                    .append("<td class=\"").append(p.isHit() ? "hit-yes" : "hit-no").append("\">")
                    .append(p.isHit() ? "Попадание" : "Не попадание").append("</td></tr>\n");
        }
        String back = controller + "?r=" + esc(results.get(0).getR());

        return page("Результат проверки",
                "<h1>Результат проверки</h1>\n"
                        + "<p class=\"summary\">Проверено точек: " + results.size() + ", попаданий: " + hits + ".</p>\n"
                        + "<table id=\"result-table\">\n<thead><tr><th>X</th><th>Y</th><th>R</th><th>Результат</th></tr></thead>\n"
                        + "<tbody>\n" + rows + "</tbody>\n</table>\n"
                        + "<p><a class=\"back\" href=\"" + back + "\">Вернуться к форме</a></p>\n");
    }

    private static String errorPage(String message, String controller) {
        return page("Ошибка запроса",
                "<h1>Ошибка в запросе</h1>\n"
                        + "<p id=\"error-message\" class=\"error\">" + esc(message) + "</p>\n"
                        + "<p><a class=\"back\" href=\"" + controller + "\">Вернуться к форме</a></p>\n");
    }

    private static String page(String title, String content) {
        return "<!DOCTYPE html>\n<html lang=\"ru\">\n<head>\n<meta charset=\"UTF-8\">\n"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
                + "<title>" + title + "</title>\n<style>\n"
                + "body { margin: 0; padding: 24px; font-family: \"Segoe UI\", Verdana, Arial, sans-serif; color: #1b2733; background: #eef2f5; }\n"
                + "main { max-width: 640px; margin: 0 auto; background: #fff; border: 1px solid #d5dde3; border-radius: 4px; padding: 18px 22px; }\n"
                + "h1 { margin: 0 0 12px 0; font-size: 20px; color: #1c581a; }\n"
                + "table { width: 100%; border-collapse: collapse; margin: 10px 0 14px 0; }\n"
                + "th { background: #1c581a; color: #fff; text-align: left; padding: 8px 10px; }\n"
                + "td { padding: 7px 10px; border-bottom: 1px solid #e3e8ec; }\n"
                + "tbody tr:nth-child(even) { background: #f4f6f8; }\n"
                + ".hit-yes { color: #1c7a3e; font-weight: bold; }\n.hit-no { color: #c0392b; font-weight: bold; }\n"
                + ".error { color: #c0392b; font-weight: bold; }\n"
                + "a.back { display: inline-block; padding: 8px 16px; background: #d97a3f; color: #fff; text-decoration: none; border-radius: 3px; }\n"
                + "a.back:hover { background: #c96a30; }\n"
                + "</style>\n</head>\n<body>\n<main>\n" + content + "</main>\n</body>\n</html>\n";
    }

    private static String esc(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
}
