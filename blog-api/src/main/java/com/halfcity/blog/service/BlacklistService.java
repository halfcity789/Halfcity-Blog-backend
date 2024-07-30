package com.halfcity.blog.service;

import java.util.List;

public interface BlacklistService {

    void add(String ip);

    void add(List<String> ips);

    boolean isFound(String ip);

    boolean isFound(List<String> ips);
}
