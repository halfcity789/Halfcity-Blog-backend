package com.halfcity.blog.controller;

import com.halfcity.blog.service.TagService;
import com.halfcity.blog.vo.responses.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tag")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping("/HotTags")
    public Response getHotTags() {
        int limit = 15;
        return tagService.getHotTags(limit);
    }

    @GetMapping("/AllTags")
    public Response getAllTags() {
        return tagService.getAllTags();
    }
}
