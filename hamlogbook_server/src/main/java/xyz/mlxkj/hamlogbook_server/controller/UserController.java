package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.User;
import xyz.mlxkj.hamlogbook_server.service.IUserService;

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
    @Autowired
    private IUserService userService;
    //获取RSA公钥
    @GetMapping("/getPublicKey")
    public Result getPublicKey(){
        return userService.getPublicKey();
    }
    //获取邮箱验证码
    @PostMapping("/getEmailCode")
    public Result getEmailCode(@RequestParam("email") String email){
        System.out.println(email);
        return userService.getEmailCode(email);
    }
    //注册
    @PostMapping("/register")
    public Result register(@RequestParam("username") String username, @RequestParam("email") String email, @RequestParam("password") String password, @RequestParam("code") String code, @RequestParam("nickname") String nickname) {
        return userService.register(username, email, password, code, nickname);
    }
    //登录
    @PostMapping("/login")
    public Result login(@RequestParam("username") String username, @RequestParam("password") String password){
        return userService.login(username, password);
    }

    //getList
    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "userId", required = false) String userId){
        return userService.getList(currentPage, pageSize, userId);
    }
    //修改用户信息
    @PostMapping("/update")
    public Result update(@RequestBody User user){
        return userService.update(user);
    }
    //删除用户
    @PostMapping("/delete")
    public Result delete(@RequestParam("userId") String userId){
        return userService.removeById(userId) ? Result.success("删除成功") : Result.fail("删除失败");
    }
    //添加用户
    @PostMapping("/add")
    public Result add(@RequestBody User user){
        return userService.add(user);
    }
    //getAlluser(只返回userid和nickname)
    @GetMapping("/getAllUser")
    public Result getAllUser(){
        return userService.getAllUser();
    }
    //获取groupid为1的普通用户
    @GetMapping("/getNormalUser")
    public Result getNormalUser(){
        return userService.getNormalUser();
    }

}
