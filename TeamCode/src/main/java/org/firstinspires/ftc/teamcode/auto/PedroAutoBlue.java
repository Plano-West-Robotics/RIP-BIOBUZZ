package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.OpModeStorage;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Autonomous(name = "PedroAutoBlue", group = "Auto")
public class PedroAutoBlue extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(85.5, 133.5, 270);
    private final Pose path1 = poseFactory.of(133.5369, 134.3221, 0);
    private final Pose penStrokeStart = poseFactory.of(133.5369, 134.3221, 0);
    private final Pose penStroke = poseFactory.of(83.5946, 6.2697, 90);
    private final Pose penStrokeThrough1 = poseFactory.of(127.8485, 116.3, 180);
    private final Pose penStrokeThrough2 = poseFactory.of(126.2654, 100.098, 180);
    private final Pose penStrokeThrough3 = poseFactory.of(121.1996, 83.6191, 180);
    private final Pose penStrokeThrough4 = poseFactory.of(112.5907, 67.7617, 180);
    private final Pose penStrokeThrough5 = poseFactory.of(104.5999, 51.8088, 180);
    private final Pose penStrokeThrough6 = poseFactory.of(97.5952, 35.1093, 180);
    private final Pose penStrokeThrough7 = poseFactory.of(88.32, 19.8544, 180);
    private final Pose point3Start = poseFactory.of(83.5946, 6.2697, 90);
    private final Pose point3 = poseFactory.of(133.886, 24.8562, 180);

    private static final boolean RED_ALLIANCE = false;
    private static final double INTAKE_POWER = 1.0;

    private Shooter shooter;
    private Intake intake;


    public Command autoRoutine() {
        return sequential(
                shooter.shoot(),
                setIntakePower(INTAKE_POWER),
                follow(follower, path1()),
                follow(follower, penStroke()),
                setIntakePower(0),
                shooter.shoot(),
                follow(follower, path3()),
                stopMechanisms()
        );
    }

    @Override
    public void runOpMode() {
        OpModeStorage.autonomousEndPose = null;
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        if (follower == null) {
            throw new IllegalStateException("Pedro follower is not configured in Constants.create().");
        }
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, intake);
        follower.setPose(start);
        follower.update();

        waitForStart();
        if (!opModeIsActive()) {
            return;
        }
        try {
            schedule(autoRoutine());
            while (opModeIsActive()) {
                follower.update();
                Scheduler.execute();
            }
        } finally {
            OpModeStorage.isRed = RED_ALLIANCE;
            OpModeStorage.autonomousEndPose = follower.pose();
            follower.stop();
            shooter.stop();
            intake.stop();
        }
    }

    private Command setIntakePower(double power) {
        return instant(() -> intake.setPower(power));
    }

    private Command stopMechanisms() {
        return instant(() -> {
            shooter.stop();
            intake.stop();
        });
    }

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path penStroke() {
        return Paths.through(penStrokeStart, penStrokeThrough1, penStrokeThrough2,
                penStrokeThrough3, penStrokeThrough4, penStrokeThrough5,
                penStrokeThrough6, penStrokeThrough7, penStroke)
                .linear(penStrokeStart, penStroke);
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

}
