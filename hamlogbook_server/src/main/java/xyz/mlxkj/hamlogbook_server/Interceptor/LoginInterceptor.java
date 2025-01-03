package xyz.mlxkj.hamlogbook_server.Interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //返回true表示放行，返回false表示拦截
        System.out.println("拦截器生效");
        if(request.getRequestURI().contains("/users/login"))
        {
            return true;
        }
        if(request.getRequestURI().contains("/users/register"))
        {
            return true;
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
}
