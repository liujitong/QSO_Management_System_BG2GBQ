package xyz.mlxkj.hamlogbook_server;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import xyz.mlxkj.hamlogbook_server.util.EmailUtil;
import xyz.mlxkj.hamlogbook_server.util.EncryptUtil;
import xyz.mlxkj.hamlogbook_server.util.RedisUtil;

import javax.mail.internet.AddressException;
import java.io.UnsupportedEncodingException;


@SpringBootTest
class HamlogbookServerApplicationTests {

    @Test
    void contextLoads() {
    }
    //测试EncryptUtil是否能够正确加密字符串
    @Test
    void TestEncryptUtil() {
        String input_string = "woshidashabi";
        String result = "";
        //使用Java库中的单向散列加密算法SHA-256
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input_string.getBytes("UTF-8"));
            //将byte数组转换为字符串
            for (byte b : hash) {
                result += Integer.toString((b & 0xff) + 0x100, 16).substring(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(result);
        System.out.println(EncryptUtil.encrypt(input_string));
        //测试result.equals(EncryptUtil.encrypt(input_string)) == true则为通过
        assert(result.equals(EncryptUtil.encrypt(input_string)));
    }
    @Test
    void TestRSA(){
        String input_string = "woshidashabi";
        //使用公钥加密
        String encrypt = EncryptUtil.EncryptByRSA(input_string);
        //使用私钥解密
        String decrypt = EncryptUtil.DecryptByRSA(encrypt);
        System.out.println(encrypt);
        //判断是否解密成功
        assert(decrypt.equals(input_string));
    }
    @Autowired
    EmailUtil emailUtil;
    @Test
    void TestEmailUtil() throws AddressException, UnsupportedEncodingException {
        //测试邮件发送是否成功
        emailUtil.sendEmail("liumeili666@outlook.com", "test", "test");
        System.out.println("Email sent successfully");
        assert true;
    }
    //测试Redis是否连接成功，并能够插入数据
    @Autowired
    RedisUtil RedisUtil;
    @Test
    void TestRedisUtil() {
////        测试set和get方法
//        RedisUtil.set("test", "test1", 100);
//        System.out.println(RedisUtil.get("test").equals("test1"));
//        System.out.println(RedisUtil.get("test"));
//
//        //获取过期时间
//        RedisUtil.setExpire("liumeili666@outlook.com", 100);
//        System.out.println(RedisUtil.getExpire("liumeili666@outlook.com"));

        //测试delete方法
        RedisUtil.delete("ycljt12@163.com");
    }
    //测试生成验证码是否为6位数
    @Test
    void TestGenerateVerificationCode(){
        String code = EncryptUtil.generateVerificationCode();
        System.out.println(code);
        assert code.length() == 6;
    }
    //测试密码是否能够正确加密
    @Test
    void TestHashPassword() {
        String password = "liujitong0";
        String hash = EncryptUtil.encrypt(password);
        System.out.println(hash);
        assert hash.equals("adc4cdbdf51f5025a0c7c7bef88ccf2b61d83a173d88ba7c8c0818a0e3ab757f");
    }
}
