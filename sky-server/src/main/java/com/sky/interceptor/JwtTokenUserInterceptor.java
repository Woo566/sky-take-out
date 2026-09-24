package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Jwt令牌拦截器（用户端）
 * 作用：校验用户请求携带的JWT令牌，解析出用户id存入当前线程上下文
 * 未携带token / token过期 / token非法，直接返回401未授权
 */
@Component
@Slf4j
public class JwtTokenUserInterceptor implements HandlerInterceptor {

    // jwt配置参数，从yml读取token名称、秘钥
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 前置拦截，controller方法执行之前执行
     * @param request 请求对象
     * @param response 响应对象
     * @param handler 处理器对象
     * @return true放行；false拦截
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 判断是否为Controller方法，不是（静态资源等）直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 从请求头获取jwt令牌
        String token = request.getHeader(jwtProperties.getUserTokenName());

        try {
            log.info("jwt校验:{}", token);
            // 使用秘钥解析token，获取载荷claims
            Claims claims = JwtUtil.parseJWT(jwtProperties.getUserSecretKey(), token);
            // 从载荷中取出用户id
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.USER_ID).toString());
            // 将当前登录用户id存入ThreadLocal上下文，供后续业务使用
            BaseContext.setCurrentId(userId);
            log.info("当前用户id：{}", userId);
            // 校验通过，放行
            return true;
        } catch (Exception ex) {
            // 解析异常：token不存在、过期、篡改，返回401未授权
            response.setStatus(401);
            return false;
        }
    }

    /**
     * 视图渲染完成后执行，请求结束之前
     * 清理ThreadLocal，防止内存泄漏
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 移除当前线程保存的用户id
        BaseContext.removeCurrentId();
    }
}
