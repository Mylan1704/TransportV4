package com.transport.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ressources statiques du classpath
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCachePeriod(3600);
                
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCachePeriod(3600);
                
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);
                
        // Images statiques du classpath
        registry.addResourceHandler("/static-images/**")
                .addResourceLocations("classpath:/static/images/")
                .setCachePeriod(3600);
                
        // Images uploadées (profiles, conducteurs, etc.)
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/images/")
                .setCachePeriod(0); // Pas de cache pour les uploads
                
        // Images du dossier externe (uploads) - pour compatibilité
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/images/")
                .setCachePeriod(0); // Pas de cache pour les uploads
    }
    
}
