package org.firstinspires.ftc.teamcode.auto.BaseAuto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.auto.AutoBotCoreV2;
import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.BlazeAutoOpMode;

@Autonomous
public class BaseAutoBlue extends BlazeAutoOpMode<AutoBotCoreV2> {

    PoseFactory poseFactory = PoseFactory.degrees();
    Pose upShootPose = poseFactory.of(-11,-63,0);
    Pose firstPickup = poseFactory.of(-63,-63,0);
    Pose downShootPose = poseFactory.of(-23,63,270);
    Pose secondPickupPose = poseFactory.of(-58,65,0);
    Pose thirdPickupPose = poseFactory.of(-58,-24,0);
    Pose pickup3Control = poseFactory.of(-45,-24,0);
    Pose fourthPickupPose = poseFactory.of(-58,-3,270);

    Path toPickup1;
    Path toShoot2;
    Path toPickup2;
    Path toPickup3;
    Path toShoot3;
    Path toPickup4;
    Path toShoot4;
    @Override
    public void setCore() {
        core = new AutoBotCoreV2(Alliance.BLUE);
        setTopicForStep("step");
    }

    @Override
    public void addActions() {
        addStep(core::actionShoot);
        addStep(core::actionSuck);
        addStep(() -> core.followPath(toPickup1));
        addStep(() -> core.followPath(toShoot2));

    }

    @Override
    public void buildPaths() {
        toPickup1 = Paths.line(upShootPose,firstPickup).constant(upShootPose);
        toShoot2 = Paths.line(firstPickup,downShootPose).constant(downShootPose);
        toPickup2 = Paths.line(downShootPose,secondPickupPose).constant(downShootPose);
        toPickup3 = Paths.curve(secondPickupPose,pickup3Control,thirdPickupPose).
                heading(
                Interpolator.piecewise()
                        .until(0.6, Interpolator.constant(secondPickupPose))
                        .until(0.8, Interpolator.linear(secondPickupPose, thirdPickupPose))
        );
        toShoot3 = Paths.line(thirdPickupPose,upShootPose).constant(upShootPose);
        toPickup4 = Paths.line(upShootPose,fourthPickupPose).constant(fourthPickupPose);
        toShoot4 = Paths.line(fourthPickupPose,upShootPose).constant(upShootPose);

    }
}
