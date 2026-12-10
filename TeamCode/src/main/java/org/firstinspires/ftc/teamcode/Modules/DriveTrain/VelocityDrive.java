package org.firstinspires.ftc.teamcode.Modules.DriveTrain;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.PIDFController;

@Config
public class VelocityDrive {
    public static double maxVelX = 104;
    public static double maxVelY = 104;
    public static double maxOmega = 10;

    public static double kPX = 0.02, kIX = 0.0, kDX = 0.0, kFX = 0.0096153846153846;
    public static double kPY = 0.02, kIY = 0.0, kDY = 0.0, kFY = 0.0096153846153846;
    public static double kPW = 0.08, kIW = 0.0, kDW = 0.0, kFW = 0.0980392156862745;


    public static boolean holdWhileTurning = false;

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

        boolean trans = Math.abs(targetVx ) >= deadzone*maxVelX
                || Math.abs(targetVy) >=deadzone*maxVelY;



        pidX.setCoefficients(kPX, kIX, kDX, kFX);
        pidY.setCoefficients(kPY, kIY, kDY, kFY);
        pidW.setCoefficients(kPW, kIW, kDW, kFW);
        pidX.setIntegralLimit(integralLimit);
        pidY.setIntegralLimit(integralLimit);
        pidW.setIntegralLimit(integralLimit);


        pidW.setSetpoint(targetOmega);

        double fieldX = 0;
        double fieldY = 0;
        double w = pidW.calculate(omega);


        if(trans || holdWhileTurning){
            pidX.setSetpoint(targetVx);
            pidY.setSetpoint(targetVy);
            fieldX = pidX.calculate(vx);
            fieldY = pidY.calculate(vy);
        }else{
            pidX.reset();
            pidY.reset();
        }

        double cos = Math.cos(headingRad);
        double sin = Math.sin(headingRad);

        double forward = fieldX * cos + fieldY * sin;
        double left = -fieldX * sin + fieldY * cos;

        drive.driveRobotCentric(forward, -left, -w);
    }
}
