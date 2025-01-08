package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.User;
import xyz.mlxkj.hamlogbook_server.dao.UserMapper;
import xyz.mlxkj.hamlogbook_server.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import xyz.mlxkj.hamlogbook_server.util.*;

import javax.mail.internet.AddressException;
import java.io.UnsupportedEncodingException;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private EmailUtil EmailUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Override
    public Result getEmailCode(String email) {
        //如果在redis中已经存在该邮箱的验证码，则返回错误信息
        if(redisUtil.get(email)!=null){
            return Result.fail("Has_sent");
        }
        //如果User表中已经存在该邮箱，则返回错误信息
        if(userMapper.selectByEmail(email)!=null){
            return Result.fail("Email_registered");
        }
        //调用EntryUtil的方法生成验证码
        String code = EncryptUtil.generateVerificationCode();
        boolean sendEmail = false;
        //发送邮件
        try {
           sendEmail = EmailUtil.sendEmail(email,"注册验证码(Register VerificationCode)","同志你好，欢迎您注册BG2GBQ的通联日志管理系统，您的验证码是:"+code+" 验证码有效时间为5分钟，请尽快使用。" +
                    "如果您没有注册，请忽略此邮件。" +"Dear comrade, welcome to register BG2GBQ's QSO log management system, your verification code is: "+code+" The verification code is valid for 5 minutes, please use it as soon as possible. "
                    +"If you did not register, please ignore this email.");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        } catch (AddressException e) {
            return Result.fail("Send_error");
        }
        if(!sendEmail){
            return Result.fail("Send_error");
        }
        //存入redis数据库中，过期时间为5分钟
        redisUtil.set(email,code,300);
        return Result.success("Send_Successfully");
    }

    @Override
    public Result register(String username,String email, String password, String code, String nickname) {
        //使用私钥解密密码和验证码
        String decryptPassword = EncryptUtil.DecryptByRSA(password);
        String decryptCode = EncryptUtil.DecryptByRSA(code);
        //判断解密后的密码和验证码是否为空
        if(decryptPassword==null||decryptCode==null){
            return Result.fail("Decrypt_error");
        }
        //判断验证码是否正确
        if(!decryptCode.equals(redisUtil.get(email))){
            return Result.fail("VerificationCode_error");
        }
        //判断用户名是否已经存在
        if(userMapper.selectByUsername(username)!=null){
            return Result.fail("Username_registered");
        }
        //判断邮箱是否已经存在
        if(userMapper.selectByEmail(email)!=null){
            return Result.fail("Email_registered");
        }
        //将用户信息存入数据库
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(EncryptUtil.encrypt(decryptPassword));
        user.setNickname(nickname);
        userMapper.insert(user);
        //删除redis中的验证码
        redisUtil.delete(email);
        return Result.success("Register_Successfully");
    }

    @Override
    public Result getPublicKey() {
        return Result.success(KeyUtil.getRsaPublicKey());
    }

    @Override
    public Result login(String username, String password) {
        //使用私钥解密密码
        String decryptPassword = EncryptUtil.DecryptByRSA(password);
        //判断解密后的密码是否为空
        if(decryptPassword==null){
            return Result.fail("Decrypt_error");
        }
        //根据用户名和密码查询用户
        User user = userMapper.selectByUsernameAndPassword(username,EncryptUtil.encrypt(decryptPassword));
        if(user==null){
            return Result.fail("Username_or_password_error");
        }
        //查询到的话封装为JWT返回（不返回密码）
        user.setPassword(null);
        return Result.success(JwtUtil.createToken(user.toHashMap()));
    }

}
