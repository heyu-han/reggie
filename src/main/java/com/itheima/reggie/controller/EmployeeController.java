package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.R;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.common.ValidateCodeUtils;
import com.itheima.reggie.dto.RegisterDto;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import com.itheima.reggie.service.LoginFailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;

/**
 * 员工管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private LoginFailService loginFailService;

    /**
     * 员工登录（手机号 + 密码），统一返回 Result 格式
     * 登录失败保护：同一账号5分钟内连续输错密码5次，锁定5分钟；登录成功后清零。
     */
    @PostMapping("/login")
    public Result<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        // 1、校验登录账号（手机号）不能为空
        if (employee.getPhone() == null || employee.getPhone().trim().isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR); // 400
        }
        String phone = employee.getPhone().trim();

        // 2、将页面提交的密码password进行md5加密处理
        String password = employee.getPassword();
        password = DigestUtils.md5DigestAsHex(password.getBytes());

        // 3、根据页面提交的手机号phone查询数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getPhone, phone);
        Employee emp = employeeService.getOne(queryWrapper);

        // 4、账号不存在，返回登录失败
        if (emp == null) {
            return Result.error(ResultCode.LOGIN_ERROR); // 4001
        }

        // 5、判断该账号当前是否被锁定
        if (loginFailService.isLocked(phone)) {
            return Result.error(ResultCode.ACCOUNT_LOCKED); // 4002
        }

        // 6、密码比对，不一致则记录失败次数并返回登录失败
        if (!emp.getPassword().equals(password)) {
            boolean locked = loginFailService.recordFail(phone);
            if (locked) {
                return Result.error(ResultCode.ACCOUNT_LOCKED); // 4002
            }
            return Result.error(ResultCode.LOGIN_ERROR); // 4001
        }

        // 7、查看员工状态，如果为已禁用状态
        if (emp.getStatus() == 0) {
            return Result.error(ResultCode.ACCOUNT_DISABLED); // 4003
        }

        // 8、登录成功，清零失败次数，将员工id存入Session
        loginFailService.clear(phone);
        request.getSession().setAttribute("employee", emp.getId());
        return Result.success(emp); // 200
    }

    /**
     * 员工退出
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        // 清除Session中保存的当前登录员工的id
        request.getSession().removeAttribute("employee");
        return R.success("退出成功");
    }

    /**
     * 获取注册验证码
     * 说明：验证码只打印到控制台，不返回给前端（真实项目中应通过短信发送）。
     */
    @GetMapping("/captcha")
    public R<String> captcha(HttpServletRequest request, @RequestParam(required = false) String phone) {
        String code = ValidateCodeUtils.generateCaptcha(6);
        HttpSession session = request.getSession();
        session.setAttribute("captcha_phone", phone);
        session.setAttribute("captcha_code", code);
        session.setAttribute("captcha_time", System.currentTimeMillis());
        log.info("【验证码】手机号：{}，验证码：{}", phone, code);
        return R.success("验证码已发送，请查看后端控制台日志");
    }

    /**
     * 员工注册（手机号注册）
     */
    @PostMapping("/register")
    public R<String> register(HttpServletRequest request, @RequestBody RegisterDto dto) {
        // 1、校验手机号：11位数字且以1开头
        if (dto.getPhone() == null || !dto.getPhone().matches("^1\\d{10}$")) {
            return R.error("请输入正确的11位手机号");
        }

        // 2、校验密码强度：不少于8位，包含大小写及特殊字符
        String pwdMsg = ValidateCodeUtils.validatePassword(dto.getPassword());
        if (pwdMsg != null) {
            return R.error(pwdMsg);
        }

        // 3、校验验证码
        HttpSession session = request.getSession();
        Object codeObj = session.getAttribute("captcha_code");
        Object phoneObj = session.getAttribute("captcha_phone");
        Object timeObj = session.getAttribute("captcha_time");
        if (codeObj == null) {
            return R.error("请先获取验证码");
        }
        if (timeObj != null && System.currentTimeMillis() - (Long) timeObj > 5 * 60 * 1000L) {
            return R.error("验证码已过期，请重新获取");
        }
        if (phoneObj != null && !dto.getPhone().equals(phoneObj)) {
            return R.error("验证码与手机号不匹配");
        }
        if (dto.getCode() == null || !codeObj.toString().equalsIgnoreCase(dto.getCode())) {
            return R.error("验证码错误");
        }

        // 4、检查手机号是否已注册（username 与手机号一致）
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, dto.getPhone());
        if (employeeService.count(queryWrapper) > 0) {
            return R.error("该手机号已注册");
        }

        // 5、创建员工记录
        Employee emp = new Employee();
        emp.setUsername(dto.getPhone());
        emp.setName(dto.getPhone());
        emp.setPhone(dto.getPhone());
        emp.setPassword(DigestUtils.md5DigestAsHex(dto.getPassword().getBytes()));
        emp.setSex("1");
        emp.setIdNumber("");
        emp.setStatus(1);
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        emp.setCreateUser(0L);
        emp.setUpdateUser(0L);
        employeeService.save(emp);

        // 6、注册成功，清除本次验证码
        session.removeAttribute("captcha_code");
        session.removeAttribute("captcha_phone");
        session.removeAttribute("captcha_time");
        return R.success("注册成功");
    }
}
