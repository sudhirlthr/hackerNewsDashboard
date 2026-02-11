package com.sudhir.hacker.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
public class NewsRecordDto {
    private String author;
    private Integer descendants;
    private Long story_id;
    private List<Long> kids_story_ids;
    private Integer score;
    private Date time;
    private String title;
    private String type;
    private String url;

    public NewsRecordDto(String author, Integer descendants, Long story_id, List<Long> kids_story_ids, Integer score, Long time, String title, String type, String url) {
        this.author = author;
        this.descendants = descendants;
        this.story_id = story_id;
        this.kids_story_ids = kids_story_ids;
        this.score = score;
        this.time = Date.from(Instant.ofEpochSecond(time));
        this.title = title;
        this.type = type;
        this.url = url;
    }

    public void setTime(Long time) {
        this.time = Date.from(Instant.ofEpochSecond(time));
    }
}
