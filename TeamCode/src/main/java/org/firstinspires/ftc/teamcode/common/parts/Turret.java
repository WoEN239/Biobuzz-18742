package org.firstinspires.ftc.teamcode.common.parts;



import static java.lang.Math.abs;
import static java.lang.Math.signum;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.blaze.Actuators.Servo.SmartServo;
import org.firstinspires.ftc.teamcode.blaze.Actuators.SmartMotor;
import org.firstinspires.ftc.teamcode.blaze.Anotations.BlazeModule;
import org.firstinspires.ftc.teamcode.blaze.Anotations.InitWithTelemetry;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazingModule;
import org.firstinspires.ftc.teamcode.common.config.Constants;

import java.util.function.Supplier;

@BlazeModule
@Config
@InitWithTelemetry
public class Turret extends BlazingModule {


    double yaw = 0;
    boolean  isRelative = false;
   public static double offset = 270;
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
        double currentYaw = yaw;
        double targetAngle;
        if(!isRelative){
            double error = normalizeAngle(positon - currentYaw);

            targetAngle = error + 90;

        }
        else {
            targetAngle = positon + 90;
        }

        double servoTarget = normalizeTo360(targetAngle);
        if(servoTarget > offset){
            servoTarget = offset;
        }


        powerTrain.setTarget(servoTarget);
        super.update();
    }

    public void setYaw(double yaw) {
        this.yaw = yaw;
    }

    @Override
    public void addTelemetry() {
        super.addTelemetry();
        telemetry.addData("position",powerTrain.get(SmartServo.class, Constants.turretServo1).getTarget());
    }

    private double normalizeTo360(double angle) {
        angle %= 360;
        if (angle < 0) {
            angle += 360;
        }
        return angle;
    }

    private double normalizeAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle <= -180) angle += 360;
        return angle;
    }
}
