package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface DishFlavorMapper {
    //批量添加口味
    void insertBatch(List<DishFlavor> dishFlavors);

    //删除口味
    @Delete("delete from dish_flavor where dish_id= #{dishId}")
    void delete(Long dishId);
}
