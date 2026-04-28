package com.knowledgeplatform.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * MyBatis Plus配置类
 */
@Configuration
@EnableTransactionManagement
public class MyBatisPlusConfig {

  /*  *//**
     * MyBatis Plus拦截器配置
     *//*
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 添加分页插件
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInterceptor.setMaxLimit(500L); // 单页分页条数限制
        paginationInterceptor.setOverflow(true); // 溢出总页数后是否循环

        interceptor.addInnerInterceptor(paginationInterceptor);

        return interceptor;
    }*/

    /**
     * 新多租户插件配置
     */
    /*
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandler() {
            @Override
            public String getTenantId() {
                return TenantContext.getTenantId();
            }

            @Override
            public boolean ignoreTable(String tableName) {
                // 忽略多租户的表
                return Arrays.asList("user").contains(tableName);
            }
        }));
        // 如果用了分页插件注意先 addTenantInnerInterceptor 再 addPaginationInnerInterceptor
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
    */
}