package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台管理 - 员工账号接口
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminEmployeeController {

    private final EmployeeService employeeService;

    public AdminEmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * 1、按编号查询账号：GET /admin/employee/{id}
     * id 不存在时返回 data=null
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable("id") Long id) {
        Employee employee = employeeService.getById(id);
        if (employee == null) {
            log.info("按编号查询账号：id={} 未查询到对应账号", id);
        } else {
            log.info("按编号查询账号成功，id={}，账号全部信息={}", id, employee);
        }
        return Result.success(employee);
    }

    /**
     * 2、带可选条件的列表查询：GET /admin/employees?name=&status=
     * name、status 四种组合均可正常查询
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(name), Employee::getName, name);
        queryWrapper.eq(status != null, Employee::getStatus, status);
        queryWrapper.orderByDesc(Employee::getUpdateTime);
        List<Employee> list = employeeService.list(queryWrapper);
        log.info("列表查询账号，name={}，status={}，结果条数={}", name, status, list.size());
        return Result.success(list);
    }

    /**
     * 3、批量停用：PUT /admin/employees/disable，请求体为 id 数组
     */
    @PutMapping("/employees/disable")
    public Result<String> disable(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR);
        }
        employeeService.lambdaUpdate()
                .set(Employee::getStatus, 0)
                .in(Employee::getId, ids)
                .update();
        log.info("批量停用账号，ids={}", ids);
        return Result.success("停用成功");
    }
}
