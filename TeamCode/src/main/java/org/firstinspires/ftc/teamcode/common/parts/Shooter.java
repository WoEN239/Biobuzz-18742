package org.firstinspires.ftc.teamcode.common.parts;


import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.blaze.Actuators.SmartMotor;
import org.firstinspires.ftc.teamcode.blaze.Actuators.Servo.SmartServo;
import org.firstinspires.ftc.teamcode.blaze.Anotations.AutowireActuator;
import org.firstinspires.ftc.teamcode.blaze.Anotations.BlazeModule;
import org.firstinspires.ftc.teamcode.blaze.Anotations.Command;
import org.firstinspires.ftc.teamcode.blaze.Anotations.InitWithTelemetry;
import org.firstinspires.ftc.teamcode.blaze.Controllers.Controller;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.BlazingModule;
import org.firstinspires.ftc.teamcode.blaze.ModuleSubsystem.PowerTrainSubsystem.ActuatorGroup;

import java.util.function.Supplier;

@BlazeModule
@InitWithTelemetry
@Config
public class Shooter extends BlazingModule {


    @AutowireActuator
    SmartMotor shooterMotor;

    @AutowireActuator
    SmartMotor shooterMotor2;


    @AutowireActuator
    SmartServo shooterServo;

    @AutowireActuator
    SmartServo shooterDoorServo;
    public static double closePosition = 0.73;
    public static double openPosition = 0.95;

    Supplier<Double> rpmSupplier = null;

    boolean isOn = false;

    @Command
    public void setRPM(double rpm){
        if(rpm != 0){
            shooterMotor.setTarget(rpm);
            shooterMotor2.setPower(shooterMotor.getPower());
        }
        else{
            shooterMotor2.setPower(0);
            shooterMotor.setPower(0);
        }

    }

    public void setRpmSupplier(Supplier<Double> rpmSupplier) {
        this.rpmSupplier = rpmSupplier;
    }
    @Command
    public void toggle(){

        if(isOn){
            isOn = false;
            closeDoor();
        }
        else{
            isOn = true;
            openDoor();
        }

    }

    public void setShooterPosition(double position){
        shooterServo.setTarget(position);
    }

    @Command
    public void openDoor(){
        shooterDoorServo.setTarget(openPosition);
    }

    @Command
    public void closeDoor(){
        shooterDoorServo.setTarget(closePosition);
    }


    @Override
    public void update() {
        shooterMotor.update();
        shooterMotor2.update();
    }

    public void setController(Controller controller){
        //2C 0E
    }

    @Override
    public void addTelemetry() {
        super.addTelemetry();
        telemetry.addData("Power",shooterMotor.getPower());
        telemetry.addData("Power2",shooterMotor2.getPower());
        telemetry.addData("Amps",shooterMotor.getDcMotor().getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Speed",shooterMotor.getTarget());
        telemetry.addData("Speed2",shooterMotor2.getTarget());
        telemetry.addData("Controller",shooterMotor.getController());
        telemetry.addData("Door target",shooterDoorServo.getTarget());
    }
}
