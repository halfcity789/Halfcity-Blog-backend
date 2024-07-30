package com.halfcity.blog.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.halfcity.blog.dao.pojo.Article;
import com.halfcity.blog.dao.pojo.ArticleCategory;

import java.util.List;

public interface ArticleCategoryMapper extends BaseMapper<ArticleCategory> {
    List<Article> findArticleByCategoryId(Long categoryId);

    void deleteByArticleId(Long articleId);
}
