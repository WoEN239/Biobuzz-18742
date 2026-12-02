package org.firstinspires.ftc.teamcode.common.config;


import com.acmerobotics.dashboard.config.Config;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.blaze.Actuators.Actuator;
import org.firstinspires.ftc.teamcode.blaze.Actuators.Servo.SmartServo;
import org.firstinspires.ftc.teamcode.blaze.Actuators.SmartMotor;
import org.firstinspires.ftc.teamcode.blaze.Anotations.HardwareConfig;
import org.firstinspires.ftc.teamcode.blaze.AutoWire.ElectronicsConfig;
import org.firstinspires.ftc.teamcode.blaze.BlazeCore;
import org.firstinspires.ftc.teamcode.blaze.Controllers.PIDFController;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.PowerTrainSubsystem.ActuatorGroup;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.PowerTrainSubsystem.PowerTrain;
import org.firstinspires.ftc.teamcode.common.parts.ActiveIntakeModule;
import org.firstinspires.ftc.teamcode.common.parts.DriveTrain;
import org.firstinspires.ftc.teamcode.common.parts.Shooter;
import org.firstinspires.ftc.teamcode.common.parts.Transfer;
import org.firstinspires.ftc.teamcode.common.parts.Turret;

@HardwareConfig
@Config
public class FullHardwareConfig extends ElectronicsConfig {
    public static double range = 0.15;

    public FullHardwareConfig(){}

    public static PIDFController shooterController = new PIDFController(
         new PIDFCoefficients(0.0005,0,0.000,0.00021)
    );

    public static PIDFController shooterController2 = new PIDFController(
            new PIDFCoefficients(0.0009,0,0.000,0.00021)
    );

    @Override
    protected void addElectronics(HardwareMap hardwareMap) {


        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        /*
         *  Set the odometry pod positions relative to the point that you want the position to be measured from.
         *
         *  The X pod offset refers to how far sideways from the tracking point the X (forward) odometry pod is.
         *  Left of the center is a positive number, right of center is a negative number.
         *
         *  The Y pod offset refers to how far forwards from the tracking point the Y (strafe) odometry pod is.
         *  Forward of center is a positive number, backwards is a negative number.
         */
        pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM); //these are tuned for 3110-0002-0001 Product Insight #1

        /*
         * Set the kind of pods used by your robot. If you're using goBILDA odometry pods, select either
         * the goBILDA_SWINGARM_POD, or the goBILDA_4_BAR_POD.
         * If you're using another kind of odometry pod, uncomment setEncoderResolution and input the
         * number of ticks per unit of your odometry pod.  For example:
         *     pinpoint.setEncoderResolution(13.26291192, DistanceUnit.MM);
         */
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        /*
         * Set the direction that each of the two odometry pods count. The X (forward) pod should
         * increase when you move the robot forward. And the Y (strafe) pod should increase when
         * you move the robot to the left.
         */
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);

        /*
         * Before running the robot, recalibrate the IMU. This needs to happen when the robot is stationary
         * The IMU will automatically calibrate when first powered on, but recalibrating before running
         * the robot is a good idea to ensure that the calibration is "good".
         * resetPosAndIMU will reset the position to 0,0,0 and also recalibrate the IMU.
         * This is recommended before you run your autonomous, as a bad initial calibration can cause
         * an incorrect starting value for x, y, and heading.
         */
        pinpoint.resetPosAndIMU();
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 90));
        BlazeCore.addCustom("pinpoint",pinpoint);

        Follower follower = org.firstinspires.ftc.teamcode.pedroPathing.Constants.create(hardwareMap);
        BlazeCore.addCustom("follower",follower);


        PowerTrain intakePowerTrain = new PowerTrain.builder(hardwareMap,Constants.activeIntakePowerTrain)
                .addMotor(Constants.activeIntakeMotor, DcMotorSimple.Direction.FORWARD)
                .addServo("mineplowServo", Servo.Direction.FORWARD,0,0,1,1)
                .autowireTo(ActiveIntakeModule.class).build();

        PowerTrain driveTrain = new PowerTrain.builder(hardwareMap,Constants.driveTrainPowerTrain)
                .addMotor(Constants.backLeftDrive, DcMotorSimple.Direction.REVERSE)
                .addMotor(Constants.frontRightDrive, DcMotorSimple.Direction.REVERSE)
                .addMotor(Constants.backRightDrive, DcMotorSimple.Direction.REVERSE)
                .addMotor(Constants.frontLeftDrive, DcMotorSimple.Direction.REVERSE)
                .autowireTo(DriveTrain.class).build();

        SmartMotor shooterMotor = new SmartMotor.builder(hardwareMap,Constants.shooterMotor)
                .controller(shooterController)
                .direction(DcMotorSimple.Direction.FORWARD)
                .ticksToDegrees(12.85714285714286)
                .targetMode(Actuator.TargetMode.VELOCITY)
                .zeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT)
                .encoderReversed(false)//69,4000
                .build();

        SmartMotor shooterMotor2 = new SmartMotor.builder(hardwareMap,Constants.shooterMotor2)
                .copy(shooterMotor)
                .controller(shooterController2)
                .direction(DcMotorSimple.Direction.REVERSE)
                .build();
        //1 - 90
        //0.65- 55

        //mine plow min 0 max 0.58

        PowerTrain shooterPowerTrain = new PowerTrain.builder(hardwareMap,Constants.shooterPowerTrain)
                .startGroup("shooterMotors")
                .addActuator(shooterMotor)
                .addActuator(shooterMotor2)
                .setGroupLeader(shooterMotor.getID())
                .setGroupPositionMode(ActuatorGroup.PositionMode.LEADER)
                .endGroup()
                .startGroup("shooterServos")
                .addServo(Constants.shooterServo, Servo.Direction.FORWARD,55,0.61,90,0.95)
                .addServo(Constants.shooterServo + "2", Servo.Direction.REVERSE,55,0.61,90,0.95)
                .endGroup()
                .addActuator(new SmartServo.builder(hardwareMap,Constants.shooterDoorServo)
                        .setPwmRange(500,2500)
                        .setScale(0,0,1,1).build())
                .autowireTo(Shooter.class).build();

        PowerTrain transferPower = new PowerTrain.builder(hardwareMap,Constants.transferPowerTrain)
                .addMotor(Constants.transferMotor, DcMotorSimple.Direction.REVERSE)
                .autowireTo(Transfer.class).build();

        double maxTurretRangeScale = 360;

        SmartServo baseTurretServo = new SmartServo.builder(hardwareMap,Constants.turretServo1)
                .setPwmRange(500,2500)
                .setScale(0,0,1,maxTurretRangeScale)
                .build();


        PowerTrain turretPowerTrain = new PowerTrain.builder(hardwareMap,Constants.turretPowerTrain)
                .addActuator(baseTurretServo)
                .autowireTo(Turret.class)
                .build();


        BlazeCore.addPowerTrains(intakePowerTrain,driveTrain,shooterPowerTrain,transferPower,turretPowerTrain);
    }
}
