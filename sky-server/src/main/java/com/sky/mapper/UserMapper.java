package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {
    /**
     * 根据openid查询用户
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 插入数据
     */
    void insert(User user);

    //根据时间范围统计新增用户数量
    Integer countNewUsers(Map<String, Object> map);

    //统计截至指定时间的累计用户数量
    Integer countTotalUsers(Map<String, Object> map);

}