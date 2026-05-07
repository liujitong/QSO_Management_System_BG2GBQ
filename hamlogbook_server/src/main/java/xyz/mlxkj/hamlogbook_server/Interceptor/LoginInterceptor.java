package xyz.mlxkj.hamlogbook_server.Interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import xyz.mlxkj.hamlogbook_server.util.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    // 定义公开路径集合
    private static final Set<String> PUBLIC_PATHS = new HashSet<>(Arrays.asList(
            "/user/login",//用户登录
            "/user/register",//用户注册
            "/user/getEmailCode",//获取邮箱验证码
            "/user/getPublicKey",//获取公钥
            "/device/getDeviceNameAndDno",//获取设备名称和设备编号
            "/device/getById",//获取设备名称和设备编号
            "/freq/getByName",//获取名称
            "/station/getByID",//获取台站信息
            "/station/getAllStation",//获取所有台站地址
            "/error",//错误页面
            "/log/getListPublic",//查询通联日志(非管理员)
            "/log/getLogByCallsignAndBase64Id",//
            "/confirm/",//确认表
            "/getAddressEmail",
            "/card/sign",
            "/qsl/getByQslno",
            "/application"

    ));


    // 定义路径权限配置（按匹配顺序排列）
    private static final List<PathPermission> PATH_PERMISSIONS = Arrays.asList(
            new PathPermission("/addr/update", "admin_or_user"),
            new PathPermission("/callsignapply/getList", "any"),
            new PathPermission("/card/getList", "any"),
            new PathPermission("/log/getList_user", "user"),
            new PathPermission("/callsignlink/getByUserid", "user"),
            new PathPermission("/callsignapply/add", "user"),
            new PathPermission("/station/", "admin"),
            new PathPermission("/qsl/", "admin"),
            new PathPermission("/device/", "admin"),
            new PathPermission("/freq/", "admin"),
            new PathPermission("/addr/", "admin"),
            new PathPermission("/user/", "admin"),
            new PathPermission("/log/", "admin"),
            new PathPermission("/callsignlink/", "admin"),
            new PathPermission("/callsignapply/", "admin"),
            new PathPermission("/log/getList_admin", "admin"),
            new PathPermission("/log/delete", "admin"),
            new PathPermission("/card/", "admin"),
            new PathPermission("/statistic/getStatisticAdmin","admin"),
            new PathPermission("/statistic/getStatisticMapData","admin"),
            new PathPermission("/statistic/getStatisticDataUser","user")
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        setupCorsHeaders(response);
        if (isOptionsRequest(request, response)) {
            return false;
        }
        if (isPublicPath(request)) {
            return true;
        }
        if (handleSpecialPaths(request, response)) {
            return true;
        }
        return checkPathPermissions(request, response);
    }


    private void setupCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, HEAD, POST, PUT, PATCH, DELETE, OPTIONS");
        response.setHeader("Access-Control-Max-Age", "86400");
        response.setHeader("Access-Control-Allow-Headers", "*");
    }

    private boolean isOptionsRequest(HttpServletRequest request, HttpServletResponse response) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return true;
        }
        return false;
    }

    private boolean isPublicPath(HttpServletRequest request) {
        return PUBLIC_PATHS.stream().anyMatch(path -> request.getRequestURI().contains(path));
    }

    private boolean handleSpecialPaths(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (request.getRequestURI().contains("/addr/getAddr")) {
            return validateUserIdMatch(request, response);
        }
        return false;
    }

    private boolean validateUserIdMatch(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = request.getHeader("token");
        if (!validateToken(token, response)) return false;

        Map<String, String> claims = JwtUtil.parseToken(token);
        String paramUserId = request.getParameter("userId");
        if (!claims.get("userid").equals(paramUserId)) {
            sendError(response, 401, "传递的userid参数与token中的userid不一致");
            return false;
        }
        return true;
    }

    private boolean checkPathPermissions(HttpServletRequest request, HttpServletResponse response) throws IOException {
        for (PathPermission pp : PATH_PERMISSIONS) {
            if (request.getRequestURI().contains(pp.pathFragment)) {
                return checkPermission(pp.requiredRole, request, response);
            }
        }
        sendError(response, 401, "你尚未登录，或者无权限这样做！");
        return false;
    }

    private boolean checkPermission(String requiredRole, HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = request.getHeader("token");
        if (!validateToken(token, response)) return false;

        String groupId = JwtUtil.parseToken(token).get("groupid");
        switch (requiredRole) {
            case "admin":
                return "0".equals(groupId) || sendError(response, 403, "需要管理员权限");
            case "user":
                return "1".equals(groupId) || sendError(response, 403, "需要用户权限");
            case "admin_or_user":
                return ("0".equals(groupId) || "1".equals(groupId)) || sendError(response, 403, "需要管理员或用户权限");
            case "any":
                return true; // 已通过token验证
            default:
                return sendError(response, 403, "无效的权限配置");
        }
    }

    private boolean validateToken(String token, HttpServletResponse response) throws IOException {
        if (token == null || !JwtUtil.verifyToken(token)) {
            sendError(response, 401, "token携带不正确");
            return false;
        }
        return true;
    }

    private boolean sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(String.format("{\"status\":%d,\"msg\":\"%s\"}", status, message));
        return false;
    }

    // ==================== 内部配置类 ====================
    private static class PathPermission {
        final String pathFragment;
        final String requiredRole;

        PathPermission(String pathFragment, String requiredRole) {
            this.pathFragment = pathFragment;
            this.requiredRole = requiredRole;
        }
    }
}
