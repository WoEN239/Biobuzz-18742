package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Modules.FSM.FSM;
import org.firstinspires.ftc.teamcode.Modules.Odometry.Pinpoint;

@TeleOp(name = "FieldCentric", group = "Drive")
public class FieldCentricTeleOp extends LinearOpMode {
    private final MecanumDrive drive = new MecanumDrive();
    private final Pinpoint odo = new Pinpoint();
    private final FSM fsm = new FSM();

    private double headingOffset = 0;

    @Override
    public void runOpMode() {
        drive.init(hardwareMap);
        odo.start(hardwareMap);
        fsm.start(hardwareMap);

        telemetry.addLine("Ready");
        telemetry.update();


        waitForStart();

        while (opModeIsActive()) {
            odo.update();

            if (gamepad1.options) {
                headingOffset = odo.getHeading();
            }

            double heading = odo.getHeading() - headingOffset;

            double forward = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            double slow = gamepad1.right_bumper ? 0.35 : 1.0;

            drive.driveFieldCentric(forward * slow, strafe * slow, turn * slow, heading);

            telemetry.addData("x", odo.getX());
            telemetry.addData("y", odo.getY());
            telemetry.addData("heading deg", Math.toDegrees(heading));
            telemetry.update();
        }

        drive.stop();
    }
}
