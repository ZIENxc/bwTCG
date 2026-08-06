package com.tcg.common.util;

/**
 * 位置计算工具类
 * 提供地理位置相关计算功能
 *
 * @author TCG Team
 * @version 1.0.0
 */
public class LocationUtil {

    /**
     * 地球半径（单位：米）
     */
    private static final double EARTH_RADIUS = 6371000;

    /**
     * 签到有效距离（单位：米）
     */
    public static final double CHECKIN_DISTANCE_THRESHOLD = 500.0;

    /**
     * 计算两个经纬度之间的距离（Haversine公式）
     *
     * @param lat1 第一个点的纬度
     * @param lng1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lng2 第二个点的经度
     * @return 两点之间的距离（单位：米）
     */
    public static double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * 判断指定位置是否在有效签到范围内
     *
     * @param userLat    用户纬度
     * @param userLng    用户经度
     * @param storeLat   店铺纬度
     * @param storeLng   店铺经度
     * @return 是否在有效范围内
     */
    public static boolean isWithinCheckinRange(double userLat, double userLng,
                                                double storeLat, double storeLng) {
        double distance = calculateDistance(userLat, userLng, storeLat, storeLng);
        return distance <= CHECKIN_DISTANCE_THRESHOLD;
    }

    /**
     * 获取两个位置之间的距离描述
     *
     * @param lat1 第一个点的纬度
     * @param lng1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lng2 第二个点的经度
     * @return 距离描述文本
     */
    public static String getDistanceDescription(double lat1, double lng1, double lat2, double lng2) {
        double distance = calculateDistance(lat1, lng1, lat2, lng2);
        if (distance < 100) {
            return "距离约" + Math.round(distance) + "米";
        } else if (distance < 1000) {
            return "距离约" + Math.round(distance / 10) / 100.0 + "公里";
        } else {
            return "距离约" + Math.round(distance / 100) / 10.0 + "公里";
        }
    }
}