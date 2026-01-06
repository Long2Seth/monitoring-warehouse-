//package com.dashboardmonitoring.config.aq;
//
//import lombok.extern.slf4j.Slf4j;
//import oracle.jdbc.pool.OracleDataSource;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.jms.annotation.EnableJms;
//import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
//import org.springframework.jms.core.JmsTemplate;
//import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
//import org.springframework.jms.support.converter.MessageConverter;
//import org.springframework.jms.support.converter.MessageType;
//
//import jakarta.jms.ConnectionFactory;
//import javax.sql.DataSource;
//import java.sql.SQLException;
//
//@Slf4j
//@Configuration
//@EnableJms
//public class OracleAQConfig {
//
//    @Value("${spring.datasource.url}")
//    private String jdbcUrl;
//
//    @Value("${spring.datasource.username}")
//    private String username;
//
//    @Value("${spring.datasource.password}")
//    private String password;
//
//    @Bean
//    public ConnectionFactory connectionFactory() throws SQLException {
//        log.info("Creating Oracle AQ ConnectionFactory using direct JDBC");
//
//        // Create Oracle DataSource
//        OracleDataSource oracleDataSource = new OracleDataSource();
//        oracleDataSource.setURL(jdbcUrl);
//        oracleDataSource.setUser(username);
//        oracleDataSource.setPassword(password);
//
//        // Get the AQ ConnectionFactory using reflection to handle class loading
//        try {
//            Class<?> aqjmsFactoryClass = Class.forName("oracle.jms.AQjmsFactory");
//            java.lang.reflect.Method getQueueConnectionFactory =
//                    aqjmsFactoryClass.getMethod("getQueueConnectionFactory", DataSource.class);
//
//            ConnectionFactory connectionFactory =
//                    (ConnectionFactory) getQueueConnectionFactory.invoke(null, oracleDataSource);
//
//            log.info("Oracle AQ ConnectionFactory created successfully");
//            return connectionFactory;
//
//        } catch (Exception e) {
//            log.error("Failed to create AQ ConnectionFactory: {}", e.getMessage());
//            throw new RuntimeException("Cannot create Oracle AQ ConnectionFactory. " +
//                    "Make sure aqapi jar is in classpath", e);
//        }
//    }
//
//    @Bean
//    public JmsTemplate jmsTemplate(ConnectionFactory connectionFactory) {
//        JmsTemplate template = new JmsTemplate(connectionFactory);
//        template.setMessageConverter(jacksonJmsMessageConverter());
//        template.setReceiveTimeout(5000);
//        template.setSessionTransacted(true);
//        log.info("JmsTemplate configured successfully");
//        return template;
//    }
//
//    @Bean
//    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(
//            ConnectionFactory connectionFactory) {
//
//        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
//        factory.setConnectionFactory(connectionFactory);
//        factory.setMessageConverter(jacksonJmsMessageConverter());
//        factory.setConcurrency("1-5");
//        factory.setSessionTransacted(true);
//        factory.setErrorHandler(t -> log.error("Error in JMS listener", t));
//
//        log.info("JMS Listener Container Factory configured");
//        return factory;
//    }
//
//    @Bean
//    public MessageConverter jacksonJmsMessageConverter() {
//        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
//        converter.setTargetType(MessageType.TEXT);
//        converter.setTypeIdPropertyName("_type");
//        return converter;
//    }
//}