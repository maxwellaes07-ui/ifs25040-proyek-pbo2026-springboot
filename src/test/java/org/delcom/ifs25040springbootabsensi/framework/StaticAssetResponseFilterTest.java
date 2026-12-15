package org.delcom.ifs25040springbootabsensi.framework;

import jakarta.servlet.http.HttpServletResponse;
import org.delcom.ifs25040springbootabsensi.framework.auth.StaticAssetResponseFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StaticAssetResponseFilterTest {

    private final StaticAssetResponseFilter filter = new StaticAssetResponseFilter();

    @Test
    void servesValidRobotsTxtInsteadOfVaadinFallback() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/robots.txt");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
            throw new AssertionError("robots.txt must be handled directly");
        });

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertEquals("text/plain;charset=UTF-8", response.getContentType());
        assertEquals("User-agent: *\nDisallow: /\n", response.getContentAsString());
    }

    @Test
    void keepsLongCachePolicyForFingerprintHashedVaadinAssets() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(
                "GET", "/VAADIN/build/generated-flow-imports-hashed.js");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) ->
                ((HttpServletResponse) res).setHeader("Cache-Control", "max-age=3600"));

        assertEquals("public, max-age=31536000, immutable", response.getHeader("Cache-Control"));
    }
}
