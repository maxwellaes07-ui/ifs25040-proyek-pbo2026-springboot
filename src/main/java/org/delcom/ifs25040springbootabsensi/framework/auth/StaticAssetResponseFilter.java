package org.delcom.ifs25040springbootabsensi.framework.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class StaticAssetResponseFilter extends OncePerRequestFilter {
    private static final String IMMUTABLE_CACHE_CONTROL = "public, max-age=31536000, immutable";
    private static final String CACHE_CONTROL_HEADER = "Cache-Control";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestUri = request.getRequestURI();
        if (requestUri.endsWith("/robots.txt")) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            response.setHeader(CACHE_CONTROL_HEADER, "public, max-age=3600");
            response.getWriter().write("User-agent: *\nDisallow: /\n");
            return;
        }

        if (requestUri.contains("/VAADIN/build/")) {
            HttpServletResponse cacheResponse = new ImmutableCacheControlResponse(response);
            cacheResponse.setHeader(CACHE_CONTROL_HEADER, IMMUTABLE_CACHE_CONTROL);
            filterChain.doFilter(request, cacheResponse);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static final class ImmutableCacheControlResponse extends HttpServletResponseWrapper {
        private ImmutableCacheControlResponse(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setHeader(String name, String value) {
            if (CACHE_CONTROL_HEADER.equalsIgnoreCase(name)) {
                super.setHeader(name, IMMUTABLE_CACHE_CONTROL);
                return;
            }
            super.setHeader(name, value);
        }

        @Override
        public void addHeader(String name, String value) {
            if (CACHE_CONTROL_HEADER.equalsIgnoreCase(name)) {
                super.setHeader(name, IMMUTABLE_CACHE_CONTROL);
                return;
            }
            super.addHeader(name, value);
        }
    }
}
