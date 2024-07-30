package com.halfcity.blog.service;

import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.ArticleDeleteParams;
import com.halfcity.blog.vo.params.ArticleParams;
import com.halfcity.blog.vo.params.ArticleUpdateParams;
import com.halfcity.blog.vo.params.PageParams;

public interface ArticleService {

    Response listArticle(PageParams pageParams);

    Response listArchives();

    Response listArchiveDetails();

    Response findArticleById(Long articleId, boolean isTag, boolean isBody, boolean isUpdate);

    Response publish(ArticleParams articleParams);

    Response findArticleByCategoryId(Long categoryId);

    Response findArticleByTagId(Long tagId);

    Response getManageArticles();

    Response update(ArticleUpdateParams articleUpdateParams);

    Response delete(ArticleDeleteParams articleDeleteParams);
}
