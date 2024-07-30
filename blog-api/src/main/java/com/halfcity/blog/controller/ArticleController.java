package com.halfcity.blog.controller;

import com.halfcity.blog.service.ArticleService;
import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.ArticleDeleteParams;
import com.halfcity.blog.vo.params.ArticleParams;
import com.halfcity.blog.vo.params.ArticleUpdateParams;
import com.halfcity.blog.vo.params.PageParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping("/ListArticles")
    public Response listArticles(@RequestBody PageParams pageParams) {
        return articleService.listArticle(pageParams);
    }

    @GetMapping("/ListArchives")
    public Response listArchives() {
        return articleService.listArchives();
    }

    @PostMapping("/GetManageArticles")
    public Response getAllArticles() {
        return articleService.getManageArticles();
    }

    @PostMapping("/ListArchiveDetails")
    public Response listArchiveDetails() {
        return articleService.listArchiveDetails();
    }

    @PostMapping("/view/{id}")
    public Response findArticleById(@PathVariable("id") Long articleId) {
        return articleService.findArticleById(articleId, true, true, false);
    }

    @PostMapping("/view/update/{id}")
    public Response findArticleByIdForUpdate(@PathVariable("id") Long articleId) {
        return articleService.findArticleById(articleId, true, true, true);
    }

    @PostMapping("/category/{id}")
    public Response listArticleByCategoryId(@PathVariable("id") Long categoryId) {
        return articleService.findArticleByCategoryId(categoryId);
    }

    @PostMapping("/tag/{id}")
    public Response listArticleByTagId(@PathVariable("id") Long tagId) {
        return articleService.findArticleByTagId(tagId);
    }

    @PostMapping("/Publish")
    public Response publishArticle(@RequestBody ArticleParams articleParams) {
        return articleService.publish(articleParams);
    }

    @PostMapping("/Update")
    public Response updateArticle(@RequestBody ArticleUpdateParams articleUpdateParams) {
        return articleService.update(articleUpdateParams);
    }

    @PostMapping("/Delete")
    public Response deleteArticle(@RequestBody ArticleDeleteParams articleDeleteParams) {
        return articleService.delete(articleDeleteParams);
    }
}
