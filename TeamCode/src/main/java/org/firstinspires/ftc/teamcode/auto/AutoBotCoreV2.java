package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.line;
import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.flipAlongY;
import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.fromVisualzier;
import static org.firstinspires.ftc.teamcode.common.OnlyCode.Poses.toMM;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireCustom;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireModule;
import org.firstinspires.ftc.teamcode.blaze.BlazeCommon;
import org.firstinspires.ftc.teamcode.common.OnlyCode.AzimuthDistance;
import org.firstinspires.ftc.teamcode.common.OnlyCode.PointCalculator;
import org.firstinspires.ftc.teamcode.common.OnlyCode.ShooterSolution;
import org.firstinspires.ftc.teamcode.common.OnlyCode.SwitchShooterCalculator;
import org.firstinspires.ftc.teamcode.common.parts.ActiveIntakeModule;
import org.firstinspires.ftc.teamcode.common.parts.DriveTrain;
import org.firstinspires.ftc.teamcode.common.parts.Shooter;
import org.firstinspires.ftc.teamcode.common.parts.Transfer;
import org.firstinspires.ftc.teamcode.common.parts.Turret;

@Config
public class AutoBotCoreV2 extends BlazeCommon {
    AzimuthDistance azimuthDistance;
    Pose upShootPose = new Pose(-11,-59,Math.toRadians(90));


    Pose firstPickupPose = new Pose(-63,-63,Math.toRadians(0));
    Pose downShootPose = fromVisualzier(flipAlongY(upShootPose).withHeading(Math.toRadians(90)));

    Path toFirstPickup = line(upShootPose,firstPickupPose).constant(Math.toRadians(0));
    Path fromFirstPickup = line(firstPickupPose,upShootPose).constant(Math.toRadians(270));

    Pose activeTarget;
    public static double waitForRpm = 3400;
    public static Pose targetUp = new Pose(13,13,Math.toDegrees(0));

    public static Pose targetDown= new Pose(13,-13,Math.toDegrees(0));

    public AutoBotCoreV2(Alliance alliance) {super(alliance);}

    private boolean startShooting = false;
    private boolean await = false;
    private boolean hasShoot = false;

    private boolean awaitDoor = false;

    public double startShootTime;
    @AutowireCustom(name = "follower")
    Follower follower;

    @AutowireModule
    ActiveIntakeModule intake;

    @AutowireModule
    Shooter shooter;

    @AutowireModule
    Transfer transfer;

    boolean isFirstTime = true;

    @AutowireModule
    Turret turret;

    enum States{
        waitForSpinUp,
        firstShoot,
        driveToFirstPickup,
        end
    }

    States currentState = States.waitForSpinUp;


    @Override
    public void init() {
        follower.setPose(new Pose(0,0,0));
    }

    public void switchStates(){
        switch (currentState){
            case waitForSpinUp:
                if(!(shooter.getRPM() > waitForRpm)){
                    nextState(States.firstShoot);
                }
            case firstShoot:
                if(isFirstTime){
                    startShooting();
                    isFirstTime =false;
                }

                if(hasShooterShot()){
                    follower.follow(toFirstPickup);
                    intake.suck();
                    transfer.suck();
                    nextState(States.driveToFirstPickup);
                }

                break;
            case driveToFirstPickup:
                if(!follower.isBusy()){
                    nextState(States.end);
                }
                break;
            case end:
                break;

        }
    }

    public void nextState(States state){
        currentState = state;
    }


    @Override
    public void update() {
        switchStates();
        shooterLogic();

        follower.update();
        super.update();

    }


    private void startShooting(){
        startShooting = true;
    }

    private boolean hasShooterShot(){
        return hasShoot;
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

        if(awaitDoor && (System.currentTimeMillis() - startShootTime) > AutoConstants.awaitDoorTime){
            transfer.suck();
            awaitDoor = false;
            await = true;
        }

        if(await && (System.currentTimeMillis() - startShootTime) > AutoConstants.awaitShootTime){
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
}
