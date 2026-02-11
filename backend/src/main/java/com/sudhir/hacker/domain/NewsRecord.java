package com.sudhir.hacker.domain;

import java.util.List;

public record NewsRecord(
        String by,
        Integer descendants,
        Long id,
        List<Long> kids,
        Integer score,
        Long time,
        String title,
        String type,
        String url
        ) {
}
