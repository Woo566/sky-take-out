package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AddressBookMapper {

    //新增地址
    void insert(AddressBook addressBook);

    //查询地址列表
    @Select("select * from address_book where user_id = #{userId}")
    List<AddressBook> list(Long userId);

    //更新地址
    void update(AddressBook addressBook);

    //根据id查询地址
    @Select("select * from address_book where id = #{id}")
    AddressBook findById(Long id);

    //根据id删除地址
    void deleteById(Long id);

    //根据用户id查询默认地址
    @Select("select * from address_book where user_id = #{userId} and is_default = 1")
    AddressBook findDefault(Long userId);

    //根据用户id更新默认地址
    void updateDefaultByUserId(@Param("userId") Long userId, @Param("isDefault") Integer isDefault);
}