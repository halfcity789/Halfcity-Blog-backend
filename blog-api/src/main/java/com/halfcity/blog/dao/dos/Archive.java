package com.halfcity.blog.dao.dos;

import lombok.Data;

import java.util.List;

@Data
public class Archive {

    private Integer year;

    private Integer count;

    private List<ArchiveArticle> archiveArticleList;
}
