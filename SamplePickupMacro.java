package pedroPathing.teleop;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Pose;
import com.pedropathing.pathgen.BezierLine;
import com.pedropathing.pathgen.Path;
import com.pedropathing.pathgen.Point;

import java.util.List;

public class SamplePickupMacro {
    private final Follower follower;
    private final DcMotor slideMotor;
    private final Limelight3A limelight;

    private Path toSamplePath;
    private boolean running = false;
    private int step = 0;
    public static double SLIDE_POWER = 0.8;

    public SamplePickupMacro(Follower follower, DcMotor slideMotor, Limelight3A limelight) {
        this.follower = follower;
        this.slideMotor = slideMotor;
        this.limelight = limelight;
    }

    public void start() {
        running = true;
        step = 0;

        LLResult result = limelight.getLatestResult();
        List<LLResultTypes.ColorResult> samples = result.getColorResults();

        if (samples != null && !samples.isEmpty()) {
            LLResultTypes.ColorResult sample = samples.get(0);

            double offsetX = sample.getTargetXDegrees();
            double offsetY = sample.getTargetYDegrees();

            Pose currentPose = follower.getPose();

            Pose samplePose = new Pose(
                    currentPose.getX() + offsetX,
                    currentPose.getY() + offsetY,
                    currentPose.getHeading()
            );

            toSamplePath = new Path(new BezierLine(new Point(currentPose), new Point(samplePose)));
            toSamplePath.setLinearHeadingInterpolation(currentPose.getHeading(), samplePose.getHeading());
        } else {
            running = false;
        }
    }

    public void update() {
        if (!running) return;

        switch (step) {
            case 0:
                if (toSamplePath != null && !follower.isBusy()) {
                    follower.followPath(toSamplePath);
                    step++;
                }
                break;

            case 1:
                if (!follower.isBusy()) {
                    slideMotor.setTargetPosition(1000);
                    slideMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    slideMotor.setPower(SLIDE_POWER);
                    step++;
                }
                break;

            case 2:
                if (!slideMotor.isBusy()) {
                    step++;
                }
                break;

            case 3:
                running = false;
                break;
        }

        follower.update();
    }

    public boolean isRunning() {
        return running;
    }

    public void cancel() {
        running = false;
    }
}