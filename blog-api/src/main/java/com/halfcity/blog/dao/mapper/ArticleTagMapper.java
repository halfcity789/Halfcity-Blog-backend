package com.halfcity.blog.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.halfcity.blog.dao.pojo.Article;
import com.halfcity.blog.dao.pojo.ArticleTag;

import java.util.List;

public interface ArticleTagMapper extends BaseMapper<ArticleTag> {
    List<Article> findArticleByTagId(Long tagId);

    void deleteByArticleId(Long articleId);
}
