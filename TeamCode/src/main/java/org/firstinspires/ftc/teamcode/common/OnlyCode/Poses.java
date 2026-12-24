package org.firstinspires.ftc.teamcode.common.OnlyCode;

import com.pedropathing.math.Pose;

public class Poses {

    public static Pose toMM(Pose inch){
        return new Pose(inch.x() * 25.4, inch.y() * 25.4,inch.heading());
    }

    public static Pose toInch(Pose mm){
        return new Pose(mm.x() * 0.03937, mm.y() * 0.03937, mm.heading());
    }

    public static Pose flipAlongX(Pose pose){
        return new Pose(-pose.x(), pose.y(), pose.heading());
    }
    public static Pose flipAlongY(Pose pose){
        return new Pose(pose.x(), -pose.y(), pose.heading());
    }

    public static Pose flipAroundBoth(Pose pose){
        return flipAlongX(flipAlongY(pose));
    }

    public static Pose fromVisualzier(Pose pose){
        return new Pose(71- pose.x(),71- pose.y(), pose.heading());
    }
}
