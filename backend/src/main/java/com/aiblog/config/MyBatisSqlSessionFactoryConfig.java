package com.aiblog.config;

import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.config.GlobalConfig.DbConfig;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * 显式定义名为 "sqlSessionFactory" 的 Bean，避免 @MapperScan 注入时找不到
 * （MyBatis-Plus 自动配置可能因 Bean 顺序/名称导致 Mapper 无法拿到 SqlSessionFactory）
 * 依赖 liquibase，确保先执行完数据库迁移再创建 Mapper 使用的工厂。
 */
@Configuration
public class MyBatisSqlSessionFactoryConfig {

    @Value("${mybatis-plus.mapper-locations:classpath*:/mapper/**/*.xml}")
    private String mapperLocations;

    @Value("${mybatis-plus.type-aliases-package:}")
    private String typeAliasesPackage;

    @Bean(name = "sqlSessionFactory")
    @org.springframework.context.annotation.DependsOn("liquibase")
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources(mapperLocations));
        if (typeAliasesPackage != null && !typeAliasesPackage.isEmpty()) {
            factory.setTypeAliasesPackage(typeAliasesPackage);
        }
        GlobalConfig globalConfig = new GlobalConfig();
        DbConfig dbConfig = new DbConfig();
        dbConfig.setIdType(com.baomidou.mybatisplus.annotation.IdType.AUTO);
        dbConfig.setLogicDeleteField("deleted");
        dbConfig.setLogicDeleteValue("1");
        dbConfig.setLogicNotDeleteValue("0");
        globalConfig.setDbConfig(dbConfig);
        factory.setGlobalConfig(globalConfig);
        return factory.getObject();
    }
}
