package org.firstinspires.ftc.teamcode.common.parts;


import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Velocity;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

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
import org.firstinspires.ftc.teamcode.blaze.Anotations.InitWithoutTelemetry;
import org.firstinspires.ftc.teamcode.blaze.Controllers.PIDFController;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazingModule;

@InitWithoutTelemetry
@BlazeModule
@Config
public class DriveTrain extends BlazingModule {
    @AutowireActuator()
    SmartMotor lf;
    @AutowireActuator()
    SmartMotor lr;
    @AutowireActuator()
    SmartMotor rf;
    @AutowireActuator()
    SmartMotor rr;


    public static double maxVelocityForward = 104;
    public static double maxVelocityStrafe = 104;

    public static double perTurn = 0.03;

    public static PIDFController strafeController = new PIDFController(
            new PIDFCoefficients(0.0022,0,0.000,0.00032)
    );

    public static PIDFController forwardController = new PIDFController(
            new PIDFCoefficients(0.0022,0,0.000,0.00032)
    );

    public static PIDFController turnController = new PIDFController(
            new PIDFCoefficients(0.0022,0,0.000,0.00032)
    );


    //IMU imu;
    public static double maxPower = 1;

    public static double targetAngle = 0;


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


    public void pidMoveRobot(double forward, double strafe, double yaw, Follower follower){
        double forwardVel = forward * maxVelocityForward;
        double strafeVel = strafe * maxVelocityStrafe;
        Velocity velocity = follower.velocity();
        double heading =  follower.pose().heading();

        if(Math.abs(yaw) > 0.1){
            targetAngle += perTurn * yaw;
        }


        double powerForward = forwardController.calculate(forwardVel,velocity.vx);
        double powerStrafe = strafeController.calculate(strafeVel,velocity.vy);
        double powerYaw = turnController.calculate(targetAngle,heading);

        fieldCentric(powerForward,powerStrafe,powerYaw,heading);

    }

    public void fieldCentric(double forward, double strafe, double yaw,double botHeading){
        double strafeRot = strafe * Math.cos(botHeading) - forward * Math.sin(botHeading);
        double forwardRot = strafe * Math.sin(botHeading) + forward * Math.cos(botHeading);
        moveRobot(forwardRot,strafeRot,yaw);
    }



    @Override
    public void addTelemetry() {
        super.addTelemetry();
        telemetry.addData("rightLeft velocity",rr.getVelocity());
    }
}
