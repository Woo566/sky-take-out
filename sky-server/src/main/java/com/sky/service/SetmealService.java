package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {

    //添加套餐
    void addSetmeal(SetmealDTO setmealDTO);

    //分页查询
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    //根据id查找套餐
    SetmealVO getById(Long id);

    //套餐起售、停售
    void starOrStop(Integer status, Long id);

    //编辑套餐
    void update(SetmealDTO setmealDTO);

    //批量删除
    void deleteBatch(List<Long> ids);
}
