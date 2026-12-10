package org.firstinspires.ftc.teamcode.Monroe;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Monroe.Util.ArmController;
import org.firstinspires.ftc.teamcode.pedro.Constants;
@TeleOp(name = "Example TeleOp")
public class Drive extends OpMode {

    ArmController armController;

    ArmController.ArmState armState;

    public double drivingPower = 0.8;
    double forwardPower;
    double lateralPower;
    double turnPower;

    private Follower follower;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        armController.init(hardwareMap);
    }
    @Override
    public void loop() {
        //Driving
        forwardPower = -gamepad1.left_stick_y * drivingPower;
        lateralPower = -gamepad1.left_stick_x * drivingPower;
        turnPower = -gamepad1.right_stick_x * drivingPower;

        //Actions
        if (gamepad1.a) {
            armState = ArmController.ArmState.Intake;
        }
        if (gamepad1.b) {
            armState = ArmController.ArmState.Outtake;
        }
        if (gamepad1.right_trigger_pressed) {
            armState = ArmController.ArmState.Shooting;
        }
        if (gamepad1.left_bumper) {
            drivingPower = 0.5;
        }
        else {
            drivingPower = 0.8;
        }

        armController.updateArm(armState, 0.5); //servo angle is placeholder
        follower.manual(forwardPower, lateralPower, turnPower);
        follower.update();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("arm state", armState);
        telemetry.update();
    }
}