package com.halfcity.blog.service.impl;

import com.halfcity.blog.dao.dos.ArticleSearch;
import com.halfcity.blog.dao.mapper.ArticleMapper;
import com.halfcity.blog.dao.pojo.Article;
import com.halfcity.blog.service.CategoryService;
import com.halfcity.blog.service.SearchService;
import com.halfcity.blog.vo.ArticleVo;
import com.halfcity.blog.vo.CategoryVo;
import com.halfcity.blog.vo.ErrorCode;
import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.params.SearchArticleParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SearchServiceImpl implements SearchService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryService categoryService;

    @Override
    public Response searchArticleCategoryByKeyword(SearchArticleParams params) {
        log.info("search params: {}", params);
        if (StringUtils.isBlank(params.getKeyword())) {
            log.warn("keyword is blank");
            return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
        }
        List<ArticleSearch> articles = articleMapper.findArticleByKeyword("%" + params.getKeyword() + "%");
        List<ArticleSearch> articleSearchList = new ArrayList<>();
        for (ArticleSearch article: articles) {
            List<CategoryVo> categoryVoList = categoryService.findCategoriesByArticleId(article.getId());
            article.setCategories(categoryVoList);
            articleSearchList.add(article);
        }

        return Response.success("成功获取搜索内容", articleSearchList);
    }

    @Override
    public Response searchManageArticle(SearchArticleParams params) {
        log.info("search params: {}", params);
        if (StringUtils.isBlank(params.getKeyword())) {
            log.warn("keyword is blank");
            return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
        }
        List<Article> articleList = articleMapper.findManageArticleByKeyword("%" + params.getKeyword() + "%");

        return Response.success("成功获取管理文章", copyList(articleList));
    }

    private List<ArticleVo> copyList(List<Article> records) {
        List<ArticleVo> articleVoList = new ArrayList<>();
        for (Article record: records) {
            articleVoList.add(copy(record));
        }

        return articleVoList;
    }

    private ArticleVo copy(Article article) {
        ArticleVo articleVo = new ArticleVo();
        BeanUtils.copyProperties(article, articleVo);
        articleVo.setCreateDate(new DateTime(article.getCreateDate()).toString("YYYY-MM-dd"));
        articleVo.setLastViewDate(new DateTime(article.getLastViewDate()).toString("YYYY-MM-dd HH:MM:ss"));

        return articleVo;
    }
}
