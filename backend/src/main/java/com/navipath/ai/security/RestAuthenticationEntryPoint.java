package com.navipath.ai.security;

import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.common.exception.ProblemDetailResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper;

    public RestAuthenticationEntryPoint() {
        this.jsonMapper = JsonMapper.shared();
    }

    @Autowired
    public RestAuthenticationEntryPoint(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException, ServletException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/problem+json");

        ProblemDetailResponse problem = new ProblemDetailResponse(
                "about:blank",
                "Unauthorized",
                HttpStatus.UNAUTHORIZED.value(),
                "Full authentication is required to access this resource.",
                request.getRequestURI(),
                "UNAUTHORIZED",
                RequestIdFilter.getCurrentRequestId(),
                null
        );

        jsonMapper.writeValue(response.getOutputStream(), problem);
    }
}
