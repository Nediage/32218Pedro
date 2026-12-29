package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import static com.pedropathing.api.Paths.*;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
// Verify these two against your Ivy version (see note below):
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;

@Autonomous(name = "Red Hive", group = "Pedro")
public class RedHive extends OpMode {
    private DcMotor intake, feeder, lShooter, rShooter;
    private Servo actuator, arm;
    private boolean wide;

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose startPose   = p.of(59, 136, 90);
    private final Pose scorePose   = p.of(59, 120, 90);
    private final Pose flowerPose  = p.of(48, 136, 180);
    private final Pose parkPose    = p.of(8, 122, 0);
    private final Pose controlPose = p.of(48, 120, 180);

    private Path startToScore()  { return line(startPose, scorePose).linear(startPose, scorePose); }
    private Path scoreToFlower() { return curve(scorePose, controlPose, flowerPose).linear(scorePose, flowerPose); }
    private Path flowerToScore() { return curve(flowerPose, controlPose, scorePose).linear(flowerPose, scorePose); }
    private Path park()          { return line(scorePose, parkPose).linear(scorePose, parkPose); }

    // ---- Actions as Commands (these run when the sequence reaches them) ----
    private Command shooters(boolean on) {
        return instant(() -> {
            double pw = on ? 0.3 : 0.0;
            lShooter.setPower(pw);
            rShooter.setPower(pw);
        });
    }
    private Command intake(boolean on) {
        return instant(() -> intake.setPower(on ? 0.8 : 0.0));
    }
    private Command arm(int pos) {
        return instant(() -> arm.setPosition(pos == 0 ? 0.13 : 0.59));
    }
    private Command shoot() {
        return sequential(
                instant(() -> { feeder.setPower(1.0); intake.setPower(1.0); }),
                waitMs(2000),
                instant(() -> { feeder.setPower(0.0); intake.setPower(0.0); })
        );
    }
    private Command actuator(boolean wide) { return instant(() -> actuator.setPosition(wide ? 0.16 : 0.45));
    }

    private Command autoRoutine() {
        return sequential(
                shooters(true),
                actuator(true),
                follow(follower, startToScore()),
                waitMs(500),              // let shooters spin up; tune this
                shoot(),
                shooters(false),
                arm(1),
                follow(follower, scoreToFlower()),
                intake(true),
                follow(follower, flowerToScore()),
                arm(0),
                shooters(true),
                intake(false),
                waitMs(1000),
                shoot(),
                shooters(false),
                follow(follower, park())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();

        intake   = hardwareMap.get(DcMotor.class, "intake");
        feeder   = hardwareMap.get(DcMotor.class, "feeder");
        lShooter = hardwareMap.get(DcMotor.class, "leftShooter");
        rShooter = hardwareMap.get(DcMotor.class, "rightShooter");
        actuator = hardwareMap.get(Servo.class, "actuator");
        arm      = hardwareMap.get(Servo.class, "arm");

        intake.setDirection(DcMotor.Direction.REVERSE);
        feeder.setDirection(DcMotor.Direction.REVERSE);
        lShooter.setDirection(DcMotor.Direction.FORWARD);
        rShooter.setDirection(DcMotor.Direction.REVERSE);

        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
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
        telemetry.addData("Path completion", follower.completion());
        telemetry.addData("Distance remaining", follower.remainingDistance());
        telemetry.update();
    }

    @Override
    public void stop() {
        Scheduler.reset();
    }
}