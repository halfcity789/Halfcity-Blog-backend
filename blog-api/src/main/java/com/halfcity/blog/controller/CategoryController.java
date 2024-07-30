package com.halfcity.blog.controller;

import com.halfcity.blog.service.CategoryService;
import com.halfcity.blog.vo.responses.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/HotCategories")
    public Response getHotCategories() {
        int limit = 11;
        return categoryService.getHotCategories(limit);
    }

    @GetMapping("/AllCategories")
    public Response getAllCategories() {
        return categoryService.getAllCategories();
    }
}
