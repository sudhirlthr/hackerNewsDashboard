package com.sudhir.hacker.config;

import com.sudhir.hacker.dto.NewsRecordDto;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

public class KafkaProducerSerializer implements Serializer<NewsRecordDto> {
    Logger logger = LoggerFactory.getLogger(getClass());
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
        //Serializer.super.configure(configs, isKey);
    }

    @Override
    public byte[] serialize(String topic, NewsRecordDto data) {
        try {
            if (data == null){
                logger.info("Null received at serialization!");
                return null;
            }
            logger.info("Stated serializing...");
            return objectMapper.writeValueAsBytes(data);
        } catch (Exception e) {
            logger.error("Error when serializing MessageDto to byte[]");
            throw new SerializationException("Error when serializing MessageDto to byte[]");
        }
    }

    @Override
    public void close() {
        //Serializer.super.close();
    }
}
