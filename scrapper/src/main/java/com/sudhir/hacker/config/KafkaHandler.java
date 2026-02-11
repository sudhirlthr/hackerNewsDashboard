package com.sudhir.hacker.config;

import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.MessageEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KafkaHandler implements EventHandler {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final KafkaProducer kafkaProducer;
    private final String topicName;

    public KafkaHandler(KafkaProducer kafkaProducer, String topicName) {
        this.kafkaProducer = kafkaProducer;
        this.topicName = topicName;
    }

    @Override
    public void onOpen() throws Exception {
        // nothing to do
    }

    @Override
    public void onClosed() throws Exception {
        logger.info("Closing KafkaProducer!");
        kafkaProducer.close();
    }

    @Override
    public void onMessage(String s, MessageEvent messageEvent) throws Exception {
        String messageEventData = messageEvent.getData();
        logger.info("Message received: {}", messageEvent);
        kafkaProducer.send(new ProducerRecord(topicName, messageEventData));
        logger.info("Message sent to the producer!");
    }

    @Override
    public void onComment(String s) throws Exception {
        // nothing to do here
    }

    @Override
    public void onError(Throwable throwable) {
        logger.error("Error in Stream reading! : {}", throwable.getMessage());
    }
}
