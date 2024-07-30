package com.halfcity.blog.dao.dos;

import lombok.Data;

@Data
public class ArchiveArticle {

    private Long articleId;

    private String title;

    private Integer month;

    private Integer day;

}
