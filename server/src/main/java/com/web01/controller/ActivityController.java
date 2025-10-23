package com.web01.controller;

import com.web01.common.R;
import com.web01.entity.Activity;
import com.web01.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity")
@CrossOrigin(origins = "*")
public class ActivityController {
    
    @Autowired
    private ActivityService activityService;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    /**
     * 创建活动
     * POST /api/activity/create
     */
    @PostMapping("/create")
    public R createActivity(@RequestBody Map<String, Object> activityData, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            Long userId = Long.parseLong(userIdStr);
            
            // 创建活动对象
            Activity activity = new Activity();
            activity.setTitle((String) activityData.get("title"));
            activity.setDescription((String) activityData.get("description"));
            activity.setLocation((String) activityData.get("location"));
            
            // 处理时间字符串
            String timeStr = (String) activityData.get("time");
            if (timeStr != null) {
                timeStr = timeStr.replace("T", " ");
                // 如果时间格式不包含秒，添加秒数
                if (timeStr.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}$")) {
                    timeStr += ":00";
                }
                // 使用自定义格式解析时间
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                activity.setActivityTime(LocalDateTime.parse(timeStr, formatter));
            }
            
            activity.setOrganizerId(userId);
            activity.setOrganizerName((String) activityData.get("organizerName"));
            activity.setOrganizerPhone((String) activityData.get("organizerPhone"));
            activity.setOrganizerWechat((String) activityData.get("organizerWechat"));
            activity.setOrganizerAvatar((String) activityData.get("organizerAvatar"));
            activity.setCoverImage((String) activityData.get("coverImage"));
            activity.setMaxParticipants((Integer) activityData.get("maxParticipants"));
            activity.setCurrentParticipants(0);
            activity.setPrice(new java.math.BigDecimal(activityData.get("fee").toString()));
            activity.setRouteId(Long.parseLong(activityData.get("routeId").toString()));
            activity.setRouteName((String) activityData.get("routeName"));
            activity.setActivityStatus("pending"); // 待审核
            activity.setEnableFlag(true);
            activity.setDelFlag(false);
            activity.setCreateTime(LocalDateTime.now());
            activity.setUpdateTime(LocalDateTime.now());
            
            // 保存活动
            activityService.save(activity);
            
            return R.ok("活动创建成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("创建活动失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有活动
     * GET /api/activity/list
     */
    @GetMapping("/list")
    public R getActivityList(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            List<Activity> activities = activityService.lambdaQuery()
                    .eq(Activity::getEnableFlag, true)
                    .eq(Activity::getDelFlag, false)
                    .eq(Activity::getActivityStatus, "approved") // 只返回审核通过的活动
                    .orderByDesc(Activity::getCreateTime)
                    .list();
            
            return R.ok().put("data", activities);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取活动列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取用户组织的活动
     * GET /api/activity/organized
     */
    @GetMapping("/organized")
    public R getOrganizedActivities(@RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            Long userId = Long.parseLong(userIdStr);
            List<Activity> activities = activityService.lambdaQuery()
                    .eq(Activity::getOrganizerId, userId)
                    .eq(Activity::getDelFlag, false)
                    .orderByDesc(Activity::getCreateTime)
                    .list();
            
            return R.ok().put("data", activities);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取组织活动失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取活动详情
     * GET /api/activity/{id}
     */
    @GetMapping("/{id}")
    public R getActivityDetail(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            Activity activity = activityService.getById(id);
            if (activity == null) {
                return R.error("活动不存在");
            }
            
            return R.ok().put("data", activity);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取活动详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 审核通过活动
     * POST /api/activity/approve/{id}
     */
    @PostMapping("/approve/{id}")
    public R approveActivity(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            Activity activity = activityService.getById(id);
            if (activity == null) {
                return R.error("活动不存在");
            }
            
            activity.setActivityStatus("approved");
            activity.setUpdateTime(LocalDateTime.now());
            activityService.updateById(activity);
            
            return R.ok("活动审核通过成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("审核活动失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除活动
     * DELETE /api/activity/{id}
     */
    @DeleteMapping("/{id}")
    public R deleteActivity(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        // 验证token
        if (token == null || token.isEmpty()) {
            return R.error("未登录或token无效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
        if (userIdStr == null) {
            return R.error("token已过期或无效");
        }
        
        try {
            Activity activity = activityService.getById(id);
            if (activity == null) {
                return R.error("活动不存在");
            }
            
            // 软删除
            activity.setDelFlag(true);
            activity.setUpdateTime(LocalDateTime.now());
            activityService.updateById(activity);
            
            return R.ok("活动删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("删除活动失败：" + e.getMessage());
        }
    }
}
