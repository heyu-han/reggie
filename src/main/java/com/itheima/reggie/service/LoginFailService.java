package com.itheima.reggie.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败次数统计服务（内存实现）
 * 规则：同一账号（手机号）5分钟内连续输错密码5次，锁定5分钟；登录成功后清零。
 * 说明：内存实现，应用重启后计数清零。
 */
@Service
public class LoginFailService {

    // 每个账号在当前时间窗口内的连续失败次数
    private final ConcurrentHashMap<String, Integer> failCountMap = new ConcurrentHashMap<>();

    // 每个账号当前失败窗口的起始时间（毫秒时间戳）
    private final ConcurrentHashMap<String, Long> failStartMap = new ConcurrentHashMap<>();

    // 每个账号的锁定截止时间（毫秒时间戳）
    private final ConcurrentHashMap<String, Long> lockUntilMap = new ConcurrentHashMap<>();

    // 统计窗口：5分钟
    private static final long WINDOW_MILLIS = 5 * 60 * 1000L;

    // 锁定时长：5分钟
    private static final long LOCK_MILLIS = 5 * 60 * 1000L;

    // 允许的最大失败次数
    private static final int MAX_FAIL = 5;

    /**
     * 判断账号当前是否处于锁定状态（已过锁定时间则自动解除）
     */
    public boolean isLocked(String phone) {
        Long until = lockUntilMap.get(phone);
        if (until == null) {
            return false;
        }
        if (System.currentTimeMillis() >= until) {
            lockUntilMap.remove(phone);
            return false;
        }
        return true;
    }

    /**
     * 记录一次登录失败
     * @return true 表示本次失败后达到锁定条件，账号被锁定
     */
    public boolean recordFail(String phone) {
        long now = System.currentTimeMillis();
        Long start = failStartMap.get(phone);
        Integer count = failCountMap.get(phone);

        // 超过5分钟窗口，重新开始计数
        if (start == null || count == null || now - start > WINDOW_MILLIS) {
            failStartMap.put(phone, now);
            count = 0;
        }

        count = count + 1;
        failCountMap.put(phone, count);

        if (count >= MAX_FAIL) {
            // 达到5次，锁定5分钟，并清空失败计数
            lockUntilMap.put(phone, now + LOCK_MILLIS);
            failCountMap.remove(phone);
            failStartMap.remove(phone);
            return true;
        }
        return false;
    }

    /**
     * 当前剩余可失败次数
     */
    public int remainAttempts(String phone) {
        Integer count = failCountMap.getOrDefault(phone, 0);
        return Math.max(0, MAX_FAIL - count);
    }

    /**
     * 登录成功后清零
     */
    public void clear(String phone) {
        failCountMap.remove(phone);
        failStartMap.remove(phone);
        lockUntilMap.remove(phone);
    }
}
