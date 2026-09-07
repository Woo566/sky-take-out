package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AddressBookMapper {

    void insert(AddressBook addressBook);

    @Select("select * from address_book where user_id = #{userId}")
    List<AddressBook> list(Long userId);

    void update(AddressBook addressBook);

    @Select("select * from address_book where id = #{id}")
    AddressBook findById(Long id);

    void deleteById(Long id);

    @Select("select * from address_book where user_id = #{userId} and is_default = 1")
    AddressBook findDefault(Long userId);

    void updateDefaultByUserId(@Param("userId") Long userId, @Param("isDefault") Integer isDefault);
}