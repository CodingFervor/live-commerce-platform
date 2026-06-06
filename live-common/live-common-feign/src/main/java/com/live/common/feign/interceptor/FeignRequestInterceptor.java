package com.live.common.feign.interceptor;

import com.live.common.security.util.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;

@Component
public class FeignRequestInterceptor implements RequestInterceptor {

    private static final String USER_ID_HEADER = "X-User-Id";

    @Override
    public void apply(RequestTemplate template) {
        // 传递当前用户ID
        Long userId = UserContext.getUserId();
        if (userId != null) {
            template.header(USER_ID_HEADER, String.valueOf(userId));
        }

        // 传递原始请求头
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                if (headerName.equalsIgnoreCase("authorization")
                        || headerName.equalsIgnoreCase("content-type")
                        || headerName.startsWith("x-")) {
                    template.header(headerName, request.getHeader(headerName));
                }
            }
        }
    }
}
