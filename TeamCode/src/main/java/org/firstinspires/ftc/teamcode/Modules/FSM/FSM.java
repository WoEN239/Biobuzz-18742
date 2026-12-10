package org.firstinspires.ftc.teamcode.Modules.FSM;


import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Modules.Brush.Brush;
import org.firstinspires.ftc.teamcode.Modules.Flywheel.Flywheel;
import org.firstinspires.ftc.teamcode.Modules.Flywheel.FlywheelConstants;
import org.firstinspires.ftc.teamcode.Modules.Odometry.Pinpoint;
import org.firstinspires.ftc.teamcode.Modules.Transfer.Transfer;
import org.firstinspires.ftc.teamcode.Modules.Turret.Turret;

import java.util.function.Supplier;

public class FSM {

    Brush brush = new Brush();
    Flywheel flywheel = new Flywheel();
    Transfer transfer = new Transfer();
    Turret turret = new Turret();
    public HardwareMap hardwareMap;

    ElapsedTime timer = new ElapsedTime();

    private FSM_STATE state = FSM_STATE.DRIVE;

    public Pinpoint pinpoint = new Pinpoint();

    private FSM_STATE target = FSM_STATE.DRIVE;
    public void setState(FSM_STATE state) {
        this.state = state;
    }

    public FSM_STATE getState() {
        return state;
    }

    public void start(HardwareMap hardwareMap){
        this.hardwareMap = hardwareMap;
        brush.start(hardwareMap);
        flywheel.start(hardwareMap, pinpoint);
        transfer.start(hardwareMap);
        pinpoint.start(hardwareMap);
        turret.start(hardwareMap);
    }


    public void updateStates() {
        switch (state) {
            case EAT:
                target = FSM_STATE.EAT;
                transfer.close();
                transfer.on();
                brush.on();
                break;
            case REVERSE:
                target = FSM_STATE.REVERSE;
                transfer.reverse();
                brush.reverse();
                transfer.close();
                break;
            case DRIVE:
                target = FSM_STATE.DRIVE;
                transfer.off();
                transfer.close();
                brush.off();
                break;
            case SHOOT:
                target = FSM_STATE.EAT;

               brush.off();
                transfer.open();


                if(timer.seconds() > 0.2) {
                    transfer.on();
                    if(timer.seconds() > 0.5)
                        setState(FSM_STATE.EAT);
                }
                break;
        }
    }

    public void update(){
        if (target == state)
            timer.reset();
        updateStates();


        ///тут написать угол расчет


        transfer.update();
        brush.update();
          flywheel.update();
        pinpoint.update();

    }
}
