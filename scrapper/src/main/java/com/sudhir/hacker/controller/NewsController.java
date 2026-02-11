package com.sudhir.hacker.controller;

import com.sudhir.hacker.dto.NewsRecordDto;
import com.sudhir.hacker.service.ServiceWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {
    private final ServiceWrapper serviceWrapper;

    public NewsController(ServiceWrapper serviceWrapper) {
        this.serviceWrapper = serviceWrapper;
    }

    @GetMapping("/")
    public String greet(){
        return "It's working!";
    }

    @GetMapping("/topstories")
    public ResponseEntity<List<Long>> getAllTopStoriesIds(@RequestParam(defaultValue = "500", required = false) Integer limit){
        return ResponseEntity.ok(serviceWrapper.getAllTopStoriesIds(limit));
    }

    @GetMapping("/topstoriesdetails")
    public ResponseEntity<List<NewsRecordDto>> getAllTopStoriesDetails(@RequestParam(defaultValue = "10") Integer limit){
        return ResponseEntity.ok(serviceWrapper.getAllTopStoriesDetails(limit));
    }

    @GetMapping("/topstories/{id}")
    public ResponseEntity<NewsRecordDto> findStoriesById(@PathVariable Long id){
        return ResponseEntity.ok(serviceWrapper.getNewsRecordById(id));
    }
}
