package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.line;
import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.flipAlongY;
import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.fromVisualzier;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireCustom;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireModule;
import org.firstinspires.ftc.teamcode.blaze.BlazeCommon;
import org.firstinspires.ftc.teamcode.blaze.MultiThread.SyncTopicBus;
import org.firstinspires.ftc.teamcode.common.OnlyCode.AzimuthDistance;
import org.firstinspires.ftc.teamcode.common.OnlyCode.PointCalculator;
import org.firstinspires.ftc.teamcode.common.OnlyCode.ShooterSolution;
import org.firstinspires.ftc.teamcode.common.OnlyCode.SwitchShooterCalculator;
import org.firstinspires.ftc.teamcode.common.parts.ActiveIntakeModule;
import org.firstinspires.ftc.teamcode.common.parts.Shooter;
import org.firstinspires.ftc.teamcode.common.parts.Transfer;
import org.firstinspires.ftc.teamcode.common.parts.Turret;

@Config
public class AutoBotCoreV2 extends BlazeCommon {
    AzimuthDistance azimuthDistance;

    Pose activeTarget;
    public static double awaitDoorTime = 300;
    public static double awaitShootTime = 1600;

    public static double xTarget = 13;
    public static double yTarget = 13;

    private static Pose targetUpBlue = new Pose(xTarget,yTarget,Math.toDegrees(0));

    private static Pose targetDownBlue = new Pose(xTarget,-yTarget,Math.toDegrees(0));


    private static Pose targetUpRed = new Pose(-xTarget,yTarget,Math.toDegrees(0));

    private static Pose targetDownRed = new Pose(-xTarget,-yTarget,Math.toDegrees(0));

    private Pose targetUp;

    private Pose targetDown;

    public AutoBotCoreV2(Alliance alliance) {super(alliance);}

    private boolean startShooting = false;
    private boolean await = false;
    private boolean hasShoot = false;

    private boolean awaitDoor = false;

    private double startShootTime;
    @AutowireCustom(name = "follower")
    Follower follower;

    @AutowireModule
    ActiveIntakeModule intake;

    @AutowireModule
    Shooter shooter;

    @AutowireModule
    Transfer transfer;


    @AutowireModule
    Turret turret;



    @Override
    public void init() {
        follower.setPose(new Pose(0,0,0));
    }




    @Override
    public void update() {
        shooterLogic();
        follower.update();
        super.update();

    }

    @Override
    public void onRedAlliance() {
        targetUp = targetUpRed;
        targetDown = targetDownRed;
    }

    @Override
    public void onBlueAlliance() {
        targetUp = targetUpBlue;
        targetDown = targetDownBlue;
    }

    private boolean hasShooterShot(){
        return hasShoot;
    }


    private void startShooting(){
        startShooting = true;
        nextStep();
    }



    int shooterState = 0;
    public void actionShoot(){
        switch (shooterState){
            case 0:
                if(shooter.isReady()){
                    shooterState = 1;
                }
                break;
            case 1:
                startShooting();
                shooterState = 2;
                break;
            case 2:
                if(hasShooterShot()){
                    shooterState = 0;
                    nextStep();
                }
                break;
        }

    }



    int followPathState = 0;
    public void followPath(Path path){
        switch (followPathState){
            case 0:
                follower.follow(path);
                followPathState = 1;
                break;
            case 1:
                if(!follower.isBusy()){
                    followPathState = 0;
                    nextStep();
                }
                break;
        }

    }

    public void actionSuck(){
        transfer.suck();
        intake.suck();
        nextStep();
    }

    public void actionStopSuck(){
        transfer.stop();
        intake.stop();
        nextStep();
    }


    private void shooterLogic(){

        Pose activePose = follower.pose();
        double heading = activePose.heading();
        if(startShooting){
            shooter.toggle();
            startShootTime = System.currentTimeMillis();
            awaitDoor = true;
            hasShoot = false;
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
            hasShoot = true;
            await=false;
        }

        if(activePose.y() < 0){
            activeTarget = targetUp;
        }
        else{
            activeTarget = targetDown;
        }

        azimuthDistance = PointCalculator.CalculateAzimuthAndDist(activePose,activeTarget);
        turret.setYaw(Math.toDegrees(heading));
        turret.setPositionAbsolute(azimuthDistance.getAzimuth());

        ShooterSolution calculated = SwitchShooterCalculator.getSolution(azimuthDistance.getDistance());
        shooter.apply(calculated);
    }

    private void nextStep(){
        SyncTopicBus.publish("step",null);
    }

    public Follower getFollower() {
        return follower;
    }
}
