package br.com.tcc.kireiengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Classe principal do Kirei Engine com Spring Boot.
 * Mantém toda a estrutura original do projeto, apenas adiciona o Spring Boot como framework.
 */
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
public class KireiEngineApplication {

    private static final Logger logger = LogManager.getLogger(KireiEngineApplication.class);

    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("    Kirei Engine - Iniciando Serviço    ");
        logger.info("    Metodologia 5S Digital");
        logger.info("========================================");

        SpringApplication.run(KireiEngineApplication.class, args);
    }
}