package org.firstinspires.ftc.teamcode.common.tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp
public class TestPinpoint extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class,"pinpoint");
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setOffsets(-26.75,-95, DistanceUnit.MM);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();

        FtcDashboard dashboard = FtcDashboard.getInstance();
        TelemetryPacket packet = new TelemetryPacket();
        waitForStart();
        while (opModeIsActive()){
            pinpoint.update();
            double x = pinpoint.getPosition().getX(DistanceUnit.MM);
            double y = pinpoint.getPosition().getY(DistanceUnit.MM);
            double heading= pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
            packet.put("x",x);
            packet.put("y",y);
            packet.put("heading",heading);
            dashboard.sendTelemetryPacket(packet);
            packet.clearLines();
            telemetry.addData("x",x);
            telemetry.addData("y",y);
            telemetry.addData("heading",heading);
            telemetry.update();
        }
    }
}
