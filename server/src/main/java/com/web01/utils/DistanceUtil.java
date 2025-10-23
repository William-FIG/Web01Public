package com.web01.utils;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;

/**
 * @Author: hzg
 * @Date: 2023/08/23 3:08 下午
 * 距离计算工具
 */
public class DistanceUtil {

    private static final double EARTH_RADIUS = 6371000; // 地球半径（米）

    /**
     * 计算两点之间的距离(米) - 使用Haversine公式
     *
     * @param lon1 第一个点的经度
     * @param lat1 第一个点的纬度
     * @param lon2 第二个点的经度
     * @param lat2 第二个点的纬度
     * @return 距离（米）
     */
    public static double getDistanceMeter(String lon1, String lat1, String lon2, String lat2) {
        return getDistanceMeter(lon1, lat1, lon2, lat2, EARTH_RADIUS);
    }

    /**
     * 计算两点之间的距离(米) - 使用Haversine公式
     *
     * @param lon1 第一个点的经度
     * @param lat1 第一个点的纬度
     * @param lon2 第二个点的经度
     * @param lat2 第二个点的纬度
     * @param earthRadius 地球半径（米）
     * @return 距离（米）
     */
    public static double getDistanceMeter(String lon1, String lat1, String lon2, String lat2, double earthRadius) {
        double lng1 = Double.parseDouble(lon1);
        double lat1Rad = Math.toRadians(Double.parseDouble(lat1));
        double lng2 = Double.parseDouble(lon2);
        double lat2Rad = Math.toRadians(Double.parseDouble(lat2));
        
        double deltaLat = lat2Rad - lat1Rad;
        double deltaLng = Math.toRadians(lng2 - lng1);
        
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return earthRadius * c;
    }

    public static void main(String[] args) {
        //22.93772,113.38424
        //26.044962,119.315506
        System.out.println(DistanceUtil.getDistanceMeter("113.38424", "22.93772", "119.315506", "26.044962"));
        System.out.println(DistanceUtil.getDistanceMeter("22.93772", "113.38424", "119.315506", "26.044962"));
    }
}