package com.sudhir.hacker.config;

import com.sudhir.hacker.dto.NewsRecordDto;
import org.apache.kafka.common.serialization.Deserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

public class KafkaConsumerDeserialization implements Deserializer<NewsRecordDto> {
    Logger logger = LoggerFactory.getLogger(getClass());
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
        //Deserializer.super.configure(configs, isKey);
    }

    @Override
    public NewsRecordDto deserialize(String topic, byte[] data) {
        try {
            if (data == null){
                logger.info("Null received at deserializing");
                return null;
            }
            logger.info("Deserializing...");
            return objectMapper.readValue(data, NewsRecordDto.class);
        } catch (Exception e) {
            logger.error("Error when deserializing byte[]: {} ", objectMapper.readValue(data, NewsRecordDto.class));
            return null;
        }
    }

    @Override
    public void close() {
        //Deserializer.super.close();
    }
}
