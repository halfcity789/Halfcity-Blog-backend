package com.halfcity.blog.service;

import com.halfcity.blog.vo.CategoryVo;
import com.halfcity.blog.vo.responses.Response;

import java.util.List;

public interface CategoryService {

    List<CategoryVo> findCategoriesByArticleId(Long articleId);

    Response getHotCategories(int limit);

    Response getAllCategories();

    CategoryVo getCategoryNameByCategoryId(Long categoryId);
}
