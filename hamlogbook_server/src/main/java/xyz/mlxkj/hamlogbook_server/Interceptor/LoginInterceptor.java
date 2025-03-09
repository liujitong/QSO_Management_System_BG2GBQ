package xyz.mlxkj.hamlogbook_server.Interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import xyz.mlxkj.hamlogbook_server.util.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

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
        //登录直接放行
        if (request.getRequestURI().contains("/user/login")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/register")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/getEmailCode")) {
            return true;
        }
        if (request.getRequestURI().contains("/user/getPublicKey")) {
            return true;
        }
        //放行窗口
        if (request.getRequestURI().contains("/device/getDeviceNameAndDno")) {
            return true;
        }
        if (request.getRequestURI().contains("/station/getAllStation")) {
            return true;
        }
        //获取指定用户地址信息
        if(request.getRequestURI().contains("/addr/getAddr")){
            //判断传递的userid参数与token中的userid是否一致
            String token = request.getHeader("token");
            boolean flag = handleTokenValidation_User(request, response);
            //如果token验证通过，判断传递的userid参数与token中的userid是否一致
            if (flag) {
                if (JwtUtil.parseToken(token).get("userid").equals(request.getParameter("userId"))) {
                    return true;
                } else {
                    response.setCharacterEncoding("utf-8");
                    response.setContentType("application/json;charset=utf-8");
                    response.getWriter().write("{\"status\":401,\"msg\":\"传递的userid参数与token中的userid不一致\"}");
                    return false;
                }
            }
        }
        //地址信息更新
        if(request.getRequestURI().contains("/addr/update")){
            String token = request.getHeader("token");
            if(JwtUtil.parseToken(token).get("groupid").equals("0")){
                return handleTokenValidation_Admin(request, response);
            }else{
                //先判定是否是用户权限
                return handleTokenValidation_User(request, response);
            }
        }
        //注册用户和管理员权限的接口
        if(request.getRequestURI().contains("/callsignapply/getList")){
            return handleTokenValidation_Admin(request, response)||handleTokenValidation_User(request, response);
        }
        if(request.getRequestURI().contains("/card/getList")){
            return handleTokenValidation_Admin(request, response)||handleTokenValidation_User(request, response);
        }

        //需要注册用户权限的接口
        if (request.getRequestURI().contains("/callsignlink/getByUserid")) {
            return handleTokenValidation_User(request, response);
        }
        if (request.getRequestURI().contains("/callsignapply/add")) {
            return handleTokenValidation_User(request, response);
        }

        //需要管理员用户权限的接口
        if (request.getRequestURI().contains("/station/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/qsl/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/device/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/freq/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/addr/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/user/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/log/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/callsignlink/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/callsignapply/")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/log/getList_admin")) {
            return handleTokenValidation_Admin(request, response);
        }
        if (request.getRequestURI().contains("/log/delete")) {
            return handleTokenValidation_Admin(request, response);
        }
        //如果不放行，返回一个json数据
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write("{\"status\":401,\"msg\":\"你尚未登录，或者无权限这样做！\"}");
        return false;
    }

    private boolean handleTokenValidation_User(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = request.getHeader("token");
        if (token == null || !JwtUtil.verifyToken(token)) {
            response.setCharacterEncoding("utf-8");
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"status\":401,\"msg\":\"token携带不正确\"}");
            return false;
        } else {
            if (JwtUtil.parseToken(token).get("groupid").equals("1")) {
                return true;
            } else {
                return false;
            }
        }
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

    private boolean handleTokenValidation_Admin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = request.getHeader("token");
        if (token == null || !JwtUtil.verifyToken(token)) {
            response.setCharacterEncoding("utf-8");
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"status\":401,\"msg\":\"token携带不正确\"}");
            return false;
        } else {
            if (JwtUtil.parseToken(token).get("groupid").equals("0")) {
                return true;
            } else {
                return false;
            }
        }
    }
}
