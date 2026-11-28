package org.firstinspires.ftc.teamcode.common.parts;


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

public class Shooter extends BlazingModule {

    @AutowireActuator
    ActuatorGroup shooterMotors;

    @AutowireActuator
    SmartMotor shooterMotor;


    @AutowireActuator
    ActuatorGroup shooterServos;

    @AutowireActuator
    SmartServo shooterDoorServo;
    public static double closePosition = 0;
    public static double openPosition = 1;

    Supplier<Double> rpmSupplier = null;

    boolean isOn = false;

    @Command
    public void setRPM(double rpm){
        if(rpm != 0){
            shooterMotors.setTarget(rpm);
        }
        else{
            shooterMotors.setPower(0);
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
        shooterServos.setTarget(position);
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

    }

    public void setController(Controller controller){
        shooterMotors.setController(controller);
    }

    @Override
    public void addTelemetry() {
        super.addTelemetry();
        telemetry.addData("Power",shooterMotor.getPower());
        telemetry.addData("Amps",shooterMotor.getDcMotor().getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Speed",shooterMotor.getTarget());
        telemetry.addData("Controller",shooterMotor.getController());
        telemetry.addData("Door target",shooterDoorServo.getTarget());
    }
}
