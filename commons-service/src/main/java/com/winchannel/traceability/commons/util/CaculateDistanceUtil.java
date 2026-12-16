package com.winchannel.traceability.commons.util;


import org.gavaghan.geodesy.Ellipsoid;
import org.gavaghan.geodesy.GeodeticCalculator;
import org.gavaghan.geodesy.GlobalCoordinates;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/117:12
 */
public class CaculateDistanceUtil {

//    public static void main(String[] args) {
//        System.out.println("经纬度距离计算结果：" + getDistance(116.351291, 40.046525, 116.417424, 39.976918) + "米");
//    }
//

    public static double getDistance(double longitudeFrom, double latitudeFrom, double longitudeTo, double latitudeTo) {
        GlobalCoordinates source = new GlobalCoordinates(latitudeFrom, longitudeFrom);
        GlobalCoordinates target = new GlobalCoordinates(latitudeTo, longitudeTo);

        return new GeodeticCalculator().calculateGeodeticCurve(Ellipsoid.Sphere, source, target).getEllipsoidalDistance();
    }
}
