package com.sudhir.hacker.scheduler;

import com.sudhir.hacker.config.KafkaApplicationProperties;
import com.sudhir.hacker.config.KafkaConfig;
import com.sudhir.hacker.dto.NewsRecordDto;
import com.sudhir.hacker.service.ServiceWrapper;
import jakarta.annotation.PostConstruct;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
public class VirtualThreadScheduler {
    Logger logger = LoggerFactory.getLogger(getClass());
    private ExecutorService executorService;
    private final ServiceWrapper serviceWrapper;
    private final KafkaConfig kafkaConfig;
    private final KafkaApplicationProperties kafkaApplicationProperties;
    private final KafkaProducer<Long, NewsRecordDto> kafkaProducer;

    public VirtualThreadScheduler(ServiceWrapper serviceWrapper, KafkaConfig kafkaConfig, KafkaApplicationProperties kafkaApplicationProperties) {
        this.serviceWrapper = serviceWrapper;
        this.kafkaConfig = kafkaConfig;
        this.kafkaApplicationProperties = kafkaApplicationProperties;
        this.kafkaProducer = kafkaConfig.kafkaProducer();
    }


    @PostConstruct
    public void init(){
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
        logger.info("Hello, Virtual thread has been initialized!");
    }
    @Scheduled(initialDelay = 30000, fixedRate = 20000)
    public void publishHackerNewsIntoKafka(){
        int numberOfRecordsFetched = new Random().nextInt(500);
        logger.info("Scheduling a new task for publishing data into Kafka...");
        // Submit the task to be run in a new virtual thread
        executorService.submit(() -> {
            // This code runs in its own lightweight virtual thread
            String threadName = Thread.currentThread().getName();
            logger.info("Task started in virtual thread: {}", threadName);
            try {
                // main logic to publish data
                List<NewsRecordDto> allTopStoriesDetails = serviceWrapper.getAllTopStoriesDetails(numberOfRecordsFetched);
                List<NewsRecordDto> newStoriesDetails = serviceWrapper.getNewStoriesDetails(numberOfRecordsFetched);
                publishData(allTopStoriesDetails, kafkaApplicationProperties.getTopic());
                publishData(newStoriesDetails, kafkaApplicationProperties.getNewStoriesTopic());

                TimeUnit.SECONDS.sleep(5);
                logger.info("Task finished in virtual thread: {}" , threadName);
            } catch (InterruptedException e) {
                logger.error("Hit with error while trying to publish Hacker News data into Kafka: {}", e.getMessage());
                Thread.currentThread().interrupt();
            }
        });
    }

    private void publishData(List<NewsRecordDto> newsRecordDtoList, String topicName) {
        logger.info("Top {} records has been fetched and going to publish into Kafka", newsRecordDtoList.size());

            newsRecordDtoList.forEach(newsRecordDto -> {
                //kafkaProducer.initTransactions(); // for Idempotency to remove duplicates by making it transactional
                try{
                    //kafkaProducer.beginTransaction(); // for Idempotency to remove duplicates by making it transactional
                    ProducerRecord<Long, NewsRecordDto> producerRecord = new ProducerRecord<>(topicName, newsRecordDto.getStory_id(), newsRecordDto);
                    kafkaProducer.send(producerRecord, (RecordMetadata metadata, Exception exception) -> {
                        // executes every time a record is successfully sent or an exception is thrown
                        if (exception == null) {
                            // the record was successfully sent
                            logger.info("Success! Offset:: {}", metadata.offset());
                            logger.info("\nReceived new metadata. \n" + "Key: " + newsRecordDto.getStory_id() + "\n" + "Topic: " + metadata.topic() + "\n" + "Partition: " + metadata.partition() + "\n" + "Offset: " + metadata.offset() + "\n" + "Timestamp: " + metadata.timestamp());
                        } else {
                            logger.error("Error while producing", exception);
                        }
                    });
                    //kafkaProducer.commitTransaction();
                } catch (Exception newsException){
                    kafkaProducer.abortTransaction();
                    logger.error("Transaction failed, rolling back production", newsException);
                }
            });
    }

    // Optional: Shutdown executor when bean is destroyed
    @jakarta.annotation.PreDestroy
    public void shutdown() {
        if (executorService != null) {
            kafkaProducer.flush();
            kafkaProducer.close();
            executorService.close(); // AutoCloseable for try-with-resources too!
            logger.info("Virtual Thread Executor Shut Down.");
        }
    }
}
