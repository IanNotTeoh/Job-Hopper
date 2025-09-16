package nz.ac.canterbury.seng302.homehelper.configuration;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
        basePackages = "nz.ac.canterbury.seng302.homehelper.repository",
        entityManagerFactoryRef = "h2EntityManagerFactory",
        transactionManagerRef = "h2TransactionManager"
)
public class PrimaryDbConfig {
    // Read common JPA bits from spring.jpa.*
    @Value("${spring.jpa.hibernate.ddl-auto:}")
    private String h2DdlAuto;
    @Value("${spring.jpa.database-platform:}")
    private String h2Dialect;

    @Bean(name = "h2DataSource")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource h2DataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "h2EntityManagerFactory")
    @Primary
    public LocalContainerEntityManagerFactoryBean h2EntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("h2DataSource") DataSource ds) {

        Map<String, Object> props = new HashMap<>();
        if (!h2DdlAuto.isBlank()) props.put("hibernate.hbm2ddl.auto", h2DdlAuto);
        if (!h2Dialect.isBlank()) props.put("hibernate.dialect", h2Dialect);

        return builder
                .dataSource(ds)
                .packages("nz.ac.canterbury.seng302.homehelper.entity")      // <- H2 entities
                .persistenceUnit("h2PU")
                .properties(props)
                .build();
    }

    @Bean(name = "h2TransactionManager")
    @Primary
    public PlatformTransactionManager h2TransactionManager(
            @Qualifier("h2EntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
