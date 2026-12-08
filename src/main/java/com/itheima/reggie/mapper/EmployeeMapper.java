package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工Mapper接口，继承BaseMapper获得通用的增删改查功能
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
