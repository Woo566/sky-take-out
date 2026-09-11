package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    //添加菜品
    @AutoFill(value = OperationType.INSERT)
    void insert(Dish dish);

    //分页查询
    List<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    //根据id查询
    DishVO findById(Long id);

    //删除菜品
    void delete(List<Long> ids);

    //批量删除口味
    void deleteFlavorByDishIds(List<Long> ids);

    //编辑菜品
    @AutoFill(value = OperationType.UPDATE)
    void update(Dish dish);

    //根据分类id和状态查询菜品
    List<Dish> list(Dish dish);

    //根据菜品id查询对应的口味
    List<DishFlavor> getByDishId(Long dishId);

    /**
     * 根据条件统计菜品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}