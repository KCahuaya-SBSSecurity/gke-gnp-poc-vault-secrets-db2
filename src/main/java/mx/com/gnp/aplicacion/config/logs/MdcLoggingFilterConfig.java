package mx.com.gnp.aplicacion.config.logs;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The type Config slf 4 j mdc filter.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "config.slf4jfilter")
public class MdcLoggingFilterConfig {

    /**
     * The constant DEFAULT_RESPONSE_TOKEN_HEADER.
     */
    public static final String DEFAULT_RESPONSE_TOKEN_HEADER = "Response_Token";

    /**
     * The constant DEFAULT_MDC_UUID_TOKEN_KEY.
     */
    public static final String DEFAULT_MDC_UUID_TOKEN_KEY = "Slf4jMDCFilter.UUID";

    /**
     * The constant DEFAULT_MDC_CLIENT_IP_KEY.
     */
    public static final String DEFAULT_MDC_CLIENT_IP_KEY = "Slf4jMDCFilter.ClientIP";

    /**
     * The Response header.
     */
    private String responseHeader = DEFAULT_RESPONSE_TOKEN_HEADER;

    /**
     * The Mdc token key.
     */
    private String mdcTokenKey = DEFAULT_MDC_UUID_TOKEN_KEY;

    /**
     * The Mdc client ip key.
     */
    private String mdcClientIpKey = DEFAULT_MDC_CLIENT_IP_KEY;

    /**
     * The Request header.
     */
    private String requestHeader = null;

    /**
     * Servlet registration bean filter registration bean.
     *
     * @return the filter registration bean
     */
    @Bean
    public FilterRegistrationBean<RequestTracingFilter> servletRegistrationBean() {

        FilterRegistrationBean<RequestTracingFilter> registrationBean = new FilterRegistrationBean<>();
        RequestTracingFilter log4jMDCFilterFilter = new RequestTracingFilter(responseHeader, mdcTokenKey, mdcClientIpKey, requestHeader);

        registrationBean.setFilter(log4jMDCFilterFilter);
        registrationBean.setOrder(2);

        return registrationBean;
    }

}
