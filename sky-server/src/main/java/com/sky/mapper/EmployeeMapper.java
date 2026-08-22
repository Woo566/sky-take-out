package com.sky.mapper;

import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);

    //根据id查询
    @Select("select * from employee where id=#{id}")
    Employee findById(Long id);

    //添加员工
    void insert(Employee employee);

    //分页查询
    List<Employee> page(EmployeePageQueryDTO e);

    //启用、禁用员工账号
    void update(Employee employee);
}
