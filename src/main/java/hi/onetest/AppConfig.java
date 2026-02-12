package hi.onetest;

import hi.onetest.db.DatabaseProperties;
import hi.onetest.helpers.HelpersProperties;
import hi.onetest.mq.AutoResponse;
import hi.onetest.mq.MqProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    @ConfigurationProperties("hi.onetest.database")
    DatabaseProperties dbProperties() {
        return new DatabaseProperties();
    }

    @Bean
    @ConfigurationProperties("hi.onetest.mq")
    MqProperties mqProperties() {
        return new MqProperties();
    }

    @Bean
    @ConfigurationProperties("hi.onetest.helpers")
    HelpersProperties helpersProperties() {
        return new HelpersProperties();
    }

    @Bean
    AutoResponse autoResponse() {
        return new AutoResponse() {
        };
    }
}
