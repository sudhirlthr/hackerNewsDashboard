package com.sudhir.hacker.dto;

import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@ToString
@Getter
@Setter
public class NewsRecordDto implements Serializable {
    private static final Long serialVersionUID = 1L;
    private String author;
    private Integer descendants;
    private Long story_id;
    private List<Long> kids_story_ids;
    private Integer score;
    private Date time;
    private String title;
    private String type;
    private String url;

    public NewsRecordDto() {
    }

    public NewsRecordDto(String author, Integer descendants, Long story_id, List<Long> kids_story_ids, Integer score, Date time, String title, String type, String url) {
        this.author = author;
        this.descendants = descendants;
        this.story_id = story_id;
        this.kids_story_ids = kids_story_ids;
        this.score = score;
        this.time = time;
        this.title = title;
        this.type = type;
        this.url = url;
    }

    public void setTime(Long time) {
        this.time = Date.from(Instant.ofEpochSecond(time));
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof NewsRecordDto that)) return false;

        return getAuthor().equals(that.getAuthor()) && Objects.equals(getDescendants(), that.getDescendants()) && getStory_id().equals(that.getStory_id()) && Objects.equals(getKids_story_ids(), that.getKids_story_ids()) && getScore().equals(that.getScore()) && getTime().equals(that.getTime()) && getTitle().equals(that.getTitle()) && getType().equals(that.getType());
    }

    @Override
    public int hashCode() {
        int result = getAuthor().hashCode();
        result = 31 * result + Objects.hashCode(getDescendants());
        result = 31 * result + getStory_id().hashCode();
        result = 31 * result + Objects.hashCode(getKids_story_ids());
        result = 31 * result + getScore().hashCode();
        result = 31 * result + getTime().hashCode();
        result = 31 * result + getTitle().hashCode();
        result = 31 * result + getType().hashCode();
        return result;
    }
}
