package org.firstinspires.ftc.teamcode.common.OnlyCode;

import com.acmerobotics.dashboard.config.Config;

@Config

public class SwitchShooterCalculator {

    public static double closeRangeSpeed = 3800;
    public static double closeRangeAngle = 55;
    public static double midRangeSpeed=3700;
    public static double midRangeAngle = 70;
    public static double longRangeSpeed = 4300;
    public static double longRangeAngle = 65;

    public static double closeRangeTreshhold = 35;
    public static double midRangeTreshhold = 90;

    public static double kAngle = 0.23;


    public static ShooterSolution getSolution(double distance){
        if(distance < closeRangeTreshhold){

            return new ShooterSolution(closeRangeSpeed,closeRangeAngle);
        }
        else if( distance > closeRangeTreshhold && distance < midRangeTreshhold){
            double angle = midRangeAngle + calculateGain(closeRangeTreshhold,distance);
            return new ShooterSolution(midRangeSpeed,angle);
        }
        else {
            return new ShooterSolution(longRangeSpeed,longRangeAngle);
        }
    }

    private static double calculateGain(double treshhold,double distance){
        return kAngle * (distance - treshhold);
    }
}
