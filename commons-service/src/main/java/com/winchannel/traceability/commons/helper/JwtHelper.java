package com.winchannel.traceability.commons.helper;

import com.winchannel.traceability.commons.domain.user.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/4/2717:30
 */
public class JwtHelper {

    //用于签名的私钥
    private static final String PRIVATE_KEY = "com.winchannel";
    //签发者
    private static final String ISS = "winchannel";

    //过期时间12小时
    public static final long EXPIRATION_ONE_HOUR = 60*60*12;


    /**
     * 生成Token
     * @param user
     * @return
     */
    public static String createToken(User user){

        //Jwt头
        Map<String,Object> header = new HashMap<>();
        header.put("typ","JWT");
        header.put("alg","HS256");
        Map<String,Object> claims = new HashMap<>();
        //自定义有效载荷部分
        claims.put("id",user.getId());
        claims.put("mobile",user.getMobile());

        return Jwts.builder()
                //发证人
                .setIssuer(ISS)
                //Jwt头
                .setHeader(header)
                //有效载荷
                .setClaims(claims)
                //设定签发时间
                .setIssuedAt(new Date())
                //设定过期时间
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_ONE_HOUR))
                //使用HS256算法签名，PRIVATE_KEY为签名密钥
                .signWith(SignatureAlgorithm.HS256,PRIVATE_KEY)
                .compact();
    }

    /**
     * 验证Token，返回数据只有id和mobile的User对象
     * @param token
     * @return
     */
    public static User checkToken(String token){
        //解析token后，从有效载荷取出值
        Integer id = Integer.parseInt((String) getClaimsFromToken(token).get("id"));
        String mobile = (String) getClaimsFromToken(token).get("mobile");
        //封装为User对象
        User user = new User();
        user.setId(id);
        user.setMobile(mobile);
        return user;
    }

    /**
     * 获取有效载荷
     * @param token
     * @return
     */
    public static Claims getClaimsFromToken(String token){
        Claims claims = null;
        try {
            claims = Jwts.parser()
                    //设定解密私钥
                    .setSigningKey(PRIVATE_KEY)
                    //传入Token
                    .parseClaimsJws(token)
                    //获取载荷类
                    .getBody();
        }catch (Exception e){
            return null;
        }
        return claims;
    }

}
