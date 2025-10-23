package com.web01.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 简单测试控制器
 */
@RestController
public class SimpleTestController {
    
    @GetMapping("/simple-test")
    public String simpleTest() {
        System.out.println("=== SimpleTestController.simpleTest() 被调用 ===");
        return "SimpleTestController正常工作";
    }
    
    @GetMapping("/simple-hello")
    public String simpleHello() {
        System.out.println("=== SimpleTestController.simpleHello() 被调用 ===");
        return "Hello from SimpleTestController!";
    }
} 