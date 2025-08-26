package org.agent.aigccore.aop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.agent.aigccore.model.po.OpsLogPO;
import org.agent.aigccore.service.LogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.lang.reflect.Method;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
public class OpLogAspect {

    @Resource
    private LogService logService;

    @Resource
    private ObjectMapper objectMapper;

    @Around("@within(org.springframework.web.bind.annotation.RestController) || @within(org.springframework.stereotype.Service) || @annotation(org.agent.aigccore.aop.OpLog)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Throwable thrown = null;
        Object result = null;
        try {
            result = pjp.proceed();
            return result;
        } catch (Throwable t) {
            thrown = t;
            throw t;
        } finally {
            long duration = System.currentTimeMillis() - start;
            OpsLogPO log = buildLog(pjp, result, thrown, duration);
            logService.offer(log);
        }
    }

    private OpsLogPO buildLog(ProceedingJoinPoint pjp, Object result, Throwable thrown, long duration) {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        Class<?> targetClass = pjp.getTarget().getClass();

        OpLog annOnMethod = AnnotationUtils.findAnnotation(method, OpLog.class);
        OpLog annOnClass = AnnotationUtils.findAnnotation(targetClass, OpLog.class);

        String module = (annOnMethod != null && !annOnMethod.module().isEmpty()) ? annOnMethod.module()
                : (annOnClass != null && !annOnClass.module().isEmpty()) ? annOnClass.module() : targetClass.getSimpleName();
        String action = (annOnMethod != null && !annOnMethod.action().isEmpty()) ? annOnMethod.action()
                : method.getName();
        String level = (annOnMethod != null) ? annOnMethod.level() : (annOnClass != null ? annOnClass.level() : "INFO");

        Map<String, Object> extraMap = new HashMap<>();
        String[] paramNames = signature.getParameterNames();
        Object[] args = pjp.getArgs();
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length && i < args.length; i++) {
                extraMap.put(paramNames[i], args[i]);
            }
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = null;
        if (auth != null && auth.isAuthenticated()) {
            // 默认记录 username，若需要映射为 userId 可在此扩展
            extraMap.put("username", auth.getName());
        }

        String extraString;
        try {
            extraString = objectMapper.writeValueAsString(extraMap);
        } catch (Exception e) {
            extraString = "{}";
        }

        OpsLogPO log = new OpsLogPO();
        log.setTs(OffsetDateTime.now());
        log.setLevel(level);
        log.setApp("aigccore");
        log.setModule(module);
        log.setAction(action);
        log.setUserId(userId);
        log.setRequestId(UUID.randomUUID());
        log.setDurationMs((int) duration);
        log.setSuccess(thrown == null);
        log.setStatusCode(thrown == null ? 200 : 500);
        log.setMessage(thrown == null ? "OK" : thrown.getMessage());
        log.setStack(thrown == null ? null : stackToString(thrown));
        log.setExtra(extraString);
        return log;
    }

    private String stackToString(Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t.toString()).append("\n");
        for (StackTraceElement e : t.getStackTrace()) {
            sb.append("\tat ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }
}


