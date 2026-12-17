package com.itheima.reggie.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 控制台账号管理：项目启动后，可在控制台按菜单操作。
 * 1. 按编号查询账号；2. 列表查询账号（可选姓名/状态）；3. 批量停用员工；4. 退出。
 * 若运行环境没有控制台输入（如后台/无终端），会自动跳过交互式查询，不影响 Web 服务。
 */
@Component
public class ConsoleQueryRunner implements ApplicationRunner {

    private final EmployeeService employeeService;

    public ConsoleQueryRunner(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("========== 控制台账号管理 ==========");
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();
                if (!scanner.hasNextLine()) {
                    System.out.println("未检测到控制台输入，跳过交互式查询。");
                    return;
                }
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        queryById(scanner);
                        break;
                    case "2":
                        listQuery(scanner);
                        break;
                    case "3":
                        batchDisable(scanner);
                        break;
                    case "4":
                    case "exit":
                    case "quit":
                        System.out.println("已退出，应用即将关闭...");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("请输入 1、2、3 或 4");
                }
            }
        }
    }

    private void printMenu() {
        System.out.println("--------------------------------");
        System.out.println("1. 按编号查询账号");
        System.out.println("2. 列表查询账号（可选姓名/状态）");
        System.out.println("3. 批量停用员工");
        System.out.println("4. 退出");
        System.out.print("请输入选项：");
    }

    private void queryById(Scanner scanner) {
        System.out.print("请输入要查询的账号编号：");
        String line = scanner.nextLine().trim();
        try {
            Long id = Long.parseLong(line);
            Employee employee = employeeService.getById(id);
            if (employee == null) {
                System.out.println("未查询到编号为 " + id + " 的账号");
            } else {
                System.out.println("账号全部信息 => " + employee);
            }
        } catch (NumberFormatException e) {
            System.out.println("请输入有效的数字编号");
        }
    }

    private void listQuery(Scanner scanner) {
        System.out.print("请输入姓名（模糊匹配，直接回车=不筛选）：");
        String name = scanner.nextLine().trim();

        System.out.print("请输入状态（0=停用 1=正常，直接回车=不筛选）：");
        String statusStr = scanner.nextLine().trim();

        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(name), Employee::getName, name);
        if (StringUtils.hasText(statusStr)) {
            try {
                queryWrapper.eq(Employee::getStatus, Integer.parseInt(statusStr));
            } catch (NumberFormatException e) {
                System.out.println("状态输入无效，已忽略状态筛选。");
            }
        }
        queryWrapper.orderByAsc(Employee::getId);

        List<Employee> list = employeeService.list(queryWrapper);
        System.out.println("共查询到 " + list.size() + " 个账号：");
        for (Employee e : list) {
            System.out.println("  id=" + e.getId()
                    + ", username=" + e.getUsername()
                    + ", name=" + e.getName()
                    + ", phone=" + e.getPhone()
                    + ", status=" + e.getStatus());
        }
    }

    private void batchDisable(Scanner scanner) {
        System.out.print("请输入要停用的账号编号（多个用英文逗号分隔，如 2,3）：");
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("未输入编号。");
            return;
        }

        List<Long> ids = new ArrayList<>();
        for (String part : line.split(",")) {
            String p = part.trim();
            if (p.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.parseLong(p));
            } catch (NumberFormatException e) {
                System.out.println("编号 " + p + " 无效，已忽略。");
            }
        }

        if (ids.isEmpty()) {
            System.out.println("没有有效的编号。");
            return;
        }

        employeeService.lambdaUpdate()
                .set(Employee::getStatus, 0)
                .in(Employee::getId, ids)
                .update();

        System.out.println("批量停用完成，已将以下账号置为停用：" + ids);
    }
}
