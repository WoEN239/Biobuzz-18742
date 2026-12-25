package org.firstinspires.ftc.teamcode.teleOp;


import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.toInch;
import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.toMM;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireCustom;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireModule;
import org.firstinspires.ftc.teamcode.blaze.BlazeCommon;
import org.firstinspires.ftc.teamcode.common.OnlyCode.AzimuthDistance;
import org.firstinspires.ftc.teamcode.common.OnlyCode.PointCalculator;
import org.firstinspires.ftc.teamcode.common.OnlyCode.ShooterCalculator;
import org.firstinspires.ftc.teamcode.common.OnlyCode.ShooterSolution;
import org.firstinspires.ftc.teamcode.common.OnlyCode.SwitchShooterCalculator;
import org.firstinspires.ftc.teamcode.common.parts.ActiveIntakeModule;
import org.firstinspires.ftc.teamcode.common.parts.DriveTrain;
import org.firstinspires.ftc.teamcode.common.parts.Shooter;
import org.firstinspires.ftc.teamcode.common.parts.Transfer;
import org.firstinspires.ftc.teamcode.common.parts.Turret;

@Config
public class TeleOpCommonV2 extends BlazeCommon {
    private boolean startShooting = false;
    private boolean await = false;

    private boolean awaitDoor = false;

    public double target = -90;
    private  Pose activePose ;

    private Pose activeTarget;
    public static double awaitDoorTime = 300;
    public static double awaitShootTime = 1600;
    private static double speedMultiplier = 1;
    public double startShootTime;
    public double rotateDrivetrain = -90;
    public static double shooterPosition = 65;
    public static double shooterTarget = 3700;
    public static Pose resetPose = new Pose(0,0,0);

    ShooterCalculator shooterCalculator = new ShooterCalculator();

    private Pose targetUp;
    private Pose targetDown;

    public static double xTarget = 10;
    public static double yTarget = 20;
    public static Pose targetUpBlue = new Pose(xTarget,yTarget,Math.toDegrees(0));

    public static Pose targetDownBlue = new Pose(xTarget,-yTarget,Math.toDegrees(0));


    public static Pose targetUpRed = new Pose(-16,yTarget,Math.toDegrees(0));

    public static Pose targetDownRed = new Pose(-16,-yTarget,Math.toDegrees(0));
    AzimuthDistance azimuthDistance = new AzimuthDistance();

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
        follower.setPose(resetPose);
        intake.mineplowUp();
        shooter.closeDoor();
    }


    @Override
    public void onRedAlliance() {
        targetUp = targetUpRed;
        targetDown = targetDownRed;
        rotateDrivetrain = 90;
    }

    @Override
    public void onBlueAlliance() {
        targetUp = targetUpBlue;
        targetDown = targetDownBlue;
        rotateDrivetrain = -90;
    }

    @Override
    public void update() {
        long startTime = System.currentTimeMillis();
        Pose followerPose = follower.pose();
        activePose = new Pose(followerPose.y(), followerPose.x(),followerPose.heading());
        double heading = activePose.heading();

        if(activePose.y() > 0){
            activeTarget = targetUp;
        }
        else{
            activeTarget = targetDown;
        }

        double drivetrainYaw = normalizeRads( heading + Math.toRadians(rotateDrivetrain));
        driveTrain.fieldCentric(gamepad1.left_stick_y * speedMultiplier,
                    -gamepad1.left_stick_x * speedMultiplier,
                    -gamepad1.right_stick_x * speedMultiplier,-drivetrainYaw);

        if(gamepad1.left_bumper){
            speedMultiplier =0.35;
        }
        else{
            speedMultiplier=1;
        }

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

        if(gamepad1.triangle){
            intake.mineplowDown();
        }
        else{
            intake.mineplowUp();
        }

        if(gamepad1.left_trigger > 0.1 && gamepad1.right_trigger < 0.1){
            intake.outtake();
            transfer.unload();
        }

        if(gamepad1.rightBumperWasPressed() && !await && !awaitDoor ){
            startShooting = true;
        }

        if(gamepad1.optionsWasPressed()){
            follower.setPose(resetPose);
        }


        azimuthDistance = PointCalculator.CalculateAzimuthAndDist(activePose,activeTarget);
        azimuthDistance = new AzimuthDistance(normalizeTo360(azimuthDistance.getAzimuth()),azimuthDistance.getDistance());
        turret.setYaw(Math.toDegrees(heading));

        //remove this(just .getAzimuth())
        //not sure,0/360 - 0,90 - 90,-90 - 270
        //yup should work prolly(cause CW)
        turret.setPositionAbsolute(normalizeTo360(target - azimuthDistance.getAzimuth()));



        shootingLoop();
        ShooterSolution shooterSolution = SwitchShooterCalculator.getSolution(azimuthDistance.getDistance());
        shooterTarget = shooterSolution.getSpeed();
        shooter.apply(shooterSolution);




        follower.update();
        loopTime = System.currentTimeMillis() - startTime;
        super.update();
    }


    private void shootingLoop(){
        if(startShooting){
            shooter.toggle();
            startShootTime = System.currentTimeMillis();
            awaitDoor = true;
            startShooting=false;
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

        if(gamepad1.dpadUpWasPressed()){
            shooterTarget+=25;
        }

        if(gamepad1.dpadDownWasPressed()){
            shooterTarget-=25;
        }
    }

    @Override
    public void addTelemetry() {
        telemetry.addData("Loop time",loopTime);
        telemetry.addData("Position" , activePose);
        telemetry.addData("Heading",Math.toDegrees(activePose.heading()));
        telemetry.addData("Target pose",activeTarget);
        telemetry.addData("azimuth to target",azimuthDistance.getAzimuth());
        telemetry.addData("distance",azimuthDistance.getDistance());
        telemetry.addData("target shooter speed",shooterTarget);
        super.addTelemetry();
    }


    public double normalizeRads(double rads){
        if(rads > Math.toRadians(360)){
            rads = rads - Math.toRadians(360);
        }

        if(rads < 0){
            rads = rads + Math.toRadians(360);
        }
        return  rads;
    }

    private double normalizeTo360(double angle) {
        angle %= 360;
        if (angle < 0) {
            angle += 360;
        }
        return angle;
    }

}
