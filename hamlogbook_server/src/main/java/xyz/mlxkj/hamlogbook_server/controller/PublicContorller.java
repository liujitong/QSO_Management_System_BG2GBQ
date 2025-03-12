package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.User;
import xyz.mlxkj.hamlogbook_server.service.IUserService;
import xyz.mlxkj.hamlogbook_server.util.EmailUtil;

import javax.mail.internet.AddressException;
import java.io.UnsupportedEncodingException;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
public class PublicContorller {
    @Autowired
    EmailUtil emailUtil;
    @PostMapping("getAddressEmail")
    public Result getAddressEmail(@RequestParam(value = "email") String email) throws AddressException, UnsupportedEncodingException
    {
            if(emailUtil.sendEmail(email,"My Address/我的通信地址","老朋友你好：\n OM\n 非常感谢你与我通联，我的通信地址如下\n Thank you for your QSO,And This is my address:\n 江西省南昌市东华理工大学广兰校区 330013 BG2GBQ<收> Tel:+8613339484317  "))
            {
                return Result.success("Successfully");
            }
            else return Result.fail("Not Successfully");
        }
}
