package org.firstinspires.ftc.teamcode.Monroe;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Monroe.Util.ArmController;
import org.firstinspires.ftc.teamcode.Monroe.Util.ArmController.ArmState;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Drive", group = "Monroe")
public class Drive extends OpMode {

    private Drivetrain drivetrain;
    private ArmController armController;

    private final double drivingPower = 0.8;

    // null = arm off. Pressing a button switches to that state; pressing the same button again turns the arm off.
    private ArmState armState = null;

    // private boolean bigBall = false; // Commented out: small ball only

    // for button edge detection
    private boolean lastA;
    private boolean lastDpadUp;
    private boolean lastDpadDown;
    private boolean lastDpadLeft;
    private boolean lastDpadRight;
    private double hoodDirection;
    private boolean lastRightBumper, lastLeftBumper, lastRightTrigger;

    @Override
    public void init() {
        armController = new ArmController(hardwareMap);
        armController.init();

        // Same drive call the built-in "Driving Test" in Tests.java uses.
        drivetrain = new Mecanum(hardwareMap, Constants.drivetrainConfig);
    }

    @Override
    public void loop() {
        // ---- Driving ----
        double forward = -gamepad1.left_stick_y * drivingPower;
        double lateral = -gamepad1.left_stick_x * drivingPower;
        double turn = -gamepad1.right_stick_x * drivingPower;
        drivetrain.drive(new DrivePowers(forward, lateral, turn), true);

        // ---- Controls ----
        boolean rightTrigger = gamepad1.right_trigger > 0.5;

        if (gamepad1.right_bumper && !lastRightBumper) armState = toggle(armState, ArmState.Intake);
        if (gamepad1.left_bumper && !lastLeftBumper)   armState = toggle(armState, ArmState.Outtake);
        if (rightTrigger && !lastRightTrigger)         armState = toggle(armState, ArmState.Shooting);

        // if (gamepad1.a && !lastA) bigBall = !bigBall; // Commented out: small ball only
        if (gamepad1.dpad_up) hoodDirection = 2;
        else if (gamepad1.dpad_down) hoodDirection = 3;
        else hoodDirection = 1;

        if (gamepad1.dpad_left && !lastDpadLeft) {
            armController.adjustSmallBallRpm(-ArmController.FLYWHEEL_RPM_STEP);
        }
        if (gamepad1.dpad_right && !lastDpadRight) {
            armController.adjustSmallBallRpm(ArmController.FLYWHEEL_RPM_STEP);
        }


        lastRightBumper = gamepad1.right_bumper;
        lastLeftBumper = gamepad1.left_bumper;
        lastRightTrigger = rightTrigger;
        lastA = gamepad1.a;
        lastDpadUp = gamepad1.dpad_up;
        lastDpadDown = gamepad1.dpad_down;
        lastDpadLeft = gamepad1.dpad_left;
        lastDpadRight = gamepad1.dpad_right;

        if (armState != null) {
            armController.updateArm(armState, false);
        } else {
            armController.stop();
        }

        armController.hoodUpdate(hoodDirection);

        telemetry.addData("Arm state", armState == null ? "OFF" : armState);
        telemetry.addData("Ball size", "small (big ball disabled)");
        telemetry.addData("Target RPM", "%.0f", armController.getSmallBallTargetRpm());
        telemetry.addData("Actual RPM", "%.0f", armController.getSmallBallActualRpm());
        //telemetry.addData("Flywheel velocity", armController.flywheelDcMotor.getVelocity());
        telemetry.addData("hood direction", hoodDirection);
        telemetry.addData("hood speed", armController.hoodServoPower);
        telemetry.update();
    }

    // Same state pressed again -> off (null); otherwise switch to the new state.
    private ArmState toggle(ArmState current, ArmState requested) {
        return current == requested ? null : requested;
    }

    @Override
    public void stop() {
        armController.stop();
    }
}