package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("admin/dish")
public class DishController {
    @Autowired
    private DishService dishService;

    //添加菜品
    @PostMapping
    public Result addDish(@RequestBody DishDTO dishDTO){
        dishService.add(dishDTO);
        return null;
    }

    //分页查询
    @GetMapping("/page")
    public Result pageQuery(DishPageQueryDTO dishPageQueryDTO){
        PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    //根据id查询
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id){
        DishVO dishVO = dishService.findById(id);
        return Result.success(dishVO);
    }
    //删除菜品
    @DeleteMapping
    public Result delete(@RequestParam List<Long> ids){
        dishService.delete(ids);
        return Result.success();
    }

    //起售，挺售菜品
    @PostMapping("/status/{status}")
    public Result starOrStop(@PathVariable Integer status,@RequestParam Long id) {
        dishService.starOrStop(status,id);
        return Result.success();
    }

    //编辑菜品
    @PutMapping
    public Result updateDish(@RequestBody DishDTO dishDTO){
        dishService.update(dishDTO);
        return Result.success();
    }

    //根据分类id查询菜品
    @GetMapping("list")
    public Result list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        return  Result.success(list);
    }
}
