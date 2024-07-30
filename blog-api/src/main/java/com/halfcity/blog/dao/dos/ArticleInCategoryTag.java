package com.halfcity.blog.dao.dos;

import com.halfcity.blog.dao.pojo.Article;
import lombok.Data;

import java.util.List;

@Data
public class ArticleInCategoryTag {
    private String title;

    private List<Article> articles;
}
