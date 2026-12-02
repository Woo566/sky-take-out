package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "套餐管理接口")
@RequestMapping("/admin/setmeal")
@RestController
public class SetmealController {
    @Autowired
    private SetmealService setmealService;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    //新增套餐
    @PostMapping
    @CacheEvict(cacheNames = {"SetmealCache", "SetmealDishCache"}, allEntries = true)
    public Result addSetmeal(@RequestBody SetmealDTO setmealDTO){
        setmealService.addSetmeal(setmealDTO);
        return Result.success();
    }

    //分页查询
    @GetMapping("page")
    public Result pageQuery(SetmealPageQueryDTO setmealPageQueryDTO){
        PageResult pageResult = setmealService.pageQuery(setmealPageQueryDTO);
        return Result.success(pageResult);
    }

    //根据id查询
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id){
        SetmealVO setmealVO = setmealService.getById(id);
        return Result.success(setmealVO);
    }

    //编辑套餐
    @PutMapping
    @CacheEvict(cacheNames = {"SetmealCache", "SetmealDishCache"}, allEntries = true)
    public Result updateSetmeal(@RequestBody SetmealDTO setmealDTO){
        setmealService.update(setmealDTO);
        return Result.success();
    }

    //批量删除套餐
    @DeleteMapping
    @CacheEvict(cacheNames = {"SetmealCache", "SetmealDishCache"}, allEntries = true)
    public Result deleteSetmeal(@RequestParam List<Long> ids){
        setmealService.deleteBatch(ids);
        return Result.success();
    }

    //套餐起售、停售
    @PostMapping("/status/{status}")
    @CacheEvict(cacheNames = {"SetmealCache", "SetmealDishCache"}, allEntries = true)
    public Result starOrStop(@PathVariable Integer status, Long id){
        setmealService.starOrStop(status, id);
        return Result.success();
    }
}