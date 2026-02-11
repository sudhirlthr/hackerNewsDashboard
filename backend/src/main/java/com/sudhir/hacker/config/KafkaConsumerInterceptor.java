package com.sudhir.hacker.config;

import com.sudhir.hacker.dto.NewsRecordDto;
import org.apache.kafka.clients.consumer.ConsumerInterceptor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
/*
Implementing a ConsumerInterceptor to decouple your filtering logic
from your main business logic in HackerNewsConsumer.java.
This ensures that messages that don't meet your criteria are "silently"
dropped before your main loop even sees them.
* */

public class KafkaConsumerInterceptor implements ConsumerInterceptor<Long, NewsRecordDto> {
    Logger logger = LoggerFactory.getLogger(getClass());
    Integer minScore;
    List<String> storyTypeList;
    List<String> keywordList;

    @Override
    public ConsumerRecords<Long, NewsRecordDto> onConsume(ConsumerRecords<Long, NewsRecordDto> records) {
        Map<TopicPartition, List<ConsumerRecord<Long, NewsRecordDto>>> filteredRecords = new HashMap<>();

        for (TopicPartition partition : records.partitions()) {
            List<ConsumerRecord<Long, NewsRecordDto>> passedRecords = records.records(partition).stream()
                    .filter(record -> {
                        if (keywordList.isEmpty()) return true;
                        String title = record.value().getTitle().toLowerCase();
                        return keywordList.stream()
                                .anyMatch(k -> title.contains(k.toLowerCase()));
                    })
                    .toList();

            if (!passedRecords.isEmpty()) {
                filteredRecords.put(partition, passedRecords);
            }
        }
        return new ConsumerRecords<>(filteredRecords);
    }

    @Override
    public void onCommit(Map<TopicPartition, OffsetAndMetadata> offsets) {

    }

    @Override
    public void close() {

    }

    @Override
    public void configure(Map<String, ?> configs) {
        // Retrieve the value we passed in the Config map
        Object threshold = configs.get("custom.min.score.threshold");
        Object storyTypeObject = configs.get("custom.story.types");
        Object keywordObject = configs.get("custom.keywords");


        this.minScore = (threshold != null) ? Integer.parseInt(threshold.toString()) : 0;

        // Use empty lists as defaults to avoid NullPointerExceptions in the stream
        this.storyTypeList = (storyTypeObject != null) ?
                Arrays.asList(storyTypeObject.toString().split(",")) : Collections.emptyList();

        this.keywordList = (keywordObject != null) ?
                Arrays.asList(keywordObject.toString().split(",")) : Collections.emptyList();

        logger.info("Interceptor initialized: Score={}, Types={}, Keywords={}",
                minScore, storyTypeList, keywordList);
    }
}
