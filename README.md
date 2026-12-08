# 瑞吉外卖（Reggie Take Out）后台管理

本工程依据《Spring Boot企业级开发教程（第2版）》第10章 PPT 搭建，当前实现了 **10.3.1 登录管理**（员工登录 + 员工退出 + 登录检查过滤器）。

## 环境要求
- JDK 11 及以上（本机使用 JDK 17）
- Maven 3.6+
- MySQL 8.0

## 项目结构
```
reggie
├── pom.xml
├── db_reggie.sql
└── src/main
    ├── java/com/itheima/reggie
    │   ├── ReggieApplication.java        # 启动类（@ServletComponentScan）
    │   ├── common
    │   │   ├── R.java                    # 通用返回结果类
    │   │   ├── CustomException.java      # 自定义业务异常类
    │   │   ├── GlobalExceptionHandler.java
    │   │   ├── JacksonObjectMapper.java  # JSON对象映射器
    │   │   ├── BaseContext.java
    │   │   └── ValidateCodeUtils.java
    │   ├── config
    │   │   ├── WebMvcConfig.java         # Spring MVC配置类（静态资源映射 + Jackson扩展）
    │   │   └── MyMetaObjectHandler.java  # 公共字段自动填充
    │   ├── entity/Employee.java          # 员工实体
    │   ├── mapper/EmployeeMapper.java    # 文件10-3
    │   ├── service/EmployeeService.java  # 文件10-4
    │   ├── service/impl/EmployeeServiceImpl.java  # 文件10-5
    │   ├── controller/EmployeeController.java     # 文件10-6（登录/退出）
    │   └── filter/LoginCheckFilter.java  # 文件10-7（登录检查过滤器）
    └── resources
        ├── application.yml               # 文件10-2
        └── backend
            ├── index.html                # 后台首页
            └── page/login/login.html     # 员工登录页
```

## 快速开始
1. 初始化数据库
   ```sql
   mysql -uroot -p < db_reggie.sql
   ```
   默认测试账号：`hyh` / `123456`

2. 修改 `src/main/resources/application.yml` 中的数据库用户名和密码为本机实际配置。

3. 启动项目
   ```bash
   mvn spring-boot:run
   ```

4. 浏览器访问：<http://localhost:8080/backend/page/login/login.html>

## 接口说明
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /employee/login | 员工登录 |
| POST | /employee/logout | 员工退出 |

登录成功后将员工 id 存入 Session；退出时清除 Session。`LoginCheckFilter` 对请求进行拦截，除登录/退出及静态资源外的请求，未登录一律返回 `NOTLOGIN`。

## 注册登录功能（新增）

在原有员工登录/退出的基础上，新增手机号注册功能：

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| /employee/captcha | GET | 获取注册验证码（6位，含数字和字母；演示环境直接返回给页面） |
| /employee/register | POST | 手机号注册 |

**注册规则**
- 手机号：11位，且以 1 开头
- 密码：不少于8位，且必须同时包含大写字母、小写字母、特殊字符
- 验证码：随机生成，不少于6位，包含数字和字母，5分钟内有效

**页面**：`http://localhost:8080/backend/page/login/register.html`（登录页有“立即注册”入口）

注册成功后可用“手机号 + 密码”直接登录。

## 登录失败锁定（新增）

| 规则 | 说明 |
| --- | --- |
| 失败统计 | 同一账号（手机号）5 分钟内连续输错密码 5 次，锁定 5 分钟 |
| 登录成功 | 自动清零失败次数 |
| 实现方式 | 内存计数（`LoginFailService`），应用重启后计数清零 |
| 锁定期间 | 即使输入正确密码也会提示「账号已锁定，请5分钟后再试」 |

登录接口 `/employee/login` 失败时返回剩余可尝试次数；达到5次后锁定5分钟。