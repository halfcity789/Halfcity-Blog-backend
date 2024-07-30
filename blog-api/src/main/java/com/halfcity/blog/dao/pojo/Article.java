package com.halfcity.blog.dao.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Article {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String simpleSummary;

    private String imgPath;

    private Integer viewCounts;

    private Long bodyId;

    private Long createDate;

    private Long LastViewDate;
}
