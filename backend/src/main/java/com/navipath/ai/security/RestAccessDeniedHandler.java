package com.navipath.ai.security;

import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.common.exception.ProblemDetailResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    public RestAccessDeniedHandler() {
        this.jsonMapper = JsonMapper.shared();
    }

    @Autowired
    public RestAccessDeniedHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException, ServletException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/problem+json");

        ProblemDetailResponse problem = new ProblemDetailResponse(
                "about:blank",
                "Forbidden",
                HttpStatus.FORBIDDEN.value(),
                "Access is denied or CSRF validation failed.",
                request.getRequestURI(),
                "FORBIDDEN",
                RequestIdFilter.getCurrentRequestId(),
                null
        );

        jsonMapper.writeValue(response.getOutputStream(), problem);
    }
}
