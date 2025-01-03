package xyz.mlxkj.hamlogbook_server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import xyz.mlxkj.hamlogbook_server.util.EncryptUtil;
import xyz.mlxkj.hamlogbook_server.util.KeyUtil;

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
}
