package org.firstinspires.ftc.teamcode.Modules.Transfer;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@Config
public class Transfer {

    public static double close = 0;
    public static double open = 1;
    DcMotorEx transfer;
    Servo door;
    public void start(HardwareMap hardwareMap){
        door = hardwareMap.get(Servo.class, "door");

        transfer = hardwareMap.get(DcMotorEx.class, "transfer");

    }

    TRANSFER_MODE transferMode = TRANSFER_MODE.OFF;

    public void off(){
        transferMode = TRANSFER_MODE.OFF;
    }

    public void on(){
        transferMode = TRANSFER_MODE.ON;
    }
    public void reverse(){
        transferMode = TRANSFER_MODE.REVERSE;
    }

    public static double power = 0.77;
    public static double pose = close;

    public void close(){
        pose = close;
    }

    public void  open(){
        pose = open;
    }

    public void update(){
        switch (transferMode){
            case ON:
                transfer.setPower(power);
                break;
            case OFF:
                transfer.setPower(0);
                break;
            case REVERSE:
                transfer.setPower(-power);
                break;
        }
        door.setPosition(pose);
    }
}
