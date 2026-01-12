package org.agent.aigccore.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.agent.aigccore.model.po.UserInfoPO;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

import jakarta.annotation.PostConstruct;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {
    
    @Resource
    private PasswordEncoder passwordEncoder;
    
    private static PasswordEncoder staticPasswordEncoder;
    
    @PostConstruct
    public void init() {
        staticPasswordEncoder = passwordEncoder;
    }
    
    // 令牌有效期 24小时
    private static final long JWT_TOKEN_VALIDITY = 24 * 60 * 60;
    
    // 密钥
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS512);
    
    // 从令牌中获取用户名
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    // 从令牌中获取过期时间
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }
    
    // 从令牌中获取声明
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    // 解析令牌
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(SECRET_KEY).build().parseClaimsJws(token).getBody();
    }
    
    // 检查令牌是否过期
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
    
    // 生成令牌
    public String generateToken(UserInfoPO userInfoPO) {
        Map<String, Object> claims = new HashMap<>();
        return doGenerateToken(claims, userInfoPO.getUsername());
    }
    
    // 创建令牌
    private String doGenerateToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY * 1000))
                .signWith(SECRET_KEY)
                .compact();
    }
    
    // 验证令牌
    public Boolean validateToken(String token, UserInfoPO userInfoPO) {
        final String username = getUsernameFromToken(token);
        return (username.equals(userInfoPO.getUsername()) && !isTokenExpired(token));
    }
    
    // 验证密码
    public static boolean verifyPassword(String rawPassword, String encodedPassword) {
        return staticPasswordEncoder.matches(rawPassword, encodedPassword);
    }
}