package org.firstinspires.ftc.teamcode.Monroe.Auto;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Monroe.Util.ArmController;
import org.firstinspires.ftc.teamcode.Monroe.Util.ArmController.ArmState;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Red Auto", group = "Monroe")
public class RedInstaPark extends OpMode {
    private Follower follower;
    private ArmController armController;
    private final PoseFactory p = PoseFactory.degrees();

    private static final double SPINUP_SECONDS = 3.0;
    private static final double SHOOTING_SECONDS = 8.0;
    private static final double DEFAULT_HOOD_ANGLE = 0.5;

    // Poses format: p.of(x value, y value, heading in degrees);
    private final Pose backRedShoot = p.of(58, 37, 90);
    private final Pose frontRedShoot = p.of(58, 107, 270);
    private final Pose backBlueShoot = p.of(83, 35, 90);
    private final Pose frontBlueShoot = p.of(84, 106, 270);
    private final Pose parkBlue = p.of(141, 36, 180);
    private final Pose parkRed = p.of(18, 120, 180);
    private final Pose parkRedClear = p.of(20, 24, 90); // Waypoint to clear the center area
    private final Pose startBackRed = p.of(65, 18, 90);
    private final Pose startFrontRed = p.of(60, 132, 270);
    private final Pose startBackBlue = p.of(85, 8, 90);
    private final Pose startFrontBlue = p.of(85, 132, 270);

    // Paths (defined right here in RedAuto)
    private Path parkLeg1;
    private Path parkLeg2;

    private Path buildParkLeg1() {
        return line(startBackRed, parkRedClear).linear(startBackRed.heading(), parkRedClear.heading());
    }

    private Path buildParkLeg2() {
        return line(parkRedClear, parkRed).linear(parkRedClear.heading(), parkRed.heading());
    }

    private final ElapsedTime stateTimer = new ElapsedTime();
    private int pathState = 0;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startBackRed);

        parkLeg1 = buildParkLeg1();
        parkLeg2 = buildParkLeg2();

        armController = new ArmController(hardwareMap);
        armController.init();
    }

    @Override
    public void start() {
        stateTimer.reset();
        pathState = 1; // 1 = SpinUp (3s), 2 = Shooting (8s), 3 = Leg 1, 4 = Leg 2, 5 = Done
    }

    @Override
    public void loop() {
        follower.update();

        switch (pathState) {
            case 1: // SpinUp for 3 seconds
                armController.updateArm(ArmState.SpinUp, 1, false);
                if (stateTimer.seconds() >= SPINUP_SECONDS) {
                    stateTimer.reset();
                    pathState = 2;
                }
                break;

            case 2: // Shooting for 8 seconds
                armController.updateArm(ArmState.Shooting, 1, false);
                if (stateTimer.seconds() >= SHOOTING_SECONDS) {
                    armController.stop();
                    follower.follow(parkLeg1);
                    pathState = 3;
                }
                break;

            case 3: // Drive to clear waypoint
                if (follower.atParametricEnd()) {
                    follower.follow(parkLeg2);
                    pathState = 4;
                }
                break;

            case 4: // Drive to final park pose
                if (follower.atParametricEnd()) {
                    pathState = 5;
                }
                break;

            case 5:
                break; // done
        }

        telemetry.addData("pathState", pathState);
        telemetry.addData("stateTimer (s)", "%.2f", stateTimer.seconds());
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("headingDeg", Math.toDegrees(follower.pose().heading()));
        telemetry.update();
    }

    @Override
    public void stop() {
        armController.stop();
    }
}