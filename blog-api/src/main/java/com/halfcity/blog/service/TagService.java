package com.halfcity.blog.service;

import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.TagVo;

import java.util.List;

public interface TagService {

    List<TagVo> findTagsByArticleId(Long articleId);

    Response getHotTags(int limit);

    Response getAllTags();

    TagVo getTagNameByTagId(Long tagId);
}
