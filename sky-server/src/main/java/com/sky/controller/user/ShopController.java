package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "C端-店铺接口")
@Slf4j
@RestController("userShopController")
@RequestMapping("/user/shop")
public class ShopController {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @GetMapping("/status")
    public Result GetStatus() {
        String shopStatus = stringRedisTemplate.opsForValue().get("shopStatus");
        log.info("shopStatus:{}", shopStatus);
        return  Result.success(shopStatus != null ? Integer.valueOf(shopStatus) : null);
    }

}