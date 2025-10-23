package com.web01.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@TableName("routee")
public class Route {
    @TableId(type = IdType.AUTO)
    private Long id; // 主键
    private String name;         // safeFileName，供访问
    private String displayName;  // 原始文件名，供展示
    private String xmlPath;
    private Long userId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;
    private String username; // 上传用户名
    
    // 新增字段
    private String difficulty;    // 难度等级：简单/中等/困难
    private Double length;        // 路线长度(公里)
    private String season;        // 适合月份
    private String tags;          // 路线标签(JSON格式)
    private String description;   // 路线描述
    private String thumbnailUrl;  // 缩略图URL
    private String city;          // 所在城市
    private Double rating;        // 评分
    private Integer viewCount;    // 浏览次数
    private Boolean recommendFlag; // 是否推荐
    private Boolean enableFlag;   // 是否启用
    private String reviewStatus;  // 审核状态：reviewing-审核中，approved-审核通过，rejected-审核拒绝

    // 原有Getter和Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getXmlPath() { return xmlPath; }
    public void setXmlPath(String xmlPath) { this.xmlPath = xmlPath; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDateTime getUploadTime() { return uploadTime; }
    public void setUploadTime(LocalDateTime uploadTime) { this.uploadTime = uploadTime; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    // 新增字段的Getter和Setter
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public Double getLength() { return length; }
    public void setLength(Double length) { this.length = length; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public Boolean getRecommendFlag() { return recommendFlag; }
    public void setRecommendFlag(Boolean recommendFlag) { this.recommendFlag = recommendFlag; }
    public Boolean getEnableFlag() { return enableFlag; }
    public void setEnableFlag(Boolean enableFlag) { this.enableFlag = enableFlag; }
    public String getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }
} 