package com.halfcity.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.halfcity.blog.dao.mapper.TagMapper;
import com.halfcity.blog.dao.pojo.Tag;
import com.halfcity.blog.service.TagService;
import com.halfcity.blog.vo.responses.Response;
import com.halfcity.blog.vo.TagVo;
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
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    private List<TagVo> copyList(List<Tag> records) {
        List<TagVo> tagVoList = new ArrayList<>();
        for (Tag record: records) {
            tagVoList.add(copy(record));
        }

        return tagVoList;
    }

    private TagVo copy(Tag tag) {
        TagVo tagVo = new TagVo();
        BeanUtils.copyProperties(tag, tagVo);

        return tagVo;
    }

    @Override
    public List<TagVo> findTagsByArticleId(Long articleId) {
        log.info("articleId: {}", articleId);
        List<Tag> tagList = tagMapper.findTagsByArticleId(articleId);
        return copyList(tagList);
    }

    @Override
    public Response getHotTags(int limit) {
        log.info("limit: {}", limit);
        List<Long> hotTagsIdList = tagMapper.findHotTagIds(limit);

        if (CollectionUtils.isEmpty(hotTagsIdList)) {
            return Response.success("成功获得热门标签列表", Collections.emptyList());
        }
        List<Tag> tagList = tagMapper.findTagsByTagIds(hotTagsIdList);

        return Response.success("成功获得热门标签列表", copyList(tagList));
    }

    @Override
    public Response getAllTags() {
        List<Tag> tagList = tagMapper.selectList(new LambdaQueryWrapper<>());
        if (CollectionUtils.isEmpty(tagList)) {
            return Response.success("成功获取类别列表", Collections.emptyList());
        }

        return Response.success("成功获取类别列表", copyList(tagList));
    }

    @Override
    public TagVo getTagNameByTagId(Long tagId) {
        log.info("tagId: {}", tagId);
        LambdaQueryWrapper<Tag> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Tag::getTagName);
        queryWrapper.eq(Tag::getId, tagId);
        return copy(tagMapper.selectOne(queryWrapper));
    }

}
