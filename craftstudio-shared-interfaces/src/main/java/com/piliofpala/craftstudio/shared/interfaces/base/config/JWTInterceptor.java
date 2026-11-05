package com.piliofpala.craftstudio.shared.interfaces.base.config;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.piliofpala.craftstudio.shared.infra.auth.AuthContext;
import com.piliofpala.craftstudio.shared.infra.auth.jwt.JWTUtil;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.ObjectMapper;

@Slf4j
public class JWTInterceptor implements HandlerInterceptor {
    public String accessSecret = "arOhcc^V1&&LNcs@j^g!dM!&";
    public String refreshSecret = "2o7gItbIkSXd6gvij3q%F%5a";

    public JWTInterceptor() {
    }

    public JWTInterceptor(String accessSecret, String refreshSecret) {
        this.accessSecret = accessSecret;
        this.refreshSecret = refreshSecret;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setCharacterEncoding("UTF-8");
        String token = request.getHeader("accessToken");
        if(token == null || token.isEmpty()){
            response.setContentType("application/json");
            response.getWriter().println(
                    failInfo(ApiResponse.RepStatusCode.badParams,"请先登录后再操作!")
            );
            return false;
        }
        try{
            DecodedJWT decodedJWT = JWTUtil.verifyToken(token, accessSecret);
            decodedJWT.getClaims().forEach((key, value) -> {
                AuthContext.setAttr(key, value.as(Object.class));
            });

            if(AuthContext.getUid() == null){
                response.setContentType("application/json");
                response.getWriter().println(
                        failInfo(ApiResponse.RepStatusCode.badParams,"无效的登录信息!")
                );
                return false;
            }
            return true;

        }catch (TokenExpiredException tokenExpiredException){
            response.setContentType("application/json");
            response.getWriter().println(failInfo(
                    ApiResponse.RepStatusCode.loginExpired,"登录超时"
            ));
            return false;
        }catch (SignatureVerificationException | AlgorithmMismatchException |
                JWTDecodeException e ){
            response.setContentType("application/json");
            response.getWriter().println(failInfo(
                    ApiResponse.RepStatusCode.unAuth,"无效的登录信息"
            ));

        } catch (Exception e){
            log.error(e.getMessage());
            response.setContentType("application/json");
            response.getWriter().println(failInfo(
                    ApiResponse.RepStatusCode.serviceError,"登录信息校验异常"
            ));
        }
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clean();
    }

    private String failInfo(int errorCode, String message) {
        var response = ApiResponse.fail(errorCode,message);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(response);
    }
}
