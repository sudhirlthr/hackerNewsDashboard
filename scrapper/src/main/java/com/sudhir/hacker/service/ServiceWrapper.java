package com.sudhir.hacker.service;

import com.sudhir.hacker.config.KafkaApplicationProperties;
import com.sudhir.hacker.config.KafkaConfig;
import com.sudhir.hacker.domain.NewsRecord;
import com.sudhir.hacker.dto.NewsRecordDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.errors.WakeupException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class ServiceWrapper {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final HackerNewsService httpNewsService_client;
    private final KafkaConfig kafkaConfig;
    private final KafkaApplicationProperties kafkaApplicationProperties;
    // to check retry INFO on console using PostConstruct
    //private final RetryRegistry retryRegistry;

    private final ExecutorService virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();


    public ServiceWrapper(HackerNewsService httpNewsServiceClient, KafkaConfig kafkaConfig, KafkaApplicationProperties kafkaApplicationProperties) {
        httpNewsService_client = httpNewsServiceClient;
        this.kafkaConfig = kafkaConfig;
        this.kafkaApplicationProperties = kafkaApplicationProperties;
    }

    /*@PostConstruct
    public void postConstruct() {
        retryRegistry.retry("hackerNewsService").getEventPublisher()
                .onRetry(event -> logger.info("\n\nRetry attempt #{} for hackerNewsService. Last failure: {}",
                        event.getNumberOfRetryAttempts(),
                        event.getLastThrowable().getMessage()))
                .onSuccess(event -> logger.info("\n\nRetry succeeded on attempt #{}",
                        event.getNumberOfRetryAttempts()))
                .onError(event -> logger.error("\n\nRetry failed after {} attempts",
                        event.getNumberOfRetryAttempts()));
    }*/

    public List<Long> getAllTopStoriesIds(Integer limit) {
        if (null != limit) {
            List<Long> allTopStoriesIds = httpNewsService_client.getAllTopStoriesIds();
            return new ArrayList<>(allTopStoriesIds.subList(0, Math.min(limit, allTopStoriesIds.size())));
        }
        return httpNewsService_client.getAllTopStoriesIds();
    }

    public List<Long> getNewStoriesId(Integer limit){
        if (null != limit) {
            List<Long> newRecordIds = httpNewsService_client.getNewHackerNewsRecords();
            return new ArrayList<>(newRecordIds.subList(0, Math.min(limit, newRecordIds.size())));
        }
        return httpNewsService_client.getNewHackerNewsRecords();
    }

    @CircuitBreaker(name = "hackerNewsService", fallbackMethod = "fallbackGetStories")
    public List<NewsRecordDto> getNewStoriesDetails(Integer limit) {
        List<Long> allTopStoriesIds = getNewStoriesId(limit);
        // publish this messages to Kafka with url
        // use Thread to start the backend process to fetch data on every 60 seconds delay
        // publishRecordToKafkaProducer();
        // check if consumer has consumer
        //checkIfConsumerConsumer();
        return fetchStoriesWithVirtualThreads(allTopStoriesIds);
    }

    //@Retry(name = "hackerNewsService", fallbackMethod = "fallbackGetStories")
    @CircuitBreaker(name = "hackerNewsService", fallbackMethod = "fallbackGetStories")
    public List<NewsRecordDto> getAllTopStoriesDetails(Integer limit) {
        List<Long> allTopStoriesIds = getAllTopStoriesIds(limit);
        // publish this messages to Kafka with url
        // use Thread to start the backend process to fetch data on every 60 seconds delay
        // publishRecordToKafkaProducer();
        // check if consumer has consumer
        //checkIfConsumerConsumer();
        return fetchStoriesWithVirtualThreads(allTopStoriesIds);
    }
    public List<NewsRecordDto> fallbackGetStories(Integer limit, Throwable t){
        logger.error("Circuit Breaker triggered! Returning empty list. Reason: {}", t.getMessage());
        return Collections.emptyList();
    }

    public NewsRecordDto getNewsRecordById(Long id) {
        NewsRecord newsRecordById = httpNewsService_client.getNewsRecordById(id);
        NewsRecordDto newsRecordDto = new NewsRecordDto();
        return convertDomainToDto(newsRecordById, newsRecordDto, new String[]{"time"});
    }

    private NewsRecordDto convertDomainToDto(NewsRecord sourceClass, NewsRecordDto targetClass, String[] ignoreProperties) {
        BeanUtils.copyProperties(sourceClass, targetClass, ignoreProperties);
        targetClass.setTime(sourceClass.time());
        targetClass.setAuthor(sourceClass.by());
        targetClass.setStory_id(sourceClass.id());
        targetClass.setKids_story_ids(sourceClass.kids());
        return targetClass;
    }

    private void publishRecordToKafkaProducer() {
        logger.info("About to create scheduled(per minute) to put top {} stories into kafka topic :{}", kafkaApplicationProperties.getLimit(), kafkaApplicationProperties.getTopic());
        Runnable runnableThreadToHitHackerNews = hitHgNewsOnEverySixtySeconds();
        try(ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1, Thread.ofVirtual().factory())){
            long currentTime = System.currentTimeMillis();
            scheduledExecutorService.scheduleAtFixedRate(runnableThreadToHitHackerNews, 0,1, TimeUnit.MINUTES);
            logger.info("Thread started and will continues putting data into Kafka by leaving main thread to give response immediately!");
            logger.info("Next thread will run on: {}", Instant.ofEpochMilli(currentTime).plusMillis(1000).toString());
        }
    }
    private Runnable hitHgNewsOnEverySixtySeconds(){
        Runnable runnableThread = () -> {
            logger.info("\nBackground thread started to fetch data from HackerNews and to publish data into Kafka.\n");
            List<NewsRecordDto> newsRecordDtoList = getAllTopStoriesDetails(kafkaApplicationProperties.getLimit());
            logger.info("Top :{} records has been fecthed and goingto publish into Kafka topic: {}", kafkaApplicationProperties.getLimit(), kafkaApplicationProperties.getTopic());

            try (KafkaProducer<Long, NewsRecordDto> kafkaProducer = kafkaConfig.kafkaProducer()) {
                newsRecordDtoList.forEach(newsRecordDto -> {
                    ProducerRecord<Long, NewsRecordDto> producerRecord = new ProducerRecord<>(kafkaApplicationProperties.getTopic(), newsRecordDto.getStory_id(), newsRecordDto);
                    kafkaProducer.send(producerRecord, (RecordMetadata metadata, Exception exception) -> {
                        // executes every time a record is successfully sent or an exception is thrown
                        if (exception == null) {
                            // the record was successfully sent
                            logger.info("\n\n************** Callback executed with metadata **************");
                            logger.info("\nReceived new metadata. \n" + "Key: " + newsRecordDto.getStory_id() + "\n" + "Topic: " + metadata.topic() + "\n" + "Partition: " + metadata.partition() + "\n" + "Offset: " + metadata.offset() + "\n" + "Timestamp: " + metadata.timestamp());
                        } else {
                            logger.error("Error while producing", exception);
                        }
                    });
                });
                kafkaProducer.flush();
                logger.info("Producer Closed!");
            }
            logger.info("\nProduced top {} stories to Kafka", kafkaApplicationProperties.getLimit());

        };
        try{
            Thread.sleep(60000);
        } catch (InterruptedException e) {
            logger.error("Exception on fetching and publishing data to Kafka: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }
        return runnableThread;
    }

    private void checkIfConsumerConsumer() {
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
                        logger.info("Starting to consume new data!");
                        logger.info("Key: {}, value: {}", consumerRecord.key(), consumerRecord.value());
                        logger.info("Partition: {}, Offset: {}", consumerRecord.partition(), consumerRecord.offset());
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
    // Here is my superhero to execute/get all first 500 stories withing milliseconds
    private List<NewsRecordDto> fetchStoriesWithVirtualThreads(List<Long> storyIds){
        long currentTimeMillis = System.currentTimeMillis();
        List<CompletableFuture<NewsRecordDto>> futureList = storyIds
                .stream()
                .map(id -> CompletableFuture.supplyAsync(() -> {
                    return getNewsRecordById(id);
                }, virtualThreadExecutor)).toList();

        logger.info("\n\n\t\nTime taken for request/response: {} seconds", (System.currentTimeMillis()-currentTimeMillis)/1000);
        return futureList.parallelStream().map(CompletableFuture::join).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

    }
}
