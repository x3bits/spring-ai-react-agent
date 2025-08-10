package com.x3bits.springaireactagent.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import reactor.util.annotation.NonNull;

import java.io.IOException;

/**
 * Web配置类，用于配置静态资源和路由
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 配置静态资源处理
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源路径，确保API路径不受影响
        registry.addResourceHandler("/springAiReactAgent/", "/springAiReactAgent/**")
                .addResourceLocations("classpath:/static/springAiReactAgentUi/")
                .setCachePeriod(3600)
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {

                    @Override
                    protected Resource getResource(@NonNull String resourcePath, @NonNull Resource location) throws IOException {
                        if (resourcePath.equals("/springAiReactAgent/")) {
                            return location.createRelative("index.html");
                        }

                        Resource requestedResource = location.createRelative(resourcePath);
                        if (requestedResource.exists() && requestedResource.isReadable()) {
                            return requestedResource;
                        }

                        String indexPath = resourcePath.endsWith("/") ? resourcePath + "index.html" : resourcePath + "/index.html";
                        Resource indexResource = location.createRelative(indexPath);
                        if (indexResource.exists() && indexResource.isReadable()) {
                            return indexResource;
                        }

                        return null;
                    }
                });
    }

    /**
     * 配置视图控制器，将/springAiReactAgent路径映射到前端主页
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/springAiReactAgent", "/springAiReactAgent/");
    }
}