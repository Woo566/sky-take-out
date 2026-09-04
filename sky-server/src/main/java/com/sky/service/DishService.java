package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {
    //添加菜品
    void add(DishDTO dishDTO);

    //分页查询
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    //根据id查询
    DishVO findById(Long id);

    //删除菜品
    void delete(List<Long> ids);

    //起售，挺售菜品
    void starOrStop(Integer status, Long id);

    //编辑菜品
    void update(DishDTO dishDTO);

    //根据分类id查询菜品
    List<Dish> list(Long categoryId);

    /**
     * 条件查询菜品和口味
     */
    List<DishVO> listWithFlavor(Dish dish);
}
