package com.piliofpala.craftstudio.shared.infra.auth.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;

import java.util.Date;
import java.util.Map;

public class JWTUtil {
    public static final String accessSecret = "arOhcc^V1&&LNcs@j^g!dM!&";
    public static final String refreshSecret = "2o7gItbIkSXd6gvij3q%F%5a";

    public static String getToken(Map<String, ?> payload, String secret, Date expiresAt){
        JWTCreator.Builder builder = JWT.create();
        builder.withPayload(payload);
        return builder.withExpiresAt(expiresAt)
                .sign(Algorithm.HMAC256(secret));
    }

    public static DecodedJWT verifyToken(String token, String secret){
        JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(secret)).build();
        return jwtVerifier.verify(token);
    }
}
