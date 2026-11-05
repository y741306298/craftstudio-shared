package com.piliofpala.craftstudio.shared.infra.db;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement // 启用事务管理
@EnableMongoAuditing
public class DatabaseConfig {
    public interface TransactionManagerType {
        String MONGO_TRANSACTION_MANAGER = "mongoTransactionManager";
        String MYSQL_TRANSACTION_MANAGER = "mysqlTransactionManager";
    }
    @Bean(TransactionManagerType.MONGO_TRANSACTION_MANAGER)
    public MongoTransactionManager mongoTransactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }

    @Bean(TransactionManagerType.MYSQL_TRANSACTION_MANAGER)
    public PlatformTransactionManager mysqlTransactionManager(DataSource dataSource) {
        // 这里使用 DataSourceTransactionManager 来管理 JDBC (MySQL) 事务
        return new DataSourceTransactionManager(dataSource);
    }
}
