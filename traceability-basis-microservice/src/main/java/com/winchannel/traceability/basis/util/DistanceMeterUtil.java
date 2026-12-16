package com.winchannel.traceability.basis.util;

import org.gavaghan.geodesy.Ellipsoid;
import org.gavaghan.geodesy.GeodeticCalculator;
import org.gavaghan.geodesy.GeodeticCurve;
import org.gavaghan.geodesy.GlobalCoordinates;


/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 传入经纬度计算距离
 * @date 2021/7/2821:28
 */
public class DistanceMeterUtil {

    public static double getDistanceMeter(double lonFrom,double latFrom,double lonTo,double latTo){
        GlobalCoordinates source = new GlobalCoordinates(latFrom, lonFrom);
        GlobalCoordinates target = new GlobalCoordinates(latTo, lonTo);

        GeodeticCurve geoCurve = new GeodeticCalculator().calculateGeodeticCurve(Ellipsoid.Sphere, source, target);
        return geoCurve.getEllipsoidalDistance();
    }
}
