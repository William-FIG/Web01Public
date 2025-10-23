package com.web01.utils;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 简单的ID生成器，从0开始递增
 * 
 * @author web01
 */
public class SimpleIdGenerator {
    
    private static final AtomicLong counter = new AtomicLong(0);
    
    /**
     * 获取下一个ID
     * @return 递增的ID
     */
    public static Long nextId() {
        return counter.incrementAndGet();
    }
    
    /**
     * 重置计数器（主要用于测试）
     */
    public static void reset() {
        counter.set(0);
    }
    
    /**
     * 获取当前计数器值
     * @return 当前计数器值
     */
    public static Long getCurrentId() {
        return counter.get();
    }
}
