package lab4.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.UUID;

public final class CsrfInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession();
        String token;
        synchronized (session) {
            token = (String) session.getAttribute("csrfToken");
            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute("csrfToken", token);
            }
        }
        request.setAttribute("csrfToken", token);
        response.setHeader("Cache-Control", "no-store");

        if ("POST".equals(request.getMethod())) {
            String[] values = request.getParameterValues("_csrf");
            if (values == null || values.length != 1 || !token.equals(values[0])) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write("<p id=\"result-error\">Обновите страницу и повторите отправку</p>");
                return false;
            }
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView view) {
        if (view != null && view.getViewName() != null && !view.getViewName().startsWith("redirect:")) {
            view.addObject("csrfToken", request.getAttribute("csrfToken"));
        }
    }
}
