package com.sudhir.hacker.controller;

import com.sudhir.hacker.dto.NewsRecordDto;
import com.sudhir.hacker.service.ServiceWrapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(originPatterns = "*")
@RestController
@RequestMapping("/api/stories")
public class StoryController {
    private final ServiceWrapper serviceWrapper;

    public StoryController(ServiceWrapper serviceWrapper) {
        this.serviceWrapper = serviceWrapper;
    }

    @GetMapping("/")
    public ResponseEntity<List<Long>> getAllTopStoriesIds(@RequestParam(defaultValue = "500", required = false) Integer limit){
        return ResponseEntity.ok(serviceWrapper.getAllTopStoriesIds(limit));
    }

    @GetMapping("/all")
    public ResponseEntity<List<NewsRecordDto>> getAllStories(){
        return ResponseEntity.ok(serviceWrapper.getAllTopStoriesDetails(null, null, null, null));
    }

    @GetMapping("/top")
    public ResponseEntity<List<NewsRecordDto>> getAllTopStoriesDetails(@RequestParam(defaultValue = "10") Integer limit,
                                                                       @RequestParam(required = false) Integer minScore,
                                                                       @RequestParam(required = false) String fromDate,
                                                                       @RequestParam(required = false) String toDate){
        return ResponseEntity.ok(serviceWrapper.getAllTopStoriesDetails(limit < 100 ? 100 : limit, minScore, fromDate, toDate));
    }

    @GetMapping("/latest")
    public ResponseEntity<List<NewsRecordDto>> getAllLatestStories(){
        return ResponseEntity.ok(serviceWrapper.getLatestStoriesDetails(null, null, null, null));
    }

    @GetMapping("/toplatest")
    public ResponseEntity<List<NewsRecordDto>> getAllTopLatestStoriesDetails(@RequestParam(defaultValue = "10") Integer limit,
                                                                       @RequestParam(required = false) Integer minScore,
                                                                       @RequestParam(required = false) String fromDate,
                                                                       @RequestParam(required = false) String toDate){
        return ResponseEntity.ok(serviceWrapper.getLatestStoriesDetails(limit < 100 ? 100 : limit, minScore, fromDate, toDate));
    }

    @GetMapping("/byid")
    public ResponseEntity<NewsRecordDto> findStoriesById(@RequestParam Long id){
        return ResponseEntity.ok(serviceWrapper.getNewsRecordById(id));
    }
}
