package com.halfcity.blog.dao.dos;

import com.halfcity.blog.dao.pojo.Article;
import com.halfcity.blog.vo.CategoryVo;
import lombok.Data;

import java.util.List;

@Data
public class ArticleSearch {

    private Long id;

    private String title;

    private List<CategoryVo> categories;
}
