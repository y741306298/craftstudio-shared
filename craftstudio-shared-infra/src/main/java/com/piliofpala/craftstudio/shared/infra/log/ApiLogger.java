package com.piliofpala.craftstudio.shared.infra.log;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartRequest;
import org.springframework.web.servlet.ModelAndView;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
public abstract class ApiLogger {
    private static final Object SKIP_ARGUMENT = new Object();
    private static final int MAX_COLLECTION_LOG_SIZE = 20;

    @Autowired
    ObjectMapper objectMapper;

    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();
        if(attributes!=null){//如果使用者配置的Around范围过大包含了非Controller的类和方法，attributes是可能为空的
            HttpServletRequest request = attributes.getRequest();

            // 记录请求日志
            log.info("======================== Request Start ========================");
            log.info("URL: {}", request.getRequestURL());
            log.info("HTTP Method: {}", request.getMethod());
            log.info("Class Method: {}.{}",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName());
            log.info("IP: {}", request.getRemoteAddr());
            log.info("Request Headers: {}", toJson(getHeaders(request)));
            log.info("Request Args: {}", toJson(compactArgumentsForLog(joinPoint)));
            logExtras();
        }

        // 不论如何，必须执行目标方法
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            log.error("Exception: {}", e.getMessage(), e);
            throw e;
        }

        if(attributes!=null){//继续确定是个api请求才打印执行结果
            // 记录返回日志
            long endTime = System.currentTimeMillis();
            var code = extractResponseCode(result);
            log.info("Response Code: {}", code);
            log.info("Time Cost: {} ms", endTime - startTime);
            log.info("======================== Request End ========================\n");
        }

        return result;
    }

    protected void logExtras(){};

    private Object extractResponseCode(Object result) {
        if (result == null) {
            return null;
        }

        try {
            JsonNode responseNode = result instanceof String
                    ? objectMapper.readTree((String) result)
                    : objectMapper.valueToTree(result);
            JsonNode codeNode = responseNode.get("code");
            if (codeNode == null || codeNode.isNull()) {
                return null;
            }
            if (codeNode.isNumber()) {
                return codeNode.numberValue();
            }
            if (codeNode.isBoolean()) {
                return codeNode.booleanValue();
            }
            return codeNode.asText();
        } catch (Exception e) {
            log.warn("ApiLogger extract response code failed", e);
            return null;
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            log.warn("ApiLogger serialize log data to json failed, fallback to toString", e);
            return value instanceof Object[] ? Arrays.toString((Object[]) value) : String.valueOf(value);
        }
    }

    List<Object> sanitizeArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return List.of();
        }

        List<Object> sanitizedArgs = new ArrayList<>(args.length);
        for (Object arg : args) {
            Object sanitizedArg = sanitizeArgument(arg);
            if (sanitizedArg != SKIP_ARGUMENT) {
                sanitizedArgs.add(sanitizedArg);
            }
        }
        return sanitizedArgs;
    }

    Object compactArgumentsForLog(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return List.of();
        }

        String[] argumentNames = extractArgumentNames(joinPoint);
        boolean canUseNamedArgs = argumentNames.length == args.length;
        List<Object> businessArgs = new ArrayList<>(args.length);
        Map<String, Object> namedBusinessArgs = canUseNamedArgs ? new LinkedHashMap<>() : null;
        List<Object> fallbackArgs = new ArrayList<>(args.length);
        Map<String, Object> namedFallbackArgs = canUseNamedArgs ? new LinkedHashMap<>() : null;
        Object requestArg = null;
        String requestArgName = null;

        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            Object sanitizedArg = sanitizeArgument(arg);
            if (sanitizedArg == SKIP_ARGUMENT) {
                continue;
            }

            String argumentName = canUseNamedArgs ? argumentNames[i] : null;
            if (argumentName == null || argumentName.isBlank()) {
                argumentName = "arg" + i;
            }

            if (isRequestArgument(arg)) {
                if (requestArg == null) {
                    requestArg = sanitizedArg;
                    requestArgName = argumentName;
                }
                continue;
            }

            if (isInfrastructureArgument(arg)) {
                fallbackArgs.add(sanitizedArg);
                if (namedFallbackArgs != null) {
                    namedFallbackArgs.put(argumentName, sanitizedArg);
                }
                continue;
            }

            businessArgs.add(sanitizedArg);
            if (namedBusinessArgs != null) {
                namedBusinessArgs.put(argumentName, sanitizedArg);
            }
        }

        if (!businessArgs.isEmpty()) {
            if (namedBusinessArgs != null && !namedBusinessArgs.isEmpty()) {
                return namedBusinessArgs;
            }
            if (businessArgs.size() == 1) {
                return businessArgs.get(0);
            }
            return businessArgs;
        }

        if (requestArg != null) {
            if (canUseNamedArgs && requestArgName != null) {
                return Map.of(requestArgName, requestArg);
            }
            return requestArg;
        }

        if (namedFallbackArgs != null && !namedFallbackArgs.isEmpty()) {
            return namedFallbackArgs;
        }
        if (fallbackArgs.size() == 1) {
            return fallbackArgs.get(0);
        }
        return fallbackArgs;
    }

    private String[] extractArgumentNames(ProceedingJoinPoint joinPoint) {
        if (!(joinPoint.getSignature() instanceof MethodSignature methodSignature)) {
            return new String[0];
        }
        String[] parameterNames = methodSignature.getParameterNames();
        return parameterNames != null ? parameterNames : new String[0];
    }

    private boolean isRequestArgument(Object arg) {
        return arg instanceof ServletRequest;
    }

    private Object sanitizeArgument(Object arg) {
        if (arg == null) {
            return SKIP_ARGUMENT;
        }
        if (arg instanceof HttpServletRequest request) {
            return extractHttpServletRequestArgs(request);
        }
        if (arg instanceof HttpServletResponse response) {
            return SKIP_ARGUMENT;
        }
        if (arg instanceof ServletRequest request) {
            return extractServletRequestArgs(request);
        }
        if (arg instanceof ServletResponse response) {
            return SKIP_ARGUMENT;
        }
        if (arg instanceof MultipartFile file) {
            return summarizeMultipartFile(file);
        }
        if (arg instanceof Part part) {
            return summarizePart(part);
        }
        if (arg instanceof byte[] bytes) {
            return summarizeByteArray(bytes);
        }
        if (arg instanceof Optional<?> optional) {
            return optional.map(this::sanitizeArgument).orElse(SKIP_ARGUMENT);
        }
        if (arg instanceof CharSequence sequence) {
            return sequence.toString();
        }
        if (arg instanceof Number || arg instanceof Boolean || arg instanceof Enum<?>) {
            return arg;
        }
        if (arg instanceof InputStream inputStream) {
            return summarizeStream(inputStream, InputStream.class.getSimpleName());
        }
        if (arg instanceof OutputStream outputStream) {
            return summarizeStream(outputStream, OutputStream.class.getSimpleName());
        }
        if (isInfrastructureArgument(arg)) {
            return summarizeInfrastructureArgument(arg);
        }
        if (arg instanceof Object[] array) {
            return sanitizeArguments(array);
        }
        if (arg instanceof Collection<?> collection) {
            List<Object> sanitizedItems = new ArrayList<>(collection.size());
            int index = 0;
            for (Object item : collection) {
                if (index >= MAX_COLLECTION_LOG_SIZE) {
                    sanitizedItems.add(Map.of("type", collection.getClass().getSimpleName(), "truncated", true, "size", collection.size()));
                    break;
                }
                Object sanitizedItem = sanitizeArgument(item);
                if (sanitizedItem != SKIP_ARGUMENT) {
                    sanitizedItems.add(sanitizedItem);
                }
                index++;
            }
            return sanitizedItems;
        }
        if (arg instanceof Map<?, ?> map) {
            Map<String, Object> sanitizedMap = new LinkedHashMap<>();
            map.forEach((key, value) -> {
                Object sanitizedValue = sanitizeArgument(value);
                if (sanitizedValue != SKIP_ARGUMENT) {
                    sanitizedMap.put(String.valueOf(key), sanitizedValue);
                }
            });
            return sanitizedMap;
        }
        return summarizeObject(arg);
    }

    private boolean isInfrastructureArgument(Object arg) {
        return arg instanceof BindingResult
                || arg instanceof ModelAndView
                || arg instanceof MultipartRequest
                || arg instanceof org.springframework.core.MethodParameter
                || isFrameworkInfrastructureClass(arg.getClass());
    }

    private boolean isFrameworkInfrastructureClass(Class<?> clazz) {
        String className = clazz.getName();
        return className.startsWith("org.springframework.web.method.")
                || className.startsWith("org.springframework.web.servlet.mvc.method.")
                || className.startsWith("org.springframework.validation.")
                || className.startsWith("org.springframework.ui.");
    }

    private Map<String, Object> summarizeInfrastructureArgument(Object arg) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", arg.getClass().getSimpleName());
        summary.put("implementation", arg.getClass().getName());
        return summary;
    }

    private Object extractHttpServletRequestArgs(HttpServletRequest request) {
        Map<String, Object> requestParameters = extractSafeRequestParameters(request);
        if (!requestParameters.isEmpty()) {
            return requestParameters;
        }
        return summarizeHttpServletRequest(request);
    }

    private Object extractServletRequestArgs(ServletRequest request) {
        return summarizeServletRequest(request);
    }

    private Map<String, Object> extractSafeRequestParameters(HttpServletRequest request) {
        Map<String, Object> queryParameters = extractQueryParameters(request.getQueryString());
        if (!queryParameters.isEmpty()) {
            return queryParameters;
        }

        if (allowsSafeParameterMapAccess(request.getMethod())) {
            return extractRequestParameters(request);
        }

        return Map.of();
    }

    private boolean allowsSafeParameterMapAccess(String method) {
        if (method == null) {
            return false;
        }
        return "GET".equalsIgnoreCase(method)
                || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method);
    }

    private Map<String, Object> extractQueryParameters(String queryString) {
        if (queryString == null || queryString.isBlank()) {
            return Map.of();
        }

        Map<String, List<String>> groupedParameters = new LinkedHashMap<>();
        for (String pair : queryString.split("&")) {
            if (pair == null || pair.isEmpty()) {
                continue;
            }

            int separatorIndex = pair.indexOf('=');
            String rawKey = separatorIndex >= 0 ? pair.substring(0, separatorIndex) : pair;
            String rawValue = separatorIndex >= 0 ? pair.substring(separatorIndex + 1) : "";

            String key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
            String value = URLDecoder.decode(rawValue, StandardCharsets.UTF_8);
            groupedParameters.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
        }

        Map<String, Object> parameters = new LinkedHashMap<>();
        groupedParameters.forEach((key, values) -> {
            if (values.isEmpty()) {
                parameters.put(key, null);
                return;
            }
            if (values.size() == 1) {
                parameters.put(key, values.get(0));
                return;
            }
            parameters.put(key, values);
        });
        return parameters;
    }

    private Map<String, Object> extractRequestParameters(ServletRequest request) {
        Map<String, Object> requestParameters = new LinkedHashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values == null || values.length == 0) {
                requestParameters.put(key, null);
                return;
            }
            if (values.length == 1) {
                requestParameters.put(key, values[0]);
                return;
            }
            requestParameters.put(key, Arrays.asList(values));
        });
        return requestParameters;
    }

    private Map<String, Object> summarizeHttpServletRequest(HttpServletRequest request) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", HttpServletRequest.class.getSimpleName());
        summary.put("implementation", request.getClass().getName());
        summary.put("method", request.getMethod());
        summary.put("uri", request.getRequestURI());
        if (request.getQueryString() != null) {
            summary.put("queryString", request.getQueryString());
        }
        if (request.getContentType() != null) {
            summary.put("contentType", request.getContentType());
        }
        return summary;
    }

    private Map<String, Object> summarizeServletRequest(ServletRequest request) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", ServletRequest.class.getSimpleName());
        summary.put("implementation", request.getClass().getName());
        if (request.getContentType() != null) {
            summary.put("contentType", request.getContentType());
        }
        return summary;
    }

    private Map<String, Object> summarizeMultipartFile(MultipartFile file) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", MultipartFile.class.getSimpleName());
        summary.put("name", file.getName());
        summary.put("originalFilename", file.getOriginalFilename());
        summary.put("contentType", file.getContentType());
        summary.put("size", file.getSize());
        return summary;
    }

    private Map<String, Object> summarizePart(Part part) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", Part.class.getSimpleName());
        summary.put("name", part.getName());
        summary.put("submittedFileName", part.getSubmittedFileName());
        summary.put("size", part.getSize());
        summary.put("contentType", part.getContentType());
        return summary;
    }

    private Map<String, Object> summarizeByteArray(byte[] bytes) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", "byte[]");
        summary.put("length", bytes.length);
        return summary;
    }

    private Map<String, Object> summarizeStream(Object stream, String type) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("type", type);
        summary.put("implementation", stream.getClass().getName());
        return summary;
    }

    private Object summarizeObject(Object arg) {
        try {
            return objectMapper.valueToTree(arg);
        } catch (Exception e) {
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("type", arg.getClass().getSimpleName());
            summary.put("implementation", arg.getClass().getName());
            summary.put("value", safeToString(arg));
            return summary;
        }
    }

    private String safeToString(Object arg) {
        try {
            return String.valueOf(arg);
        } catch (Exception e) {
            return "<unavailable>";
        }
    }

    private Map<String, List<String>> getHeaders(HttpServletRequest request) {
        Map<String, List<String>> headers = new LinkedHashMap<>();
        Collections.list(request.getHeaderNames())
                .forEach(headerName -> headers.put(headerName, Collections.list(request.getHeaders(headerName))));
        return headers;
    }
}
