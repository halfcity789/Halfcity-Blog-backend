package com.halfcity.blog.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.halfcity.blog.dao.dos.ArchiveArticle;
import com.halfcity.blog.dao.dos.ArticleSearch;
import com.halfcity.blog.dao.dos.HomeArchive;
import com.halfcity.blog.dao.pojo.Article;

import java.util.List;

public interface ArticleMapper extends BaseMapper<Article> {
    List<HomeArchive> listArchives();

    List<ArchiveArticle> findArticleByYear(Integer year);

    List<ArticleSearch> findArticleByKeyword(String keyword);

    List<Article> findManageArticleByKeyword(String keyword);
}
