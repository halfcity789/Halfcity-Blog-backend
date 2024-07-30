package com.halfcity.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.halfcity.blog.dao.dos.*;
import com.halfcity.blog.dao.mapper.ArticleBodyMapper;
import com.halfcity.blog.dao.mapper.ArticleCategoryMapper;
import com.halfcity.blog.dao.mapper.ArticleMapper;
import com.halfcity.blog.dao.mapper.ArticleTagMapper;
import com.halfcity.blog.dao.pojo.Article;
import com.halfcity.blog.dao.pojo.ArticleBody;
import com.halfcity.blog.dao.pojo.ArticleCategory;
import com.halfcity.blog.dao.pojo.ArticleTag;
import com.halfcity.blog.service.ArticleService;
import com.halfcity.blog.service.CategoryService;
import com.halfcity.blog.service.TagService;
import com.halfcity.blog.service.ThreadService;
import com.halfcity.blog.vo.*;
import com.halfcity.blog.vo.params.ArticleDeleteParams;
import com.halfcity.blog.vo.params.ArticleParams;
import com.halfcity.blog.vo.params.ArticleUpdateParams;
import com.halfcity.blog.vo.params.PageParams;
import com.halfcity.blog.vo.responses.Response;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleCategoryMapper articleCategoryMapper;
    @Autowired
    private ArticleTagMapper articleTagMapper;
    @Autowired
    private ArticleBodyMapper articleBodyMapper;
    @Autowired
    private TagService tagService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ThreadService threadService;

    @Override
    public Response listArticle(PageParams pageParams) {
        log.info("params: {}", pageParams);

        Page<Article> page = new Page<>(pageParams.getPage(), pageParams.getPageSize());
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Article::getCreateDate);

        Page<Article> articlePage = articleMapper.selectPage(page, queryWrapper);
        List<Article> records = articlePage.getRecords();

        List<ArticleVo> articleVoList = copyList(records);

        return Response.success("成功获得博客列表", articleVoList);
    }

    @Override
    public Response listArchives() {
        List<HomeArchive> homeArchiveList = articleMapper.listArchives();

        return Response.success("成功获取首页归档列表", homeArchiveList);
    }

    @Override
    public Response listArchiveDetails() {
        List<HomeArchive> yearArchiveList = articleMapper.listArchives();
        List<Archive> archiveList = new ArrayList<>();
        for (HomeArchive yearArchive : yearArchiveList) {
            Archive archive = new Archive();
            archive.setYear(yearArchive.getYear());
            archive.setCount(yearArchive.getCount());
            archive.setArchiveArticleList(articleMapper.findArticleByYear(yearArchive.getYear()));
            archiveList.add(archive);
        }

        return Response.success("成功获取归档列表", archiveList);
    }

    @Override
    public Response findArticleById(Long articleId, boolean isTag, boolean isBody, boolean isUpdate) {
        log.info("articleId: {}", articleId);
        log.info("isTag: {}", isTag);
        log.info("isBody: {}", isBody);
        log.info("isUpdate: {}", isUpdate);
        Article article = articleMapper.selectById(articleId);
        ArticleVo articleVo = copy(article, isTag, isBody);

        if (!isUpdate) {
            threadService.updateArticleViewCount(articleMapper, article);
        }

        return Response.success("成功获取文章", articleVo);
    }

    @Override
    public Response publish(ArticleParams articleParams) {
        log.info("article to publish: {}", articleParams.getTitle());
        Article article = new Article();
        article.setTitle(articleParams.getTitle());
        article.setSimpleSummary(articleParams.getSimpleSummary());
        article.setCreateDate(System.currentTimeMillis());
        article.setLastViewDate(System.currentTimeMillis());
        article.setImgPath(articleParams.getImgPath());
        article.setViewCounts(0);
        articleMapper.insert(article);
        Long articleId = article.getId();

        List<TagVo> tags = articleParams.getTags();
        List<CategoryVo> categories = articleParams.getCategories();
        if (!insertCategoriesTags(categories, tags, articleId)) {
            return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
        }

        ArticleBody articleBody = new ArticleBody();
        articleBody.setArticleId(articleId);
        articleBody.setContent(articleParams.getBody().getContent());
        articleBodyMapper.insert(articleBody);
        article.setBodyId(articleBody.getId());
        articleMapper.updateById(article);

        return Response.success("成功发布文章", null);
    }

    @Override
    public Response findArticleByCategoryId(Long categoryId) {
        log.info("categoryId: {}", categoryId);
        ArticleInCategoryTag articleList = new ArticleInCategoryTag();
        articleList.setTitle(categoryService.getCategoryNameByCategoryId(categoryId).getCategoryName());
        articleList.setArticles(articleCategoryMapper.findArticleByCategoryId(categoryId));
        return Response.success("成功获取文章", articleList);
    }

    @Override
    public Response findArticleByTagId(Long tagId) {
        log.info("tagId: {}", tagId);
        ArticleInCategoryTag articleList = new ArticleInCategoryTag();
        articleList.setTitle(tagService.getTagNameByTagId(tagId).getTagName());
        articleList.setArticles(articleTagMapper.findArticleByTagId(tagId));
        return Response.success("成功获取文章", articleList);
    }

    @Override
    public Response getManageArticles() {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Article::getCreateDate);
        List<Article> articleList = articleMapper.selectList(queryWrapper);

        return Response.success("成功获取管理文章", copyList(articleList));
    }

    @Override
    public Response update(ArticleUpdateParams articleParams) {
        log.info("article to update: {}", articleParams.getId());
        Long articleId = articleParams.getId();
        Article article = new Article();
        article.setId(articleId);
        article.setTitle(articleParams.getTitle());
        article.setImgPath(articleParams.getImgPath());

        LambdaQueryWrapper<ArticleBody> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ArticleBody::getId);
        queryWrapper.eq(ArticleBody::getArticleId, articleId);
        ArticleBody articleBody = new ArticleBody();
        articleBody.setId(articleBodyMapper.selectOne(queryWrapper).getId());
        articleBody.setContent(articleParams.getBody().getContent());
        articleBody.setArticleId(articleId);
        article.setBodyId(articleBody.getId());
        articleBodyMapper.updateById(articleBody);
        articleMapper.updateById(article);

        List<TagVo> tags = articleParams.getTags();
        List<CategoryVo> categories = articleParams.getCategories();
        if (articleParams.isChangeTags()) {
            if (tags == null) {
                log.warn("tags is null");
                return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
            }else {
                articleTagMapper.deleteByArticleId(articleId);
                insertTags(tags, articleId);
            }
        }
        if (articleParams.isChangeCategories()) {
            if (categories == null) {
                log.warn("categories is null");
                return Response.fail(ErrorCode.PARAMS_ERROR.getCode(), ErrorCode.PARAMS_ERROR.getMessage());
            }else {
                articleCategoryMapper.deleteByArticleId(articleId);
                insertCategories(categories, articleId);
            }
        }

        return Response.success("成功更新文章", null);
    }

    @Override
    public Response delete(ArticleDeleteParams articleDeleteParams) {
        log.info("article delete params: {}", articleDeleteParams);
        Long articleId = articleDeleteParams.getArticleId();
        articleMapper.deleteById(articleId);
        articleCategoryMapper.deleteByArticleId(articleId);
        articleTagMapper.deleteByArticleId(articleId);
        articleBodyMapper.deleteByArticleId(articleId);

        return Response.success("成功删除文章", null);
    }

    private List<ArticleVo> copyList(List<Article> records) {
        List<ArticleVo> articleVoList = new ArrayList<>();
        for (Article record: records) {
            articleVoList.add(copy(record, false, false));
        }

        return articleVoList;
    }

    private ArticleVo copy(Article article, boolean isTag, boolean isBody) {
        ArticleVo articleVo = new ArticleVo();
        BeanUtils.copyProperties(article, articleVo);

        articleVo.setCreateDate(new DateTime(article.getCreateDate()).toString("YYYY-MM-dd"));
        articleVo.setLastViewDate(new DateTime(article.getLastViewDate()).toString("YYYY-MM-dd HH:MM:ss"));

        Long articleId = article.getId();
        articleVo.setCategories(categoryService.findCategoriesByArticleId(articleId));
        if (isTag) {
            articleVo.setTags(tagService.findTagsByArticleId(articleId));
        }
        if (isBody) {
            articleVo.setBody(findArticleBodyById(article.getBodyId()));
        }

        return articleVo;
    }

    private ArticleBodyVo findArticleBodyById(Long bodyId) {
        log.info("bodyId: {}", bodyId);
        ArticleBody articleBody = articleBodyMapper.selectById(bodyId);
        ArticleBodyVo articleBodyVo = new ArticleBodyVo();
        articleBodyVo.setContent(articleBody.getContent());

        return articleBodyVo;
    }

    private boolean insertCategoriesTags(List<CategoryVo> categories, List<TagVo> tags, Long articleId) {
        if (categories == null) {
            log.warn("categories is null");
            return false;
        }else if (tags == null) {
            log.warn("tags is null");
            return false;
        }else if (articleId == null) {
            log.warn("articleId is null");
            return false;
        }else {
            insertTags(tags, articleId);
            insertCategories(categories, articleId);

            return true;
        }
    }

    private void insertCategories(List<CategoryVo> categories, Long articleId) {
        for (CategoryVo category : categories) {
            ArticleCategory articleCategory = new ArticleCategory();
            articleCategory.setCategoryId(category.getId());
            articleCategory.setArticleId(articleId);
            articleCategoryMapper.insert(articleCategory);
        }
    }

    private void insertTags(List<TagVo> tags, Long articleId) {
        for (TagVo tag : tags) {
            ArticleTag articleTag = new ArticleTag();
            articleTag.setTagId(tag.getId());
            articleTag.setArticleId(articleId);
            articleTagMapper.insert(articleTag);
        }
    }
}
