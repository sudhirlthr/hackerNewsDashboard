package com.sudhir.hacker.exception;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;

public class ScrapperException extends RestClientException {
    Logger scrapperExceptionLogger = LoggerFactory.getLogger(getClass());
    public ScrapperException(String msg) {
        super(msg);
        scrapperExceptionLogger.error("Hit exception: {}", msg);
    }

    public ScrapperException(String msg, @Nullable Throwable ex) {
        super(msg, ex);
        scrapperExceptionLogger.error("Hit exception: {} wth stackTrace: {}", msg, ex.getStackTrace());
    }
}
