package org.firstinspires.ftc.teamcode.Monroe.Auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.follower.Follower;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.pedro.Constants;

public class RedAuto extends OpMode {
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    //Poses format: p.of(x value, y value, heading in degrees);
    private final Pose startPose = p.of(100,24,0);
    private final Pose backRedShoot = p.of(58, 37, 90);
    private final Pose frontRedShoot = p.of(58,107,270);
    private final Pose backBlueShoot = p.of(83,35,90);
    private final Pose frontBlueShoot = p.of(84,106,270);
    private final Pose parkBlue = p.of(141,36,180);
    private final Pose parkRed = p.of(0,107,0);
    private final Pose startBackRed = p.of(60,8,90);
    private final Pose startFrontRed = p.of(60,132,270);
    private final Pose startBackBlue = p.of(85,8,90);
    private final Pose startFrontBlue = p.of(85,132,270)


    //Paths
    private Path park() {
        return line(startFrontRed, parkRed).linear(startFrontRed,parkRed);
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
    }
    @Override
    public void start() {

    }

    @Override
    public void loop() {

    }
}
