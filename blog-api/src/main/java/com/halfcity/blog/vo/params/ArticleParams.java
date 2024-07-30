package com.halfcity.blog.vo.params;

import com.halfcity.blog.vo.CategoryVo;
import com.halfcity.blog.vo.TagVo;
import lombok.Data;

import java.util.List;

@Data
public class ArticleParams {

    private String title;

    private String simpleSummary;

    private ArticleBodyParams body;

    private List<CategoryVo> categories;

    private List<TagVo> tags;

    private String imgPath;
}
