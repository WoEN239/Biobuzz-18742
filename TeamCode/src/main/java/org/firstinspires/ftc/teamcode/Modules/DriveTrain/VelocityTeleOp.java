package org.firstinspires.ftc.teamcode.Modules.DriveTrain;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;


import org.firstinspires.ftc.teamcode.Modules.FSM.FSM;
import org.firstinspires.ftc.teamcode.Modules.FSM.FSM_STATE;
import org.firstinspires.ftc.teamcode.Modules.Odometry.Pinpoint;

@Config
@TeleOp(name = "VelocityDrive", group = "Drive")
public class VelocityTeleOp extends LinearOpMode {
    public static boolean openLoop = false;

    private final MecanumDrive mecanum = new MecanumDrive();
    private final VelocityDrive velocityDrive = new VelocityDrive(mecanum);
    private final Pinpoint odo = new Pinpoint();
    private final FSM fsm = new FSM();

    private double headingOffset = 0;
    private double maxSeenVx = 0;
    private double maxSeenVy = 0;
    private double maxSeenW = 0;

    @Override
    public void runOpMode() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        mecanum.init(hardwareMap);
        odo.start(hardwareMap);
        fsm.start(hardwareMap);

        telemetry.addLine("Ready");


        ElapsedTime timer = new ElapsedTime();
        telemetry.update();

        waitForStart();

        timer.reset();

        while (opModeIsActive()) {
            odo.update();

            if (gamepad1.options) {
                headingOffset = odo.getHeading();
                velocityDrive.reset();
            }

            double heading = odo.getHeading() - headingOffset;
            double cosO = Math.cos(headingOffset);
            double sinO = Math.sin(headingOffset);

            double rawVx = odo.getVelX();
            double rawVy = odo.getVelY();
            double vx = rawVx * cosO + rawVy * sinO;
            double vy = -rawVx * sinO + rawVy * cosO;
            double omega = odo.getHeadingVelocity();

            double slow = gamepad1.right_bumper ? 0.35 : 1.0;

            double stickForward = -gamepad1.left_stick_y * slow;
            double stickStrafe = gamepad1.left_stick_x * slow;
            double stickTurn = gamepad1.right_stick_x * slow;

            if (openLoop) {
                mecanum.driveFieldCentric(stickForward, stickStrafe, stickTurn, heading);
            } else {
                double targetVx = stickForward * velocityDrive.maxVelX;
                double targetVy = -stickStrafe * velocityDrive.maxVelY;
                double targetW = -stickTurn * velocityDrive.maxOmega;

                velocityDrive.drive(targetVx, targetVy, targetW, vx, vy, omega, heading);

                telemetry.addData("target vx", targetVx);
                telemetry.addData("target vy", targetVy);
                telemetry.addData("target omega", targetW);
            }



            if(gamepad1.left_bumper){
                fsm.setState(FSM_STATE.SHOOT);
                timer.reset();
            }

            if(gamepad1.left_trigger > 0.1)
                fsm.setState(FSM_STATE.EAT);
            if(gamepad1.left_trigger < 0.1 && timer.seconds() > 1)
                fsm.setState(FSM_STATE.DRIVE);


            maxSeenVx = Math.max(maxSeenVx, Math.abs(vx));
            maxSeenVy = Math.max(maxSeenVy, Math.abs(vy));
            maxSeenW = Math.max(maxSeenW, Math.abs(omega));

            telemetry.addData("openLoop", openLoop);
            telemetry.addData("vx in/s", vx);
            telemetry.addData("vy in/s", vy);
            telemetry.addData("x", odo.getX());
            telemetry.addData("y", odo.getY());

            telemetry.addData("omega rad/s", omega);
            telemetry.addData("heading deg", Math.toDegrees(heading));
            telemetry.addData("max vx", maxSeenVx);
            telemetry.addData("max vy", maxSeenVy);
            telemetry.addData("max omega", maxSeenW);
            telemetry.update();
            fsm.update();
        }

        mecanum.stop();
    }
}
