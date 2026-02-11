package com.sudhir.hacker.consumer;

import com.sudhir.hacker.config.KafkaApplicationProperties;
import com.sudhir.hacker.config.KafkaConfig;
import com.sudhir.hacker.dto.NewsRecordDto;
import com.sudhir.hacker.repo.HackerNewsRedisRepository;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.errors.WakeupException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class HackerNewsConsumer {
    Logger logger = LoggerFactory.getLogger(getClass());
    private final KafkaConfig kafkaConfig;
    private final KafkaApplicationProperties kafkaApplicationProperties;
    private final HackerNewsRedisRepository redisRepository;

    public HackerNewsConsumer(KafkaConfig kafkaConfig, KafkaApplicationProperties kafkaApplicationProperties, HackerNewsRedisRepository redisRepository) {
        this.kafkaConfig = kafkaConfig;
        this.kafkaApplicationProperties = kafkaApplicationProperties;
        this.redisRepository = redisRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startConsumer(){
        logger.info("On startConsumer()");
        Thread.ofVirtual().start(this::consumerHnNewsFromKafka);
        Thread.ofVirtual().start(this::consumerLatestHnNewsFromKafka);
        logger.info("End of startConsumer()");
    }

    public void consumerHnNewsFromKafka(){
        try (Consumer<Long, NewsRecordDto> kafkaConsumer = kafkaConfig.kafkaConsumer()) {
            Thread mainThread = Thread.currentThread();

            // add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread() {
                public void run() {
                    logger.info("Detected a shutdown, let's exit by calling consumer.wakeup()...");
                    kafkaConsumer.wakeup();

                    // join the main thread to allow the execution of the code in the main thread
                    try {
                        mainThread.join();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            });

            try {
                kafkaConsumer.subscribe(Collections.singletonList(kafkaApplicationProperties.getTopic()));
                while (true) {
                    for (ConsumerRecord<Long, NewsRecordDto> consumerRecord : kafkaConsumer.poll(Duration.ofMillis(1000))) {
                        logger.info("Started consuming new data from topic: {}!",kafkaApplicationProperties.getNewStoriesTopic());
                        logger.info("Key: {}, value: {}", consumerRecord.key(), consumerRecord.value());
                        logger.info("Partition: {}, Offset: {}", consumerRecord.partition(), consumerRecord.offset());
                        if (null == consumerRecord.value().getKids_story_ids() || consumerRecord.value().getKids_story_ids().isEmpty()){
                            /*NewsRecordDto newsRecordDto = new NewsRecordDto();
                            ObjectMapper objectMapper = new ObjectMapper();
                            BeanUtils.copyProperties(consumerRecord.value().setKids_story_ids(new ArrayList<>(0)), newsRecordDto);*/
                            consumerRecord.value().setKids_story_ids(List.of(consumerRecord.key()));
                            logger.info("Found zero kids for story_id: {}", consumerRecord.key());

                        }
                        redisRepository.saveHackerNewsDataToRedis(consumerRecord.key(), consumerRecord.value());
                    }
                }
            } catch (WakeupException we) {
                logger.info("Consumer is starting to shut down...");
            } catch (Exception e) {
                logger.error("Unexpected exception in the consumer", e);
            } finally {
                kafkaConsumer.close();
                logger.info("Consumer has been gracefully closed");
            }
        }
    }


    public void consumerLatestHnNewsFromKafka(){
        try (Consumer<Long, NewsRecordDto> kafkaConsumer = kafkaConfig.kafkaConsumer()) {
            Thread mainThread = Thread.currentThread();

            // add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread() {
                public void run() {
                    logger.info("Detected a shutdown, let's exit by calling consumer.wakeup()...");
                    kafkaConsumer.wakeup();

                    // join the main thread to allow the execution of the code in the main thread
                    try {
                        mainThread.join();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            });

            try {
                kafkaConsumer.subscribe(Collections.singletonList(kafkaApplicationProperties.getNewStoriesTopic()));
                while (true) {
                    for (ConsumerRecord<Long, NewsRecordDto> consumerRecord : kafkaConsumer.poll(Duration.ofMillis(1000))) {
                        logger.info("Started consuming new data from topic: {}!", kafkaApplicationProperties.getNewStoriesTopic());
                        logger.info("Key: {}, value: {}", consumerRecord.key(), consumerRecord.value());
                        logger.info("Partition: {}, Offset: {}", consumerRecord.partition(), consumerRecord.offset());
                        if (null == consumerRecord.value().getKids_story_ids() || consumerRecord.value().getKids_story_ids().isEmpty()){
                            /*NewsRecordDto newsRecordDto = new NewsRecordDto();
                            ObjectMapper objectMapper = new ObjectMapper();
                            BeanUtils.copyProperties(consumerRecord.value().setKids_story_ids(new ArrayList<>(0)), newsRecordDto);*/
                            consumerRecord.value().setKids_story_ids(List.of(consumerRecord.key()));
                            logger.info("Found zero kids for story_id: {}", consumerRecord.key());

                        }
                        redisRepository.saveLatestHackerNewsDataToRedis(consumerRecord.key(), consumerRecord.value());
                    }
                }
            } catch (WakeupException we) {
                logger.info("Consumer is starting to shut down...");
            } catch (Exception e) {
                logger.error("Unexpected exception in the consumer", e);
            } finally {
                kafkaConsumer.close();
                logger.info("Consumer has been gracefully closed");
            }
        }
    }
}
