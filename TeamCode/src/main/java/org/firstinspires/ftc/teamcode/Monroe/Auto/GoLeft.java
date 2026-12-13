package org.firstinspires.ftc.teamcode.Monroe.Auto;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;

import org.firstinspires.ftc.teamcode.Monroe.Util.ArmController;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "go left", group = "Monroe")
public class GoLeft extends OpMode {
    private Follower follower;
    private ArmController armController;
    private PoseFactory p = PoseFactory.degrees();

    Pose start = p.of(8, 60, 0);
    Pose parkLeg1 = p.of(12, 60, 0);
    Pose park = p.of(12, 90, 0);

    private Path Park1() {return line(start, parkLeg1).linear(start, parkLeg1);}
    private Path Park2() {return line(parkLeg1, park).linear(parkLeg1, park);}
    private Command autoRoutine() {
        return sequential(
                follow(follower, Park1()),
                follow(follower, Park2())
        );
    }
    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
    }

    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }
}
