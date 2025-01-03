package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.util.JwtUtil;

import java.util.HashMap;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/user")
public class UserController {
    @GetMapping("/getToken")
    public Result getToken() {
        return Result.success(JwtUtil.createToken(new HashMap<String, String>() {{
            put("username", "admin");
            put("group", "0");
        }}));
    }
}
