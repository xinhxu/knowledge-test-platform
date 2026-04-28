package com.knowledgeplatform.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * <p>
 * Swagger/OpenAPI 配置类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "知识测试平台 API",
        description = "知识付费答题平台后端 API 文档",
        version = "1.0.0",
        contact = @Contact(
            name = "Knowledge Platform Team",
            email = "support@knowledgeplatform.com",
            url = "https://www.knowledgeplatform.com"
        ),
        license = @License(
            name = "Apache 2.0",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        )
    )
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer"
)
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .components(new Components()
                .addResponses("UnauthorizedResponse", new ApiResponse()
                    .description("未授权访问")
                    .addHeaderObject("WWW-Authenticate", new Header()
                        .schema(new StringSchema().example("Bearer token"))))
                .addResponses("ForbiddenResponse", new ApiResponse()
                    .description("访问被拒绝"))
                .addResponses("NotFoundResponse", new ApiResponse()
                    .description("资源不存在"))
                .addResponses("BadRequestResponse", new ApiResponse()
                    .description("请求参数错误"))
                .addResponses("InternalServerErrorResponse", new ApiResponse()
                    .description("服务器内部错误")))
            .addTagsItem(new io.swagger.v3.oas.models.tags.Tag()
                .name("Test Management")
                .description("测试管理相关API - 管理员使用"))
            .addTagsItem(new io.swagger.v3.oas.models.tags.Tag()
                .name("Test Instance Management")
                .description("测试实例管理相关API - 管理员使用"))
            .addTagsItem(new io.swagger.v3.oas.models.tags.Tag()
                .name("Public Test")
                .description("用户答题相关API - 普通用户使用"))
            .addTagsItem(new io.swagger.v3.oas.models.tags.Tag()
                .name("Test Results")
                .description("测试结果相关API - 用户和管理员使用"));
    }

    @Bean
    public OpenApiCustomizer openApiCustomizer() {
        return openApi -> {
            Paths paths = openApi.getPaths();
            if (paths != null) {
                // 为所有API添加统一的响应
                paths.forEach((path, pathItem) -> {
                    pathItem.readOperations().forEach(operation -> {
                        ApiResponses responses = operation.getResponses();

                        // 添加通用的错误响应
                        responses.addApiResponse("401", new ApiResponse()
                            .$ref("#/components/responses/UnauthorizedResponse"));
                        responses.addApiResponse("403", new ApiResponse()
                            .$ref("#/components/responses/ForbiddenResponse"));
                        responses.addApiResponse("404", new ApiResponse()
                            .$ref("#/components/responses/NotFoundResponse"));
                        responses.addApiResponse("400", new ApiResponse()
                            .$ref("#/components/responses/BadRequestResponse"));
                        responses.addApiResponse("500", new ApiResponse()
                            .$ref("#/components/responses/InternalServerErrorResponse"));
                    });
                });
            }
        };
    }
}