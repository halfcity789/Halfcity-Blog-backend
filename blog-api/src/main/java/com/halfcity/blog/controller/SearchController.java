package com.halfcity.blog.controller;

import com.halfcity.blog.service.SearchService;
import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.SearchArticleParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @PostMapping("/article")
    public Response searchArticle(@RequestBody SearchArticleParams param) {
        return searchService.searchArticleCategoryByKeyword(param);
    }

    @PostMapping("/manageArticle")
    public Response searchManageArticle(@RequestBody SearchArticleParams param) {
        return searchService.searchManageArticle(param);
    }
}
