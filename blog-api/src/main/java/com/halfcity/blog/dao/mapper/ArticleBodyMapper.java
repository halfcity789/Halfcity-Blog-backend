package com.halfcity.blog.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.halfcity.blog.dao.pojo.ArticleBody;

public interface ArticleBodyMapper extends BaseMapper<ArticleBody> {
    void deleteByArticleId(Long articleId);
}
