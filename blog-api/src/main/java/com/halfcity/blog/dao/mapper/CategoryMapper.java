package com.halfcity.blog.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.halfcity.blog.dao.pojo.Category;

import java.util.List;

public interface CategoryMapper extends BaseMapper<Category> {

    List<Category> findCategoriesByArticleId(Long articleId);

    List<Long> findHotCategoryIds(int limit);

    List<Category> findCategoryByCategoryIds(List<Long> hotCategoriesIdList);
}
