package org.firstinspires.ftc.teamcode.Monroe.Auto;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.follower.Follower;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class RedInstaPark extends OpMode {
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    //Poses format: p.of(x value, y value, heading in degrees);
    private final Pose startPose = p.of(100,24,0);
    private final Pose backRedShoot = p.of(58, 37, 90);
    private final Pose frontRedShoot = p.of(58,107,270);
    private final Pose backBlueShoot = p.of(83,35,90);
    private final Pose frontBlueShoot = p.of(84,106,270);
    private final Pose parkBlue = p.of(141,36,180);
    private final Pose parkRed = p.of(13.7,118.5,90);
    private final Pose parkRedTransition = p.of(13.7, 37, 90);
    private final Pose startBackRed = p.of(60,8,90);
    private final Pose startFrontRed = p.of(60,132,270);
    private final Pose startBackBlue = p.of(85,8,90);
    private final Pose startFrontBlue = p.of(85,132,270);


    //Paths
    private Path parkTransition() {
        return line(startBackRed, parkRedTransition).linear(startBackRed,parkRedTransition);
    }
    private Path park() {
        return line(parkRedTransition, parkRed).linear(parkRedTransition, parkRed);
    }

    private Command autoRoutine() {
        return sequential(
                follow(follower, parkTransition()),
                follow(follower,park())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(startBackRed);
        follower.update();
    }
    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }
}
