package com.sudhir.hacker.config;

import com.sudhir.hacker.dto.NewsRecordDto;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.Properties;
import java.util.Random;

@Configuration
public class KafkaConfig {
    private final KafkaApplicationProperties kafkaApplicationProperties;

    public KafkaConfig(KafkaApplicationProperties kafkaApplicationProperties) {
        this.kafkaApplicationProperties = kafkaApplicationProperties;
    }

    @Bean(name = "consumerProperties")
    public Properties consumerProperties(){
        Properties properties = new Properties();
        properties.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaApplicationProperties.getServer());
        properties.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.LongDeserializer");
        properties.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "com.sudhir.hacker.config.KafkaConsumerDeserialization");
        properties.setProperty(ConsumerConfig.GROUP_ID_CONFIG, kafkaApplicationProperties.getConsumerGroupId()+new Random().nextInt(10));
        properties.setProperty(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        // for applying filter on consumer
        properties.setProperty(ConsumerConfig.INTERCEPTOR_CLASSES_CONFIG, KafkaConsumerInterceptor.class.getName());
        properties.setProperty("custom.min.score.threshold", String.valueOf(kafkaApplicationProperties.getMinScoreThreshold()));
        if (null != kafkaApplicationProperties.getStoryTypes())
            properties.setProperty("custom.story.types", String.join(",", kafkaApplicationProperties.getStoryTypes()));
        if (null != kafkaApplicationProperties.getKeywords())
            properties.setProperty("custom.keywords", String.join(",",kafkaApplicationProperties.getKeywords()));

        //for idempotence, if transaction is enabled on producer config
        properties.setProperty(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
        return properties;
    }

    @Bean
    @Scope("prototype")
    public Consumer<Long, NewsRecordDto> kafkaConsumer(){
        return new KafkaConsumer<>(consumerProperties());
    }
}
