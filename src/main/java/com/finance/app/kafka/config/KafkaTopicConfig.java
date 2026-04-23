package com.finance.app.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${kafka.topics.transaction-created}")
    private String transactionCreatedTopic;

    @Value("${kafka.topics.budget-alert}")
    private String budgetAlertTopic;

    @Value("${kafka.topics.goal-achieved}")
    private String goalAchievedTopic;

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    @Bean
    public NewTopic transactionCreatedTopic() {
        return TopicBuilder.name(transactionCreatedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic budgetAlertTopic() {
        return TopicBuilder.name(budgetAlertTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic goalAchievedTopic() {
        return TopicBuilder.name(goalAchievedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic notificationTopic() {
        return TopicBuilder.name(notificationTopic).partitions(3).replicas(1).build();
    }
}
