package org.firstinspires.ftc.teamcode.Monroe.Util;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

public class ArmController {

    public enum ArmState {
        Intake,
        Outtake,
        SpinUp,   // Spin flywheel without feeding a ball
        Shooting,
    }

    private final HardwareMap hardwareMap;
    private ArmState armState = null;

    // Hardware
    public DcMotorEx mainIntakeDcMotor;
    public DcMotorEx flywheelDcMotor;
    private CRServo hoodServo;
    private CRServo advancementServo;

    // ---- Tunables ----
    public static final double MAX_FLYWHEEL_RPM = 6000.0;
    public static final double MIN_FLYWHEEL_RPM = 0.0;
    public static final double FLYWHEEL_RPM_STEP = 100.0;
    public static double TICKS_PER_REV = 28.0; // Adjust if using a gearbox/different encoder

    public static double DC_MAIN_INTAKE_INTAKE = 0.5;
    public static double DC_MAIN_INTAKE_OUTTAKE = -0.5;

    // public static double DC_FLYWHEEL_BIG_BALL = 1500; // Commented out: small ball only
    public static double SMALL_BALL_DEFAULT_RPM = 6000.0;
    public static double FLYWHEEL_READY_TOLERANCE = 50.0; // ticks/sec

    public static double ADVANCEMENT_SERVO_FEED = 1;
    public static double ADVANCEMENT_SERVO_OUTTAKE = -1;

    public static double HOOD_SERVO_POWER;

    private double smallBallTargetRpm = SMALL_BALL_DEFAULT_RPM;

    public ArmController(HardwareMap hardwareMap) {
        this.hardwareMap = hardwareMap;
    }

    public void init() {
        mainIntakeDcMotor = hardwareMap.get(DcMotorEx.class, "mainIntake");
        flywheelDcMotor = hardwareMap.get(DcMotorEx.class, "flywheel");
        hoodServo = hardwareMap.get(CRServo.class, "hood");
        advancementServo = hardwareMap.get(CRServo.class, "advancementServo");

        mainIntakeDcMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelDcMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        mainIntakeDcMotor.setDirection(DcMotorSimple.Direction.REVERSE); // TODO placeholder
        flywheelDcMotor.setDirection(DcMotorSimple.Direction.REVERSE);   // TODO placeholder
    }

    public void adjustSmallBallRpm(double deltaRpm) {
        smallBallTargetRpm = Range.clip(smallBallTargetRpm + deltaRpm, MIN_FLYWHEEL_RPM, MAX_FLYWHEEL_RPM);
    }

    public void setSmallBallRpm(double rpm) {
        smallBallTargetRpm = Range.clip(rpm, MIN_FLYWHEEL_RPM, MAX_FLYWHEEL_RPM);
    }

    public double getSmallBallTargetRpm() {
        return smallBallTargetRpm;
    }

    public double getSmallBallActualRpm() {
        return ticksPerSecToRpm(flywheelDcMotor.getVelocity());
    }

    public double rpmToTicksPerSec(double rpm) {
        double clampedRpm = Range.clip(rpm, MIN_FLYWHEEL_RPM, MAX_FLYWHEEL_RPM);
        return (clampedRpm / 60.0) * TICKS_PER_REV;
    }

    public double ticksPerSecToRpm(double ticksPerSec) {
        return (ticksPerSec / TICKS_PER_REV) * 60.0;
    }

    public void updateArm(ArmState state, double hoodDirection) { //hood direction: 1 = stop; 2 = up; 3 = down
        updateArm(state, hoodDirection, false);
    }

    /**
     * @param state            what the arm should be doing
     * @param hoodDirection    true if hood needs to move upwards
     * @param bigBall          commented out (small ball only)
     */
    public void updateArm(ArmState state, double hoodDirection, boolean bigBall) {
        armState = state;

        double mainIntakePower = 0;
        double flywheelVelocity = 0;
        double advancementPower = 0;

        double targetVelocity = rpmToTicksPerSec(smallBallTargetRpm);
        // if (bigBall) { /* Big ball logic disabled */ }

        switch (state) {
            case Intake:
                mainIntakePower = DC_MAIN_INTAKE_INTAKE;
                advancementPower = 0.0;
                flywheelVelocity = 0.0;
                break;
            case Outtake:
                mainIntakePower = DC_MAIN_INTAKE_OUTTAKE;
                advancementPower = ADVANCEMENT_SERVO_OUTTAKE;
                flywheelVelocity = 0.0;
                break;
            case SpinUp:
                // Keep the intake running and bring the flywheel to speed, but do not feed yet.
                mainIntakePower = DC_MAIN_INTAKE_INTAKE;
                advancementPower = 0.0;
                flywheelVelocity = targetVelocity;
                break;
            case Shooting:
                mainIntakePower = DC_MAIN_INTAKE_INTAKE;
                flywheelVelocity = targetVelocity;
                if (isFlywheelAtSpeed(flywheelVelocity)) {
                    advancementPower = ADVANCEMENT_SERVO_FEED;
                }
                break;
        }
        if (hoodDirection == 2)  HOOD_SERVO_POWER = 0.1;
        if (hoodDirection == 3)  HOOD_SERVO_POWER = -0.1;
        else                     HOOD_SERVO_POWER = 0;
        mainIntakeDcMotor.setPower(mainIntakePower);
        flywheelDcMotor.setVelocity(flywheelVelocity);
        hoodServo.setPower(HOOD_SERVO_POWER);
        advancementServo.setPower(advancementPower);
    }

    public boolean isFlywheelAtSpeed(double targetVelocity) {
        return Math.abs(flywheelDcMotor.getVelocity() - targetVelocity) <= FLYWHEEL_READY_TOLERANCE;
    }

    public ArmState getState() {
        return armState;
    }

    public void stop() {
        mainIntakeDcMotor.setPower(0);
        flywheelDcMotor.setVelocity(0);
        //advancementServo.setPower(0);
    }
}