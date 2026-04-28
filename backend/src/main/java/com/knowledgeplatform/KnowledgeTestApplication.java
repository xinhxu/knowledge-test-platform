package com.knowledgeplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 知识付费答题平台 - Spring Boot主应用类
 */
@SpringBootApplication
@MapperScan("com.knowledgeplatform.mapper")
@EnableTransactionManagement
public class KnowledgeTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(KnowledgeTestApplication.class, args);
    }
}