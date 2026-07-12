package com.privateer.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TrailingSlashFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String uri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath(); // e.g. "/api"

        if (uri.endsWith("/") && uri.length() > contextPath.length() + 1) {
            String newUri = uri.substring(0, uri.length() - 1);
            String dispatchPath = newUri.startsWith(contextPath)
                    ? newUri.substring(contextPath.length())
                    : newUri;
            httpRequest.getRequestDispatcher(dispatchPath).forward(request, response);
            return;
        }

        chain.doFilter(request, response);
    }
}
