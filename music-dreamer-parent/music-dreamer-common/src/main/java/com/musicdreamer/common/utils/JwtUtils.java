package com.musicdreamer.common.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * JWT工具类
 * 用于生成和验证JWT令牌
 */
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    // JWT密钥（实际项目中应从配置文件读取）
    private static final String SECRET_KEY = "MusicDreamer@2024#SecretKey"; // 密钥

    // 令牌过期时间（7天）
    private static final long EXPIRATION_TIME = TimeUnit.DAYS.toMillis(7);

    // 发行人
    private static final String ISSUER = "MusicDreamer"; 

    /**
     * 生成JWT令牌
     * @param userId 用户ID
     * @param username 用户名
     * @return JWT令牌
     */
    public static String generateToken(Long userId, String username) {
        try {
            // 设置JWT的过期时间
            Date expirationDate = new Date(System.currentTimeMillis() + EXPIRATION_TIME);

            // 创建算法对象
            Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);

            // 构建JWT令牌
            return JWT.create()
                    .withIssuer(ISSUER) // 设置发行人
                    .withSubject("User Authentication") // 设置主题
                    .withClaim("userId", userId) // 设置用户ID
                    .withClaim("username", username) // 设置用户名
                    .withIssuedAt(new Date()) // 设置签发时间
                    .withExpiresAt(expirationDate) // 设置过期时间
                    .sign(algorithm); // 签名
        } catch (JWTCreationException exception) {
            logger.error("生成JWT令牌失败", exception);
            throw new RuntimeException("生成认证令牌失败");
        }
    }

    /**
     * 验证JWT令牌
     * @param token JWT令牌
     * @return 是否有效
     */
    public static boolean verifyToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build();
            verifier.verify(token);
            return true;
        } catch (JWTVerificationException exception) {
            logger.error("验证JWT令牌失败", exception);
            return false;
        }
    }

    /**
     * 从JWT令牌中获取用户ID
     * @param token JWT令牌
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            Claim userIdClaim = jwt.getClaim("userId");
            return userIdClaim.asLong();
        } catch (Exception exception) {
            logger.error("从JWT令牌中获取用户ID失败", exception);
            return null;
        }
    }

    /**
     * 从JWT令牌中获取用户名
     * @param token JWT令牌
     * @return 用户名
     */
    public static String getUsernameFromToken(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            Claim usernameClaim = jwt.getClaim("username");
            return usernameClaim.asString();
        } catch (Exception exception) {
            logger.error("从JWT令牌中获取用户名失败", exception);
            return null;
        }
    }

    /**
     * 从JWT令牌中获取所有声明
     * @param token JWT令牌
     * @return 声明Map
     */
    public static Map<String, Object> getAllClaimsFromToken(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            Map<String, Claim> claims = jwt.getClaims();
            Map<String, Object> result = new HashMap<>();
            for (Map.Entry<String, Claim> entry : claims.entrySet()) {
                result.put(entry.getKey(), entry.getValue().as(Object.class));
            }
            return result;
        } catch (Exception exception) {
            logger.error("从JWT令牌中获取声明失败", exception);
            return new HashMap<>();
        }
    }

    /**
     * 检查令牌是否已过期
     * @param token JWT令牌
     * @return 是否过期
     */
    public static boolean isTokenExpired(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            Date expiration = jwt.getExpiresAt();
            return expiration.before(new Date());
        } catch (Exception exception) {
            logger.error("检查JWT令牌是否过期失败", exception);
            return true;
        }
    }

    /**
     * 刷新JWT令牌
     * @param token 旧的JWT令牌
     * @return 新的JWT令牌
     */
    public static String refreshToken(String token) {
        try {
            if (!verifyToken(token) || isTokenExpired(token)) {
                throw new RuntimeException("令牌无效或已过期，无法刷新");
            }
            Long userId = getUserIdFromToken(token);
            String username = getUsernameFromToken(token);
            return generateToken(userId, username);
        } catch (Exception exception) {
            logger.error("刷新JWT令牌失败", exception);
            throw new RuntimeException("刷新认证令牌失败");
        }
    }
}