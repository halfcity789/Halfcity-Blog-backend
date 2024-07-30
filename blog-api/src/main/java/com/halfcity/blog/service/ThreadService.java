package com.halfcity.blog.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.halfcity.blog.dao.mapper.ArticleMapper;
import com.halfcity.blog.dao.pojo.Article;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ThreadService {

    @Async("taskExecutor")
    public void updateArticleViewCount(ArticleMapper articleMapper, Article article) {
        int viewCount = article.getViewCounts();
        Article articleUpdate = new Article();

        articleUpdate.setViewCounts(viewCount + 1);
        articleUpdate.setLastViewDate(System.currentTimeMillis());
        LambdaUpdateWrapper<Article> updateWrapper = new LambdaUpdateWrapper<>();
        // 不知道怎么完美实现自旋锁于是这里使用乐观锁
        // TODO: 使用redis实现以解决异步问题
        updateWrapper.eq(Article::getId, article.getId());
        updateWrapper.eq(Article::getViewCounts, viewCount);

        articleMapper.update(articleUpdate, updateWrapper);
    }

}
