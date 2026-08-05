package com.zhang.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Configuration
@MapperScan("com.zhang.common")
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    @Component
    public static class AuditMetaObjectHandler implements MetaObjectHandler {

        @Override
        public void insertFill(MetaObject metaObject) {
            String operator = currentUser();
            strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
            strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            strictInsertFill(metaObject, "createUser", String.class, operator);
            strictInsertFill(metaObject, "updateUser", String.class, operator);
            strictInsertFill(metaObject, "delFlag", Integer.class, 0);
            if (metaObject.getValue("count") == null) {
                strictInsertFill(metaObject, "count", Integer.class, 0);
            }
        }

        @Override
        public void updateFill(MetaObject metaObject) {
            // 更新时必须覆盖已有值，strictUpdateFill 在实体从 DB 加载后会因字段非空而跳过填充
            setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
            setFieldValByName("updateUser", currentUser(), metaObject);
        }

        private String currentUser() {
            String userId = UserContext.getUserId();
            return userId == null ? "system" : userId;
        }
    }
}
