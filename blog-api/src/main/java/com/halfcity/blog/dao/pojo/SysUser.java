package com.halfcity.blog.dao.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SysUser {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String username;

    private Integer admin;

    private Long createDate;

    private String email;

    private Long lastLoginDate;

    private String nickname;

    private String password;

    private String status;
}
