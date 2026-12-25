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


    public void setTarget(double deegrees){



    }


    @Override
    public void update() {
        double currentYaw = normalizeTo360(yaw - 270 + 36.9);
        double newPosition = normalizeTo360(positon);
        double targetAngle;
        if(!isRelative){
            double error = currentYaw - newPosition;

            targetAngle = error ;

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
