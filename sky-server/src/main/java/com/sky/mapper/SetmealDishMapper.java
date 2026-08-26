package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.SetmealDish;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SetmealDishMapper {

    //根据菜品id查找套餐
    List<Long> getSetmealIdsByDishIds(List<Long> dishIds);

    //添加套餐菜品
    @AutoFill(value = OperationType.INSERT)
    void insertBatch(List<SetmealDish> list);

    //删除套餐菜品
    @Delete("delete from setmeal_dish where setmeal_id = #{id}")
    void delete(Long id);

    void deleteBatch(List<Long> ids);
}
