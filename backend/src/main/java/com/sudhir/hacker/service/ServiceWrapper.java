package com.sudhir.hacker.service;

import com.sudhir.hacker.domain.NewsRecord;
import com.sudhir.hacker.dto.NewsRecordDto;
import com.sudhir.hacker.repo.HackerNewsRedisRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class ServiceWrapper {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final HackerNewsService httpNewsService_client;
    private final HackerNewsRedisRepository redisRepository;

    private final ExecutorService virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public ServiceWrapper(HackerNewsService httpNewsServiceClient, HackerNewsRedisRepository redisRepository) {
        httpNewsService_client = httpNewsServiceClient;
        this.redisRepository = redisRepository;
    }

    public List<Long> getAllTopStoriesIds(Integer limit) {
        if (null != limit) {
            List<Long> allTopStoriesIds = httpNewsService_client.getAllTopStoriesIds();
            return new ArrayList<>(allTopStoriesIds.subList(0, Math.min(allTopStoriesIds.size(), limit)));
        }
        return httpNewsService_client.getAllTopStoriesIds();
    }
    public List<Long> getNewStoriesId(Integer limit){
        if (null != limit) {
            List<Long> latestHackerNewsRecords = httpNewsService_client.getLatestHackerNewsRecords();
            return new ArrayList<>(latestHackerNewsRecords.subList(0, Math.min(latestHackerNewsRecords.size(), limit)));
        }
        return httpNewsService_client.getLatestHackerNewsRecords();
    }

    //@Cacheable("HnStories")
    public List<NewsRecordDto> getAllTopStoriesDetails(Integer limit, Integer minScore, String fromDate, String toDate) {
        List<NewsRecordDto> allRecordsFromRedis = getAllRecordsFromRedis();
        return filterRecords(allRecordsFromRedis, limit, minScore, fromDate, toDate);
    }

    @Cacheable("HnLatestStories")
    public List<NewsRecordDto> getLatestStoriesDetails(Integer limit, Integer minScore, String fromDate, String toDate) {
        List<NewsRecordDto> latestNewsRecordsFromRedis = getLatestNewsRecordsFromRedis();

        return !latestNewsRecordsFromRedis.isEmpty() ? filterRecords(latestNewsRecordsFromRedis, limit, minScore, fromDate, toDate) : Collections.EMPTY_LIST;
    }

    private List<NewsRecordDto> filterRecords(List<NewsRecordDto> newsRecordDtoList, Integer limit, Integer minScore, String fromDate, String toDate){
        newsRecordDtoList = newsRecordDtoList
                .stream()
                .sorted(Comparator.comparing(NewsRecordDto::getScore).reversed())
                .collect(Collectors.toCollection(ArrayList::new));
        // always use mutable lists rather toList as immutable

        if (limit != null)
            newsRecordDtoList = new ArrayList<>(newsRecordDtoList.subList(0, Math.min(newsRecordDtoList.size(), limit)));

        // if minScoreFlag is not null or larger than Zero then get all stories which have the lowest score
        if (minScore != null){
            newsRecordDtoList = getAllStoriesEqualOrGreaterThanMinScore(newsRecordDtoList, minScore);
        }

        if (fromDate != null){
            newsRecordDtoList = getAllStoriesWithProvidedFromDate(newsRecordDtoList, fromDate);
        }

        if (toDate != null){
            newsRecordDtoList = getAllStoriesWithProvidedToDate(newsRecordDtoList, toDate);
        }

        return newsRecordDtoList;
    }

    private List<NewsRecordDto> getAllStoriesWithProvidedFromDate(List<NewsRecordDto> newsRecordDtoList, String fromDate) {
        //check date format
        Instant parseDate = Instant.parse(fromDate);
        Predicate<NewsRecordDto> recordDtoPredicate = newsRecordDto -> newsRecordDto.getTime().toInstant().isAfter(parseDate);
        return newsRecordDtoList.stream().filter(recordDtoPredicate).collect(Collectors.toCollection(ArrayList::new));
    }
    private List<NewsRecordDto> getAllStoriesWithProvidedToDate(List<NewsRecordDto> newsRecordDtoList, String toDate) {
        Instant parseDate = Instant.parse(toDate);
        Predicate<NewsRecordDto> recordDtoPredicate = newsRecordDto -> newsRecordDto.getTime().toInstant().isBefore(parseDate);
        return newsRecordDtoList.stream().filter(recordDtoPredicate) .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<NewsRecordDto> getAllStoriesEqualOrGreaterThanMinScore(List<NewsRecordDto> newsRecordDtoList, Integer minScore) {
        Predicate<NewsRecordDto> newsRecordPredicate = newsRecord -> newsRecord.getScore() >= minScore;
        return newsRecordDtoList.stream().filter(newsRecordPredicate).collect(Collectors.toCollection(ArrayList::new));
    }

    @Cacheable("HnStoriesById")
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
    private List<NewsRecordDto> getAllRecordsFromRedis() {
        Iterable<NewsRecordDto> records = redisRepository.getAllNewsRecord();
        return StreamSupport.stream(records.spliterator(), false).toList();
    }

    private List<NewsRecordDto> getLatestNewsRecordsFromRedis() {
        Iterable<NewsRecordDto> records = redisRepository.getAllLatestNewsRecord();
        return StreamSupport.stream(records.spliterator(), false).toList();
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
