package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

@Api(tags = "店铺管理接口")
@RequestMapping("/admin/shop")
@RestController("adminShopController")
public class ShopController {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @PutMapping("/{status}")
    public Result SetStatus(@PathVariable Integer status) {
        stringRedisTemplate.opsForValue().set("shopStatus", String.valueOf(status));
        return  Result.success();
    }

    @GetMapping("/status")
    public Result GetStatus() {
        String shopStatus = stringRedisTemplate.opsForValue().get("shopStatus");
        if (shopStatus == null) {
            return Result.error("店铺状态不存在");
        }
        return  Result.success(Integer.valueOf(shopStatus));
    }
}