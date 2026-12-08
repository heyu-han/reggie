-- =============================================
-- 瑞吉外卖 数据库初始化脚本
-- 10.3.1 登录管理 需要用到 employee(员工表)
-- =============================================
CREATE DATABASE IF NOT EXISTS reggie DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE reggie;

-- ----------------------------
-- 员工表
-- ----------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
  `id` bigint NOT NULL COMMENT '主键',
  `name` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `username` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
  `phone` varchar(11) COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号',
  `sex` varchar(2) COLLATE utf8mb4_general_ci NOT NULL COMMENT '性别',
  `id_number` varchar(18) COLLATE utf8mb4_general_ci NOT NULL COMMENT '身份证号',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态 0:禁用，1:正常',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `create_user` bigint NOT NULL COMMENT '创建人',
  `update_user` bigint NOT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='员工信息';

-- ----------------------------
-- 初始化测试数据：hyh / 123456
-- 密码字段保存的是 123456 的 MD5 值
-- ----------------------------
INSERT INTO `employee`
(`id`, `name`, `username`, `password`, `phone`, `sex`, `id_number`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
VALUES
(1, '管理员', 'hyh', 'e10adc3949ba59abbe56e057f20f883e', '13812312312', '1', '110101199001010047', 1, '2021-05-06 17:20:07', '2021-05-10 02:24:09', 1, 1);
