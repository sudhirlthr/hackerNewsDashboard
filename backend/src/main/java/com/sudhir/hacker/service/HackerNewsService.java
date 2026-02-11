package com.sudhir.hacker.service;

import com.sudhir.hacker.domain.NewsRecord;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange(url = "https://hacker-news.firebaseio.com/v0", accept = "application/json")
public interface HackerNewsService {

    @GetExchange("/topstories.json")
    List<Long> getAllTopStoriesIds();

    @GetExchange("/item/{id}"+".json")
    NewsRecord getNewsRecordById(@PathVariable Long id);

    @GetExchange("/newstories.json")
    List<Long> getLatestHackerNewsRecords();
}
