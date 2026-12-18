package org.example.config;

import jakarta.enterprise.inject.spi.CDI;
import org.example.dto.ComparisonReportDetails;
import org.example.dto.ComparisonReportsPage;
import org.example.repository.ComparisonReportCleaner;
import org.example.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;

import java.util.Optional;

@Configuration
@EnableWebMvc
@ComponentScan("org.example.controller")
public class MVCConfig {

    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        var resolver = new SpringResourceTemplateResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }
    @Bean
    public SpringTemplateEngine templateEngine(SpringResourceTemplateResolver resolver) {
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    @Bean
    public ThymeleafViewResolver viewResolver(SpringTemplateEngine engine) {
        var resolver = new ThymeleafViewResolver();
        resolver.setTemplateEngine(engine);
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }
    @Bean
    public SessionService sessionService() {
        return CDI.current().select(SessionService.class).get();
    }

    @Bean
    public CsrfService csrfService() {
        return CDI.current().select(CsrfService.class).get();
    }

    @Bean
    public PublishedAreaCatalog publishedAreaCatalog() {
        AreaVersionService service = CDI.current().select(AreaVersionService.class).get();
        return service::getPublishedAreas;
    }

    @Bean
    public ComparisonReportCreator comparisonReportCreator(){
        ComparisonReportService service = CDI.current().select(ComparisonReportService.class).get();
        return  service::createReport;
    }

    @Bean
    public ComparisonReportCleaner comparisonReportCleaner(){
        ComparisonReportService service = CDI.current().select(ComparisonReportService.class).get();
        return  service::clearReports;
    }

    @Bean
    public ComparisonReportReader comparisonReportReader() {
        ComparisonReportService service = CDI.current().select(ComparisonReportService.class).get();
        return new ComparisonReportReader() {
            @Override
            public ComparisonReportsPage listReports(Long userId) {
                return service.listReports(userId);
            }

            @Override
            public Optional<ComparisonReportDetails> findReport(Long reportId, Long userId) {
                return service.findReport(reportId, userId);
            }
        };
    }
}
