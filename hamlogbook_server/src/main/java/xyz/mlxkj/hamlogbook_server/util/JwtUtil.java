package xyz.mlxkj.hamlogbook_server.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;


import java.util.HashMap;


public class JwtUtil {
    //签名密钥，请自己创建一个KeyUtil类，实现签名密钥的存储
    private static final String JwtSignature = KeyUtil.getJwtSignature();
    //生成token
    public static String createToken(HashMap<String, String> map) {
        //生成token
        JWTCreator.Builder builder = JWT.create();
        //获取map中的键值对
        map.forEach((k, v) -> {
            builder.withClaim(k, v);
        });
        //根据标准字段生成body
        builder.withClaim("iss","BG2GBQ signed by 刘纪彤");
        builder.withClaim("sub","通联日志管理系统签发token");
        builder.withClaim("aud","通联日志管理系统");
        //默认过期时间为1天
        String token = builder.withExpiresAt(new java.util.Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000))
                .sign(com.auth0.jwt.algorithms.Algorithm.HMAC256(JwtSignature));
        return token;
    }

    //解析token
    public static HashMap<String, String> parseToken(String token) {
       JWT.require(com.auth0.jwt.algorithms.Algorithm.HMAC256(JwtSignature)).build().verify(token);
       HashMap<String,String> map = new HashMap<>();
         //解析token
        JWT.decode(token).getClaims().forEach((k, v) -> {
            map.put(k, v.asString());
        });
        return map;
    }
    //验证token
    public static boolean verifyToken(String token) {
        try {
            JWT.require(com.auth0.jwt.algorithms.Algorithm.HMAC256(JwtSignature)).build().verify(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
