package com.halfcity.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.halfcity.blog.dao.mapper.CategoryMapper;
import com.halfcity.blog.dao.pojo.Category;
import com.halfcity.blog.service.CategoryService;
import com.halfcity.blog.vo.CategoryVo;
import com.halfcity.blog.vo.responses.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class CategoryServiceImpl implements CategoryService {
    
    @Autowired
    private CategoryMapper categoryMapper;

    private List<CategoryVo> copyList(List<Category> records) {
        List<CategoryVo> CategoryVoList = new ArrayList<>();
        for (Category record: records) {
            CategoryVoList.add(copy(record));
        }

        return CategoryVoList;
    }

    private CategoryVo copy(Category category) {
        CategoryVo CategoryVo = new CategoryVo();
        BeanUtils.copyProperties(category, CategoryVo);

        return CategoryVo;
    }

    @Override
    public List<CategoryVo> findCategoriesByArticleId(Long articleId) {
        log.info("articleId: {}", articleId);
        List<Category> categoryVoList = categoryMapper.findCategoriesByArticleId(articleId);
        return copyList(categoryVoList);
    }

    @Override
    public Response getHotCategories(int limit) {
        log.info("limit: {}", limit);
        List<Long> hotCategoriesIdList = categoryMapper.findHotCategoryIds(limit);

        if (CollectionUtils.isEmpty(hotCategoriesIdList)) {
            return Response.success("成功获取热门类别列表", Collections.emptyList());
        }
        List<Category> categoryList = categoryMapper.findCategoryByCategoryIds(hotCategoriesIdList);

        return Response.success("成功热门获取类别列表", copyList(categoryList));
    }

    @Override
    public Response getAllCategories() {
        List<Category> categoryList = categoryMapper.selectList(new LambdaQueryWrapper<>());
        if (CollectionUtils.isEmpty(categoryList)) {
            return Response.success("成功获取类别列表", Collections.emptyList());
        }

        return Response.success("成功获取类别列表", copyList(categoryList));
    }

    @Override
    public CategoryVo getCategoryNameByCategoryId(Long categoryId) {
        log.info("categoryId: {}", categoryId);
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Category::getCategoryName);
        queryWrapper.eq(Category::getId, categoryId);
        return copy(categoryMapper.selectOne(queryWrapper));
    }
}
