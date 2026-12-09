package org.firstinspires.ftc.teamcode.Modules.DriveTrain;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.PIDFController;

@Config
public class VelocityDrive {
    public static double maxVelX = 72.7;
    public static double maxVelY = 52.3;
    public static double maxOmega = 6.0;

    public static double kPX = 0.02, kIX = 0.0, kDX = 0.0, kFX = 0.01375;
    public static double kPY = 0.02, kIY = 0.0, kDY = 0.0, kFY = 0.0191;
    public static double kPW = 0.08, kIW = 0.0, kDW = 0.0, kFW = 0.1667;

    public static double integralLimit = 0.25;
    public static double deadzone = 0.02;

    private final MecanumDrive drive;

    private final PIDFController pidX = new PIDFController(kPX, kIX, kDX, kFX);
    private final PIDFController pidY = new PIDFController(kPY, kIY, kDY, kFY);
    private final PIDFController pidW = new PIDFController(kPW, kIW, kDW, kFW);

    public VelocityDrive(MecanumDrive drive) {
        this.drive = drive;
        pidX.setOutputLimits(-1, 1);
        pidY.setOutputLimits(-1, 1);
        pidW.setOutputLimits(-1, 1);
    }

    public void reset() {
        pidX.reset();
        pidY.reset();
        pidW.reset();
    }

    public void drive(double targetVx, double targetVy, double targetOmega,
                      double vx, double vy, double omega, double headingRad) {
        boolean idle = Math.abs(targetVx) < deadzone * maxVelX
                && Math.abs(targetVy) < deadzone * maxVelY
                && Math.abs(targetOmega) < deadzone * maxOmega;

        if (idle) {
            reset();
            drive.stop();
            return;
        }

        pidX.setCoefficients(kPX, kIX, kDX, kFX);
        pidY.setCoefficients(kPY, kIY, kDY, kFY);
        pidW.setCoefficients(kPW, kIW, kDW, kFW);
        pidX.setIntegralLimit(integralLimit);
        pidY.setIntegralLimit(integralLimit);
        pidW.setIntegralLimit(integralLimit);

        pidX.setSetpoint(targetVx);
        pidY.setSetpoint(targetVy);
        pidW.setSetpoint(targetOmega);

        double fieldX = pidX.calculate(vx);
        double fieldY = pidY.calculate(vy);
        double w = pidW.calculate(omega);

        double cos = Math.cos(headingRad);
        double sin = Math.sin(headingRad);

        double forward = fieldX * cos + fieldY * sin;
        double left = -fieldX * sin + fieldY * cos;

        drive.driveRobotCentric(forward, -left, -w);
    }
}
