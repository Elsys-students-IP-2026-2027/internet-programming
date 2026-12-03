package org.example.servlet;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
//import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

public class MyFilter implements Filter {
    private static final Logger log = LogManager.getLogger(MyFilter.class);
    @Override
    public void init(FilterConfig filterConfig) {
        log.info("Initializing MyFilter");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        log.info("Request received for URI: {}", httpRequest.getRequestURI());
        httpResponse.setHeader("X-My-Header", "MyFilter");

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        log.info("Destroying MyFilter");
    }
}
