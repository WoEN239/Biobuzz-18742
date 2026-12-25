package org.firstinspires.ftc.teamcode.blaze;


import org.firstinspires.ftc.teamcode.blaze.MultiThread.SyncTopicBus;

import java.util.ArrayList;
import java.util.List;

public abstract class BlazeAutoOpMode<Core extends BlazeCommon> extends BlazeOpMode {
    protected Core  core;
    private List<Runnable> autoSequence;
    private Runnable currentAction = null;
    protected int currentStep = 0;
    protected boolean autoStarted = false;
    @Override
    public void initHotWrite() {
        autoSequence = new ArrayList<>();
        setCore();
        core.allModulesInit();
        core.init();

        buildPaths();
        addActions();
    }

    public abstract void setCore();
    public abstract void addActions();

    protected void addStep(Runnable action) {
        autoSequence.add(action);
    }


    protected void setTopicForStep(String eventTopic) {
        SyncTopicBus.subscribe(eventTopic, done -> runNextStep());
    }

    protected void runNextStep() {
        if (currentStep < autoSequence.size()) {
            currentAction = autoSequence.get(currentStep);
            currentStep++;
        } else {
            stop();
        }
    }

    @Override
    public void loop() {
        super.loop();
        if (!autoStarted) {
            autoStarted = true;
            runNextStep();
        }
        currentAction.run();
    }


    @Override
    public void loopHotWrite() {
        core.update();
    }

    @Override
    public void onStartHotWrite() {
        core.onStart();
    }


    public abstract void buildPaths();
}
