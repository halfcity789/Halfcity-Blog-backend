package com.halfcity.blog.handler;

import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@Getter
@Setter
public class MeltdownHandler {
    private final ApplicationContext applicationContext;
    private final AtomicBoolean isShuttingDown = new AtomicBoolean(false);
    private final Set<Integer> blockedPorts = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<String> disabledEndpoints = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<String> disabledComponents = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @Autowired
    public MeltdownHandler(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 临时关闭特定网络端口
     * @param port 要关闭的端口号
     * @return 操作是否成功
     */
    public boolean blockPort(int port) {
        try {
            // 尝试绑定端口以确保它没有被使用
            ServerSocket socket = new ServerSocket(port);
            socket.close();

            // 记录被阻断的端口
            blockedPorts.add(port);

            // 在实际环境中，这里可能需要调用操作系统的防火墙规则
            // 例如执行: iptables -A INPUT -p tcp --dport {port} -j DROP

            return true;
        } catch (IOException e) {
            // 端口可能已被占用或无权访问
            return false;
        }
    }

    /**
     * 恢复被关闭的网络端口
     * @param port 要恢复的端口号
     * @return 操作是否成功
     */
    public boolean unblockPort(int port) {
        if (blockedPorts.remove(port)) {
            // 在实际环境中，这里需要移除防火墙规则
            // 例如执行: iptables -D INPUT -p tcp --dport {port} -j DROP
            return true;
        }
        return false;
    }

    /**
     * 临时停止特定接口的服务
     * @param endpointPattern 接口路径模式（如 "/api/sensitive/**"）
     */
    public void disableEndpoint(String endpointPattern) {
        disabledEndpoints.add(endpointPattern);
    }

    /**
     * 恢复特定接口的服务
     * @param endpointPattern 接口路径模式
     */
    public void enableEndpoint(String endpointPattern) {
        disabledEndpoints.remove(endpointPattern);
    }

    /**
     * 检查特定接口是否被禁用
     * @param request 当前HTTP请求
     * @return 接口是否被禁用
     */
    public boolean isEndpointDisabled(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();

        // 移除上下文路径
        if (contextPath != null && requestUri.startsWith(contextPath)) {
            requestUri = requestUri.substring(contextPath.length());
        }

        // 检查是否匹配任何禁用模式
        for (String pattern : disabledEndpoints) {
            if (matchesPattern(requestUri, pattern)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 简单的模式匹配（实际应用中可使用Spring的AntPathMatcher）
     */
    private boolean matchesPattern(String path, String pattern) {
        // 简化实现，实际应使用更完整的模式匹配
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return path.startsWith(prefix);
        }
        return path.equals(pattern);
    }

    /**
     * 临时停止特定组件的运行
     * @param componentName 组件名称（Bean名称或类名）
     */
    public void disableComponent(String componentName) {
        disabledComponents.add(componentName);
    }

    /**
     * 恢复特定组件的运行
     * @param componentName 组件名称
     */
    public void enableComponent(String componentName) {
        disabledComponents.remove(componentName);
    }

    /**
     * 检查组件是否被禁用
     * @param componentName 组件名称
     * @return 组件是否被禁用
     */
    public boolean isComponentDisabled(String componentName) {
        return disabledComponents.contains(componentName);
    }

    /**
     * 优雅地终止Spring Boot应用程序
     * 会触发@PreDestroy方法和Spring的优雅关闭流程
     */
    public void meltdownLight() {
        if (isShuttingDown.compareAndSet(false, true)) {
            new Thread(() -> {
                try {
                    // 等待当前请求处理完成
                    Thread.sleep(1000);

                    // 优雅关闭Spring应用上下文
                    SpringApplication.exit(applicationContext, () -> 0);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    /**
     * 强制终止程序运行
     * 立即终止JVM，不执行清理操作
     * @param statusCode 退出状态码
     */
    public void meltdown(int statusCode) {
        Runtime.getRuntime().halt(statusCode);
    }

    /**
     * 综合应急响应方法
     * 根据威胁级别执行不同的应急操作
     * @param threatLevel 威胁级别（1-5，5为最高）
     * @param details 威胁详细信息
     */
    public void triggerMeltdown(int threatLevel, String details) {
        // 记录安全事件
        logSecurityEvent(threatLevel, details);

        // 根据威胁级别执行相应操作
        switch (threatLevel) {
            case 1: // 低级别威胁
                // 仅记录日志，不采取行动
                break;

            case 2: // 中低级别威胁
                // 禁用相关接口
                disableAffectedEndpoints(details);
                break;

            case 3: // 中级别威胁
                // 禁用相关接口和组件
                disableAffectedEndpoints(details);
                disableAffectedComponents(details);
                break;

            case 4: // 高级别威胁
                // 禁用相关接口、组件和端口
                disableAffectedEndpoints(details);
                disableAffectedComponents(details);
                blockAffectedPorts(details);
                break;

            case 5: // 严重威胁
                // 完全关闭服务
                meltdownLight();
                break;

            default:
                // 未知级别，按中级威胁处理
                disableAffectedEndpoints(details);
                disableAffectedComponents(details);
        }
    }

    /**
     * 记录安全事件
     */
    private void logSecurityEvent(int level, String details) {
        // 这里应该实现完整的安全事件日志记录
        // 包括时间、级别、详情、请求信息等
        System.err.println("SECURITY ALERT [Level " + level + "]: " + details);

        // 获取当前请求信息（如果有）
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();

            System.err.println("Request from: " + request.getRemoteAddr() +
                    ", URL: " + request.getRequestURL());
        } catch (IllegalStateException e) {
            // 不在Web请求上下文中
            System.err.println("Event occurred outside of Web request context");
        }
    }

    /**
     * 根据威胁详情禁用受影响的接口
     */
    private void disableAffectedEndpoints(String details) {
        // 这里应该根据威胁详情分析需要禁用的接口
        // 简化实现：禁用所有敏感API
        disableEndpoint("/api/admin/**");
        disableEndpoint("/api/user/privileged/**");
    }

    /**
     * 根据威胁详情禁用受影响的组件
     */
    private void disableAffectedComponents(String details) {
        // 这里应该根据威胁详情分析需要禁用的组件
        // 简化实现：禁用数据导出功能
        disableComponent("dataExporter");
        disableComponent("reportGenerator");
    }

    /**
     * 根据威胁详情禁用受影响的端口
     */
    private void blockAffectedPorts(String details) {
        // 这里应该根据威胁详情分析需要禁用的端口
        // 简化实现：禁用管理端口
        blockPort(8081); // 假设管理端口是8081
    }

    /**
     * 应用关闭前的清理工作
     */
    @PreDestroy
    public void cleanup() {
        // 恢复所有被阻断的端口
        for (int port : new ArrayList<>(blockedPorts)) {
            unblockPort(port);
        }
    }
}
