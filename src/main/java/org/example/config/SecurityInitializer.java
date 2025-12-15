package org.example.config;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

@EnableWebSecurity
public class SecurityInitializer  extends AbstractSecurityWebApplicationInitializer {
    @Override
    protected boolean enableHttpSessionEventPublisher() {
        return true;
    }
}


// Bu class Spring Security’ni ishga tushiradi (filterlarni avtomatik qo‘shadi).
//Session eventlarini yoqadi, shunda Spring Security
//foydalanuvchi login/logouts va sessiya tugashini kuzata oladi.