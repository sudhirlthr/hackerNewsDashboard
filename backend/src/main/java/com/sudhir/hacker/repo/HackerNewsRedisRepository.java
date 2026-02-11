package com.sudhir.hacker.repo;

import com.sudhir.hacker.domain.NewsRecord;
import com.sudhir.hacker.dto.NewsRecordDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;

@Repository
public class HackerNewsRedisRepository {
    Logger hackNewsRedisRepositoryLogger = LoggerFactory.getLogger(getClass());
    private final RedisTemplate<String, NewsRecordDto> redisTemplate;
    private static final String HN_KEYS_PREFIX = "HN_";
    private static final String HN_KEYS_PREFIX_LATEST = "HN_LATEST";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public HackerNewsRedisRepository(RedisTemplate<String, NewsRecordDto> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveHackerNewsDataToRedis(Long story_id, NewsRecordDto newsRecordDto){
        redisTemplate.opsForValue().set(HN_KEYS_PREFIX + story_id, newsRecordDto);
        hackNewsRedisRepositoryLogger.info("REDIS: story_id: {}  has been cached in DB", story_id);
    }

    public void saveLatestHackerNewsDataToRedis(Long story_id, NewsRecordDto newsRecordDto){
        redisTemplate.opsForValue().set(HN_KEYS_PREFIX_LATEST + story_id, newsRecordDto);
        hackNewsRedisRepositoryLogger.info("REDIS: latest news with story_id: {}  has been cached in DB", story_id);
    }

    public Iterable<NewsRecordDto> getAllNewsRecord(){
         return redisTemplate
                 .opsForValue()
                 .multiGet(redisTemplate.keys(HN_KEYS_PREFIX+"*"))
                 .stream()
                 .toList();
    }

    public Iterable<NewsRecordDto> getAllLatestNewsRecord(){
        return redisTemplate
                .opsForValue()
                .multiGet(redisTemplate.keys(HN_KEYS_PREFIX_LATEST+"*"))
                .stream()
                .toList();
    }

    public NewsRecordDto getNewsRecordByStoryId(Long story_id){
        return redisTemplate
                .opsForValue()
                .multiGet(redisTemplate.keys(HN_KEYS_PREFIX + story_id+"_*"))
                .stream()
                .map(obj -> objectMapper.convertValue(obj, NewsRecordDto.class))
                .findFirst()
                .orElse(new NewsRecordDto());
    }
}
