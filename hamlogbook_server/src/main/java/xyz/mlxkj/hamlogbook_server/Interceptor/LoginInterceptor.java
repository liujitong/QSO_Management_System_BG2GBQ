package xyz.mlxkj.hamlogbook_server.Interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import xyz.mlxkj.hamlogbook_server.util.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 处理OPTIONS请求(预检请求)，具体看参阅“参考链接>>>http的协议的跨域cors 和 options请求的一些理解”
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, HEAD, POST, PUT, PATCH, DELETE, OPTIONS");
        response.setHeader("Access-Control-Max-Age", "86400");
        response.setHeader("Access-Control-Allow-Headers", "*");
        response.setHeader("Content-Type", "text/html;charset=utf-8");
        if (request.getMethod().equals("OPTIONS")) {
            response.setStatus(HttpServletResponse.SC_OK);
            return false;
        }
        //如果捕获到/error路径，直接放行
        if (request.getRequestURI().contains("/error")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/login")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/register")) {
            return true;
        }
        if (request.getRequestURI().contains("/log/getlist")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/getEmailCode")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/getPublicKey")) {
            return true;
        }
        if (request.getRequestURI().contains("/device/getMaxId")) {
            return true;
        }
        if (request.getRequestURI().contains("/station/")) {
            return handleTokenValidation(request, response);
        }
        if (request.getRequestURI().contains("/qsl/")) {
            return handleTokenValidation(request, response);
        }
        if (request.getRequestURI().contains("/device/")) {
            return handleTokenValidation(request, response);
        }
        if (request.getRequestURI().contains("/freq/")) {
            return handleTokenValidation(request, response);
        }
        //如果不放行，返回一个json数据
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write("{\"status\":401,\"msg\":\"你尚未登录，或者无权限这样做！\"}");
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        //如果不放行，这个方法不会执行
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    private boolean handleTokenValidation(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = request.getHeader("token");
        if (token == null || !JwtUtil.verifyToken(token)) {
            response.setCharacterEncoding("utf-8");
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"status\":401,\"msg\":\"token携带不正确\"}");
            return false;
        } else {
            if (JwtUtil.parseToken(token).get("group").equals("0")) {
                return true;
            } else {
                response.setCharacterEncoding("utf-8");
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write("{\"status\":401,\"msg\":\"无权限\"}");
                return false;
            }
        }
    }
}
