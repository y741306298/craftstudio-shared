package com.piliofpala.craftstudio.shared.interfaces.base.handler;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.req.ApiRequest;
import org.aspectj.lang.JoinPoint;

public abstract class RequestValidator {
    public abstract void validateRequestParams(JoinPoint joinPoint);
    protected void doValidateRequestParams(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            // 检查参数是否为ApiRequest类型且需要校验
            if (arg instanceof ApiRequest apiRequest) {
                var validationResult = apiRequest.validate();
                if (!validationResult.isValid()) {
                    var message = validationResult.getValidationMessage();
                    throw new InvalidRequestException(
                        "请求参数错误" + ( "".equals(message) ? "":": "+message )
                    );
                }
            }
        }
    }
}
