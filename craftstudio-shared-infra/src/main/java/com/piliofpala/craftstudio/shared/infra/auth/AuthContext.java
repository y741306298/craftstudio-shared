package com.piliofpala.craftstudio.shared.infra.auth;

import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

public class AuthContext {
    public static final String UID_ATTR = "uid";
    public static <ID> void setUid(ID uid){
        RequestAttributes attributes = RequestContextHolder.currentRequestAttributes();
        attributes.setAttribute(UID_ATTR, uid, RequestAttributes.SCOPE_REQUEST);
    }
    public static <ID> ID getUid() {
        RequestAttributes attributes = RequestContextHolder.currentRequestAttributes();
        // 从请求属性中获取
        var uidObj = attributes.getAttribute(UID_ATTR, RequestAttributes.SCOPE_REQUEST);

        if(uidObj == null){
            return null;
        }else {
            return (ID) uidObj;
        }
    }

    public static <T> void setAttr(String key, T value){
        RequestAttributes attributes = RequestContextHolder.currentRequestAttributes();
        attributes.setAttribute(key, value, RequestAttributes.SCOPE_REQUEST);
    }

    public static <T> T getAttr(String key) {
        RequestAttributes attributes = RequestContextHolder.currentRequestAttributes();
        // 从请求属性中获取
        var attr = attributes.getAttribute(key, RequestAttributes.SCOPE_REQUEST);
        if(attr == null){
            return null;
        }else {
            return (T) attr;
        }
    }

    public static <T> T requireAttr(String key, RuntimeException ex) {
        T t = getAttr(key);
        if(t == null){
            throw ex;
        }
        return t;
    }

    public static void clean() {
        // 清理特定属性（可选，Spring 默认会清理整个上下文）
        RequestAttributes attributes = RequestContextHolder.currentRequestAttributes();
        String[] keys = attributes.getAttributeNames(RequestAttributes.SCOPE_REQUEST);
        for(String key:keys){
            attributes.removeAttribute(key, RequestAttributes.SCOPE_REQUEST);
        }
    }
}
