package com.web01.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletRequest;

//@RestController
public class OptionsController {

    @RequestMapping(value = "/**", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> handleOptions(HttpServletRequest request, HttpServletResponse response) {
        System.out.println("处理OPTIONS请求: " + request.getRequestURI());
        System.out.println("Origin: " + request.getHeader("Origin"));
        System.out.println("Access-Control-Request-Method: " + request.getHeader("Access-Control-Request-Method"));
        System.out.println("Access-Control-Request-Headers: " + request.getHeader("Access-Control-Request-Headers"));
        
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers", "*");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        
        System.out.println("OPTIONS请求处理完成");
        return ResponseEntity.ok().build();
    }
} 