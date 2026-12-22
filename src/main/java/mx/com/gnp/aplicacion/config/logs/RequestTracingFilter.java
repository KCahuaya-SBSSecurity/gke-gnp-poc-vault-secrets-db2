package mx.com.gnp.aplicacion.config.logs;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;


/**
 * The type Slf 4 j mdc filter.
 */
public class RequestTracingFilter extends OncePerRequestFilter {

    /**
     * The Response header.
     */
    private final String responseHeader;

    /**
     * The Mdc token key.
     */
    private final String mdcTokenKey;

    /**
     * The Mdc client ip key.
     */
    private final String mdcClientIpKey;

    /**
     * The Request header.
     */
    private final String requestHeader;

    /**
     * Instantiates a new Slf 4 j mdc filter.
     */
    public RequestTracingFilter() {
        responseHeader = MdcLoggingFilterConfig.DEFAULT_RESPONSE_TOKEN_HEADER;
        mdcTokenKey = MdcLoggingFilterConfig.DEFAULT_MDC_UUID_TOKEN_KEY;
        mdcClientIpKey = MdcLoggingFilterConfig.DEFAULT_MDC_CLIENT_IP_KEY;
        requestHeader = null;
    }

    /**
     * Instantiates a new Slf 4 j mdc filter.
     *
     * @param responseHeader the response header
     * @param mdcTokenKey    the mdc token key
     * @param mdcClientIPKey the mdc client ip key
     * @param requestHeader  the request header
     */
    public RequestTracingFilter(final String responseHeader, final String mdcTokenKey, final String mdcClientIPKey,
                                final String requestHeader) {

        this.responseHeader = responseHeader;
        this.mdcTokenKey = mdcTokenKey;
        this.mdcClientIpKey = mdcClientIPKey;
        this.requestHeader = requestHeader;
    }


    /**
     * Extract token string.
     *
     * @param httpServletRequest the http servlet request
     * @return the string
     */
    private String extractToken(final HttpServletRequest httpServletRequest) {

        final String token;

        if (StringUtils.hasText(requestHeader) && StringUtils.hasText(httpServletRequest.getHeader(requestHeader))) {

            token = httpServletRequest.getHeader(requestHeader);
        } else {
            token = "DC" + UUID.randomUUID().toString().toUpperCase().replace("-", "");
        }

        return token;
    }

    /**
     * Extract client ip string.
     *
     * @param httpServletRequest the http servlet request
     * @return the string
     */
    private static String extractClientIP(final HttpServletRequest httpServletRequest) {

        final String clientIP;

        if (httpServletRequest.getHeader("X-Forwarded-For") != null) {

            clientIP = httpServletRequest.getHeader("X-Forwarded-For").split(",")[0];
        } else {

            clientIP = httpServletRequest.getRemoteAddr();
        }

        return clientIP;
    }

    /**
     * Is async dispatch boolean.
     *
     * @param httpServletRequest the http servlet request
     * @return the boolean
     */
    @Override
    protected boolean isAsyncDispatch(final HttpServletRequest httpServletRequest) {
        return false;
    }

    /**
     * Should not filter error dispatch boolean.
     *
     * @return the boolean
     */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    /**
     * Do filter internal.
     *
     * @param httpServletRequest  the http servlet request
     * @param httpServletResponse the http servlet response
     * @param filterChain         the filter chain
     * @throws ServletException the servlet exception
     * @throws IOException      the io exception
     */
    @Override
    protected void doFilterInternal(final HttpServletRequest httpServletRequest,
                                    final HttpServletResponse httpServletResponse,
                                    final FilterChain filterChain) throws ServletException, IOException {

        try {

            final String token = extractToken(httpServletRequest);
            final String clientIP = extractClientIP(httpServletRequest);

            MDC.put(mdcClientIpKey, clientIP);
            MDC.put(mdcTokenKey, token);

            if (StringUtils.hasText(responseHeader)) {
                httpServletResponse.addHeader(responseHeader, token);
            }

            filterChain.doFilter(httpServletRequest, httpServletResponse);
        } finally {

            MDC.remove(mdcTokenKey);
            MDC.remove(mdcClientIpKey);
        }
    }
}
