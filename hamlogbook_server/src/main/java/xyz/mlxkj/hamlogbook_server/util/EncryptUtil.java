package xyz.mlxkj.hamlogbook_server.util;

import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;

import java.nio.charset.Charset;

public class EncryptUtil {
    //实现SHA-256加密算法
    public static String encrypt(String input_string){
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
        return result;
    }
    //基于RSA算法的加密（公钥加密，私钥解密），使用hutool工具包
    public static String EncryptByRSA(String input_string){
        //获取公钥
        String publicKey = KeyUtil.getRsaPublicKey();
        //使用公钥加密
        RSA rsa= new RSA(null,publicKey);
        return rsa.encryptBase64(input_string,Charset.forName("UTF-8"), KeyType.PublicKey);
    }
    //基于RSA算法的解密（公钥加密，私钥解密），使用hutool工具包
    public static String DecryptByRSA(String input_string){
        //获取私钥
        String privateKey = KeyUtil.getRsaPrivateKey();
        //使用私钥解密
        RSA rsa= new RSA(privateKey,null);
        return rsa.decryptStr(input_string, KeyType.PrivateKey, Charset.forName("UTF-8"));
    }
    //生成随机的6位数验证码
    public static String generateVerificationCode(){
        return String.valueOf((int)((Math.random()*9+1)*100000));
    }
}
