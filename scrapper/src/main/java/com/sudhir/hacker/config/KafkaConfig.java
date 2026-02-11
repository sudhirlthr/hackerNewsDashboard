package com.sudhir.hacker.config;

import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.EventSource;
import com.sudhir.hacker.dto.NewsRecordDto;
import okhttp3.Headers;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.util.Properties;

@Configuration
public class KafkaConfig {
    private final KafkaApplicationProperties kafkaApplicationProperties;

    public KafkaConfig(KafkaApplicationProperties kafkaApplicationProperties) {
        this.kafkaApplicationProperties = kafkaApplicationProperties;
    }

    @Bean(name = "producerProperties")
    public Properties producerProperties(){
        Properties properties = new Properties();
        properties.setProperty(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaApplicationProperties.getServer());
        properties.setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.LongSerializer");
        properties.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,"com.sudhir.hacker.config.KafkaProducerSerializer");
        properties.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,"com.sudhir.hacker.config.KafkaProducerSerializer");
        // high throughput producer
        properties.setProperty(ProducerConfig.LINGER_MS_CONFIG, kafkaApplicationProperties.getLingerMs());
        properties.setProperty(ProducerConfig.BATCH_SIZE_CONFIG, kafkaApplicationProperties.getBatchSize());
        properties.setProperty(ProducerConfig.ACKS_CONFIG, kafkaApplicationProperties.getProducerAckConfig());
        // for idempotancy for duplicate messages
        //properties.setProperty(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");
        //properties.setProperty(ProducerConfig.TRANSACTIONAL_ID_CONFIG, "hn-scrapper-txn-id");
        // Idempotence requires acks=all and retries > 0
        //properties.setProperty(ProducerConfig.ACKS_CONFIG, "all");
        //properties.setProperty(ProducerConfig.RETRIES_CONFIG, Integer.toString(Integer.MAX_VALUE));


        return properties;
    }

    @Bean(name = "consumerProperties")
    public Properties consumerProperties(){
        Properties properties = new Properties();
        properties.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaApplicationProperties.getServer());
        properties.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.LongDeserializer");
        properties.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "com.sudhir.hacker.config.KafkaConsumerDeserialization");
        properties.setProperty(ConsumerConfig.GROUP_ID_CONFIG, kafkaApplicationProperties.getConsumerGroupId());
        properties.setProperty(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");

        //for idempotence, if transaction is enabled on producer config
        //properties.setProperty(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
        return properties;
    }

    @Bean
    public KafkaProducer<Long, NewsRecordDto> kafkaProducer(){
        return new KafkaProducer<>(producerProperties());
    }

    @Bean
    public Consumer<Long, NewsRecordDto> kafkaConsumer(){
        return new KafkaConsumer<>(consumerProperties());
    }

    @Bean
    public EventHandler eventHandler(){
        return new KafkaHandler(kafkaProducer(), kafkaApplicationProperties.getTopic());
    }

    @Bean
    public EventSource eventSource(){
        // optional but some urls needs User-Agent as a Header
        Headers headers = Headers.of("User-Agent", "HackerNews/1.0 (sudhir@example.com)");
        // now create Event Source
        EventSource.Builder builder = new EventSource.Builder(eventHandler(), URI.create(kafkaApplicationProperties.getUrl()));
        builder.headers(headers);
        return builder.build();
    }
}
