package nz.ac.canterbury.seng302.homehelper.configuration;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "nz.ac.canterbury.seng302.homehelper.h2repo",
        entityManagerFactoryRef = "mariaEntityManagerFactory",
        transactionManagerRef = "mariaTransactionManager"
)
public class MariaDbConfig {
    @Value("${spring.jpa.maria.hibernate.ddl-auto:}")
    private String mariaDdlAuto;
    @Value("${spring.jpa.maria.database-platform:}")
    private String mariaDialect;
    @Value("${spring.jpa.maria.show-sql:false}")
    private boolean mariaShowSql;

    @Bean(name = "mariaDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.maria")
    public DataSource mariaDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "mariaEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean mariaEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("mariaDataSource") DataSource ds) {

        Map<String, Object> props = new HashMap<>();
        if (!mariaDdlAuto.isBlank()) props.put("hibernate.hbm2ddl.auto", mariaDdlAuto);
        if (!mariaDialect.isBlank()) props.put("hibernate.dialect", mariaDialect);
        props.put("hibernate.show_sql", mariaShowSql);

        return builder
                .dataSource(ds)
                .packages("nz.ac.canterbury.seng302.homehelper.h2entity")
                .persistenceUnit("mariaPU")
                .properties(props)
                .build();
    }

    @Bean(name = "mariaTransactionManager")
    public PlatformTransactionManager mariaTransactionManager(
            @Qualifier("mariaEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
