package org.example.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.support.AbstractDispatcherServletInitializer;
// barcha HTTP so‘rovlarini qabul qilib, tegishli kontrollerlarga yo‘naltiradi DispatcherServlet .
public class ServletDispatcherConfig extends AbstractDispatcherServletInitializer {
    @Override
    protected WebApplicationContext createServletApplicationContext() {
        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
        context.register(WebMvcConfig.class,SecurityConfig.class);
        return context;
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    protected WebApplicationContext createRootApplicationContext() {
        return null;
    }
     @Override
     protected void customizeRegistration(ServletRegistration.Dynamic registration){
       registration.setMultipartConfig(new MultipartConfigElement(
               "C:/JAVA DARSLARI/LESSON/8 Modul Lesson/springmvc_todo/uploads",
               5242880,
               5242880,
               0
       ));
     }
}
