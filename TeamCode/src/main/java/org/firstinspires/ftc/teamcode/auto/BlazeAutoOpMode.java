package org.firstinspires.ftc.teamcode.auto;

import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.teleOp.TeleOpCommonV2;

public class BlazeAutoOpMode extends org.firstinspires.ftc.teamcode.blaze.BlazeAutoOpMode<TeleOpCommonV2> {
    @Override
    public void setCore() {
        core = new TeleOpCommonV2(Alliance.BLUE);
        setTopicForStep("step");
    }




    @Override
    public void addActions() {

    }

    @Override
    public void buildPaths() {

    }
}
