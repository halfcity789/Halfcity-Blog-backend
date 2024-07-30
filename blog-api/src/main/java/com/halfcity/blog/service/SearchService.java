package com.halfcity.blog.service;

import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.SearchArticleParams;

public interface SearchService {
    Response searchArticleCategoryByKeyword(SearchArticleParams param);

    Response searchManageArticle(SearchArticleParams param);
}
