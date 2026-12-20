package org.firstinspires.ftc.teamcode.teleOp;


import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireCustom;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireModule;
import org.firstinspires.ftc.teamcode.blaze.BlazeCommon;
import org.firstinspires.ftc.teamcode.blaze.Controllers.PIDFController;
import org.firstinspires.ftc.teamcode.common.OnlyCode.AzimuthDistance;
import org.firstinspires.ftc.teamcode.common.OnlyCode.PointCalculator;
import org.firstinspires.ftc.teamcode.common.parts.ActiveIntakeModule;
import org.firstinspires.ftc.teamcode.common.parts.DriveTrain;
import org.firstinspires.ftc.teamcode.common.parts.Shooter;
import org.firstinspires.ftc.teamcode.common.parts.Transfer;
import org.firstinspires.ftc.teamcode.common.parts.Turret;

@Config
public class TeleOpCommonV2 extends BlazeCommon {
    boolean startShooting = false;
    boolean await = false;
    boolean autoaim = false;
    boolean awaitDoor = false;
    boolean turnRight = false;


    double telemetryHeading = 0;

    public static double awaitDoorTime = 300;
    public static double awaitShootTime = 1600;
    public static double speedMultiplier = 1;
    public double startShootTime;
    public static double position = 0;
    public static double shooterPosition = 65;
    public static double shooterTarget = 3700;
    public static Pose resetPose = new Pose(70,70,Math.toDegrees(0));
    public static Pose target = new Pose(84,70,Math.toDegrees(0));
    double azimuth = 0;
    double yaw = 0;
    double turning = 0;
    boolean shouldFollowTarget = false;

    public static PIDFController targetController = new PIDFController(
            new PIDFCoefficients(1.9,0,2,0)
    );
    boolean isCkining = false;
    @AutowireCustom(name = "follower")
    Follower follower;

    @AutowireModule
    ActiveIntakeModule intake;

    @AutowireModule
    DriveTrain driveTrain;

    @AutowireModule
    Shooter shooter;

    @AutowireModule
    Transfer transfer;



    @AutowireModule
    Turret turret;

    double turnPower;
    Long loopTime = 0L;


    public TeleOpCommonV2(Alliance alliance) {
        super(alliance);
    }

    @Override

    public void init() {
        follower.setPose(new Pose(0,0,0));
        shooter.closeDoor();
    }

    public double getYaw() {
        return Math.toDegrees(follower.pose().heading());
    }

    @Override
    public void update() {
        long startTime = System.currentTimeMillis();
        super.update();


        if(gamepad1.left_bumper){
            speedMultiplier =0.35;
        }
        else{
            speedMultiplier=1;
        }

        telemetryHeading = follower.pose().heading();
        turret.setYaw(Math.toDegrees(telemetryHeading));

            driveTrain.fieldCentric(gamepad1.left_stick_y * speedMultiplier,
                    -gamepad1.left_stick_x * speedMultiplier,
                    -gamepad1.right_stick_x * speedMultiplier,-telemetryHeading);




        if(gamepad1.right_trigger > 0.1){
            intake.suck();
            transfer.suck();
        }
        else if(!await){
            transfer.stop();
            intake.stop();
        }
        else {
            intake.stop();
        }

        if(gamepad1.left_trigger > 0.1 && gamepad1.right_trigger < 0.1){
            intake.outtake();
        }

        if(gamepad1.rightBumperWasPressed() && !await && !awaitDoor ){
            startShooting = true;
        }

        if(gamepad1.touchpadWasPressed()){
            autoaim = !autoaim;
        }

        if(startShooting){
            shooter.toggle();
            startShootTime = System.currentTimeMillis();
            awaitDoor = true;
            startShooting=false;
        }

        if(gamepad1.triangle){
            intake.mineplowDown();
        }
        else{
            intake.mineplowUp();
        }


        if(awaitDoor && (System.currentTimeMillis() - startShootTime) > awaitDoorTime){
            transfer.suck();
            awaitDoor = false;
            await = true;
        }

        if(await && (System.currentTimeMillis() - startShootTime) > awaitShootTime){
            transfer.stop();
            shooter.toggle();
            await=false;
        }




        if(gamepad1.optionsWasPressed()){
            follower.setPose(resetPose);
        }




        if(gamepad1.dpadUpWasPressed()){
            shooterTarget+=25;
        }


        if(gamepad1.dpadDownWasPressed()){
            shooterTarget-=25;
        }



        shooter.setShooterPosition(shooterPosition);
        shooter.setRPM(shooterTarget);
        turret.setPositionAbsolute(PointCalculator.CalculateAzimuthAndDist(follower.pose(),target).getAzimuth());
        follower.update();


        loopTime = System.currentTimeMillis() - startTime;
    }

    public double getSpeed(){
        return shooterTarget;
    }

    @Override
    public void addTelemetry() {
        telemetry.addData("Loop time",loopTime);
        telemetry.addData("Position" , follower.pose());
        telemetry.addData("IS KICKING ",isCkining);
        telemetry.addData("azimuth",azimuth);
        telemetry.addData("time",(System.currentTimeMillis() - startShootTime));
        telemetry.addData("await",await);
        telemetry.addData("autoaim",autoaim);
        telemetry.addData("target heading",PointCalculator.CalculateAzimuthAndDist(follower.pose(),target).getAzimuth());
        telemetry.addData("Power to rotate",turnPower);
        super.addTelemetry();
    }


    public double calculatePosition(){
        return 0;
    }
}
