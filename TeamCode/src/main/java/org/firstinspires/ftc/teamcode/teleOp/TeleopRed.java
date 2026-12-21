package org.firstinspires.ftc.teamcode.teleOp;

import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazeTeleOp;

public class TeleopRed  extends BlazeTeleOp<TeleOpCommonV2> {
    @Override
    public void createCore() {
        core=new TeleOpCommonV2(Alliance.RED);
    }
}
