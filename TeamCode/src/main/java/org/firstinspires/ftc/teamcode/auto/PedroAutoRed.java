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

@Autonomous(name = "PedroAutoRed", group = "Auto")
public class PedroAutoRed extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);
    private final Pose path1 = poseFactory.of(7.9631, 7.1779, 180);
    private final Pose penStrokeStart = poseFactory.of(7.9631, 7.1779, 180);
    private final Pose penStroke = poseFactory.of(57.9054, 135.2303, 270);
    private final Pose penStrokeThrough1 = poseFactory.of(13.6515, 25.2, 0);
    private final Pose penStrokeThrough2 = poseFactory.of(15.2346, 41.402, 0);
    private final Pose penStrokeThrough3 = poseFactory.of(20.3004, 57.8809, 0);
    private final Pose penStrokeThrough4 = poseFactory.of(28.9093, 73.7383, 0);
    private final Pose penStrokeThrough5 = poseFactory.of(36.9001, 89.6912, 0);
    private final Pose penStrokeThrough6 = poseFactory.of(43.9048, 106.3907, 0);
    private final Pose penStrokeThrough7 = poseFactory.of(53.18, 121.6456, 0);
    private final Pose point3Start = poseFactory.of(57.9054, 135.2303, 270);
    private final Pose point3 = poseFactory.of(7.614, 116.6438, 0);

    private static final boolean RED_ALLIANCE = true;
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
                follow(follower, path3()),
                shooter.shoot(),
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
