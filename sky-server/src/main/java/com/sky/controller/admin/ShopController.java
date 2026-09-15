package com.sky.controller.admin;

import com.sky.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/admin/shop")
@RestController("adminShopController")
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;

    @PutMapping("/{status}")
    public Result SetStatus(@PathVariable Integer status) {
        redisTemplate.opsForValue().set("shopStatus", status);
        return  Result.success();
    }

    @GetMapping("/status")
    public Result GetStatus() {
        Integer shopStatus = (Integer) redisTemplate.opsForValue().get("shopStatus");
        if (shopStatus == null) {
            return Result.error("店铺状态不存在");
        }
        return  Result.success(shopStatus);
    }
}
