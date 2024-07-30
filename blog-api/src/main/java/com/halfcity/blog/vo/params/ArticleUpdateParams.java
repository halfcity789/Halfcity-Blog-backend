package com.halfcity.blog.vo.params;

import com.halfcity.blog.vo.CategoryVo;
import com.halfcity.blog.vo.TagVo;
import lombok.Data;

import java.util.List;

@Data
public class ArticleUpdateParams {

    private Long id;

    private boolean isChangeTags;

    private boolean isChangeCategories;

    private String title;

    private String simpleSummary;

    private ArticleBodyParams body;

    private List<CategoryVo> categories;

    private List<TagVo> tags;

    private String imgPath;
}
