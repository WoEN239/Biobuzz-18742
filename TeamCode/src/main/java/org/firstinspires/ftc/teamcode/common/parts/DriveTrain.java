package org.firstinspires.ftc.teamcode.common.parts;


import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.blaze.Actuators.SmartMotor;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireActuator;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireCustom;
import org.firstinspires.ftc.teamcode.blaze.Anotations.BlazeModule;
import org.firstinspires.ftc.teamcode.blaze.Anotations.Command;
import org.firstinspires.ftc.teamcode.blaze.Anotations.InitWithTelemetry;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazingModule;

@InitWithTelemetry
@BlazeModule

public class DriveTrain extends BlazingModule {
    @AutowireActuator()
    SmartMotor lf;
    @AutowireActuator()
    SmartMotor lr;
    @AutowireActuator()
    SmartMotor rf;
    @AutowireActuator()
    SmartMotor rr;


    @AutowireCustom
     GoBildaPinpointDriver pinpoint;
    //IMU imu;
    public static double maxPower = 1;


    @Command
    public void moveRobot(double forward, double strafe, double yaw) {
        double frontLeftPower = forward + strafe + yaw;
        double backLeftPower = forward - strafe + yaw;
        double frontRightPower = forward - strafe - yaw;
        double backRightPower = forward + strafe - yaw;

        double max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if (max > maxPower) {
            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;
        }


        lf.setPower(frontLeftPower * maxPower);
        rf.setPower(frontRightPower * maxPower);
        lr.setPower(backLeftPower * maxPower);
        rr.setPower(backRightPower * maxPower);
    }


    public void fieldCentric(double forward, double strafe, double yaw){
        pinpoint.update();
        double botHeading = -pinpoint.getHeading(AngleUnit.RADIANS);
        double strafeRot = strafe * Math.cos(botHeading) - forward * Math.sin(botHeading);
        double forwardRot = strafe * Math.sin(botHeading) + forward * Math.cos(botHeading);
        moveRobot(forwardRot,strafeRot,yaw);
    }

    public GoBildaPinpointDriver getPP(){
        return pinpoint;
    }

    public void reset(){
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.RADIANS, 0));
    }

    @Override
    public void addTelemetry() {
        super.addTelemetry();
        telemetry.addData("rightLeft velocity",rr.getVelocity());
    }
}
