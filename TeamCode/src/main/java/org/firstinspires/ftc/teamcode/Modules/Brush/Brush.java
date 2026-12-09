package org.firstinspires.ftc.teamcode.Modules.Brush;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Config
public class Brush {

    DcMotorEx brush;
    public void start(HardwareMap hardwareMap){
        brush = hardwareMap.get(DcMotorEx.class, "intake");
    }

    private BRUSH_MOTORS mode = BRUSH_MOTORS.ON;

    public void on(){
        mode = BRUSH_MOTORS.ON;
    }

    public void off(){
        mode = BRUSH_MOTORS.OFF;
    }

    public void reverse(){
        mode = BRUSH_MOTORS.REVERSE;
    }

    public static double power = 0.7;

    public void update(){
        switch (mode){
            case OFF:
                brush.setPower(0);
                break;
            case ON:
                brush.setPower(power);
                break;
            case REVERSE:
                brush.setPower(-power);
                break;
        }
    }
}
