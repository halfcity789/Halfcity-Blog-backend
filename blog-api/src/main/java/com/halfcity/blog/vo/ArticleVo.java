package com.halfcity.blog.vo;

import lombok.Data;

import java.util.List;

@Data
public class ArticleVo {

    private Long id;

    private String title;

    private String simpleSummary;

    private String imgPath;

    private Integer viewCounts;

    private String createDate;

    private String lastViewDate;

    private ArticleBodyVo body;

    private List<TagVo> tags;

    private List<CategoryVo> categories;

}