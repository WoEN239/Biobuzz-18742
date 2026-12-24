package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.blaze.Alliance;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazeTeleOp;

@Autonomous
public class NewAuto extends BlazeTeleOp<AutoBotCoreV2> {
    @Override
    public void createCore() {
        core = new AutoBotCoreV2(Alliance.BLUE);
    }
}
