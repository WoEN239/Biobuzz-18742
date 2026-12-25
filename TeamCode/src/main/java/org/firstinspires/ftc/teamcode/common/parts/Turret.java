package org.firstinspires.ftc.teamcode.common.parts;



import static java.lang.Math.abs;
import static java.lang.Math.signum;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.blaze.Actuators.Servo.SmartServo;
import org.firstinspires.ftc.teamcode.blaze.Actuators.SmartMotor;
import org.firstinspires.ftc.teamcode.blaze.Anotations.BlazeModule;
import org.firstinspires.ftc.teamcode.blaze.Anotations.InitWithTelemetry;
import org.firstinspires.ftc.teamcode.blaze.Anotations.InitWithoutTelemetry;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazingModule;
import org.firstinspires.ftc.teamcode.common.config.Constants;

import java.util.function.Supplier;

@BlazeModule
@Config
@InitWithoutTelemetry
public class Turret extends BlazingModule {


    double yaw = 0;
    boolean  isRelative = false;
    double positon;

    public void setPositionRelative(double position){
        isRelative = true;
        this.positon = position;
    }

    public void setPositionAbsolute(double positon){
        isRelative = false;
        this.positon = positon;
    }



    @Override
    public void update() {
        //no,hardware scale
        double currentYaw = normalizeTo360(yaw-233.1);
        double newPosition = positon;
        double targetAngle;
        if(!isRelative){
            // 0-0=0
            //30-0 = 30
            //works becouse CW servo and CCW pedro
            targetAngle = currentYaw - newPosition;

        }
        else {
            targetAngle = newPosition;
        }

        double servoTarget = normalizeTo360(targetAngle);


        powerTrain.setTarget(servoTarget);
        super.update();
    }

    public void setYaw(double yaw) {
        this.yaw = yaw;
    }

    @Override
    public void addTelemetry() {
        super.addTelemetry();
    }

    private double normalizeTo360(double angle) {
        angle %= 360;
        if (angle < 0) {
            angle += 360;
        }
        return angle;
    }

}
