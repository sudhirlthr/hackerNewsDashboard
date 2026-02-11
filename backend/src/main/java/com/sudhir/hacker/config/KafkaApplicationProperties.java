package com.sudhir.hacker.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "kafka")
public class KafkaApplicationProperties {
    private String server;
    private String topic;
    private String newStoriesTopic;
    private String lingerMs;
    private String batchSize;
    private String compressionType;
    private String url;
    private String consumerGroupId;
    private Integer limit;
    private Integer minScoreThreshold;
    private List<String> storyTypes;
    private List<String> keywords;

    public KafkaApplicationProperties() {
    }

    public KafkaApplicationProperties(String batchSize, String compressionType, String lingerMs, String server, String topic, String newStoriesTopic, String url, String consumerGroupId, Integer limit, Integer minScoreThreshold, List<String> storyTypes, List<String> keywords) {
        this.batchSize = batchSize;
        this.compressionType = compressionType;
        this.lingerMs = lingerMs;
        this.server = server;
        this.topic = topic;
        this.newStoriesTopic = newStoriesTopic;
        this.url = url;
        this.consumerGroupId = consumerGroupId;
        this.limit = limit;
        this.minScoreThreshold = minScoreThreshold;
        this.storyTypes = storyTypes;
        this.keywords = keywords;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof KafkaApplicationProperties that)) return false;

        return getServer().equals(that.getServer()) && getTopic().equals(that.getTopic()) && getNewStoriesTopic().equals(that.getNewStoriesTopic()) && getLingerMs().equals(that.getLingerMs()) && getBatchSize().equals(that.getBatchSize()) && getCompressionType().equals(that.getCompressionType()) && getUrl().equals(that.getUrl()) && getConsumerGroupId().equals(that.getConsumerGroupId());
    }

    @Override
    public int hashCode() {
        int result = getServer().hashCode();
        result = 31 * result + getTopic().hashCode();
        result = 31 * result + getNewStoriesTopic().hashCode();
        result = 31 * result + getLingerMs().hashCode();
        result = 31 * result + getBatchSize().hashCode();
        result = 31 * result + getCompressionType().hashCode();
        result = 31 * result + getUrl().hashCode();
        result = 31 * result + getConsumerGroupId().hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "KafkaApplicationPropertiess{" +
                "batchSize='" + batchSize + '\'' +
                ", server='" + server + '\'' +
                ", topic='" + topic + '\'' +
                ", newStoriesTopic='" + newStoriesTopic + '\'' +
                ", lingerMs='" + lingerMs + '\'' +
                ", compressionType='" + compressionType + '\'' +
                ", url='" + url + '\'' +
                ", consumerGroupId='" + consumerGroupId + '\'' +
                ", limit='" + limit + '\'' +
                ", minScoreThreshold='" + minScoreThreshold + '\'' +
                ", storyTypes='" + storyTypes + '\'' +
                ", keywords='" + keywords + '\'' +
                '}';
    }
}
