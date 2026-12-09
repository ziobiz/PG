package com.pg.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class KsnetBrowserReturnFilterConfig {

    @Bean
    public FilterRegistrationBean<KsnetBrowserReturnFilter> ksnetBrowserReturnFilterRegistration() {
        FilterRegistrationBean<KsnetBrowserReturnFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new KsnetBrowserReturnFilter());
        bean.addUrlPatterns("/*");
        /* RootRedirectFilter(HIGHEST+10) 보다 먼저 — / → login 가로채기 방지 */
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE + 5);
        return bean;
    }
}
