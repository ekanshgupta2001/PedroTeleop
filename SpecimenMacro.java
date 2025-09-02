package pedroPathing.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.pathgen.Path;
import com.pedropathing.localization.Pose;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;

public class SpecimenMacro {

    private Follower follower;
    private DcMotor slideMotor;
    private DcMotor armMotor;
    private CRServo intakeMotorL, intakeMotorR;
    private Limelight3A limelight;

    private int state = 0;
    private boolean running = false;

    private Path approachSample;
    private Path scoreSample;

    public SpecimenMacro(Follower follower, DcMotor slideMotor, DcMotor armMotor,
                         CRServo intakeMotorL, CRServo intakeMotorR,
                         Limelight3A limelight,
                         Path approachSample, Path scoreSample) {

        this.follower = follower;
        this.slideMotor = slideMotor;
        this.armMotor = armMotor;
        this.intakeMotorL = intakeMotorL;
        this.intakeMotorR = intakeMotorR;
        this.limelight = limelight;
        this.approachSample = approachSample;
        this.scoreSample = scoreSample;
    }

    public void start() {
        running = true;
        state = 0;
    }

    public boolean isRunning() {
        return running;
    }

    public void update() {
        if (!running) return;

        switch (state) {
            case 0:
                if (!follower.isBusy()) {
                    follower.followPath(approachSample);
                    state++;
                }
                break;

            case 1:
                slideMotor.setTargetPosition(600); // example
                slideMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                armMotor.setTargetPosition(800); // example
                armMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

                intakeMotorL.setPower(1.0);
                intakeMotorR.setPower(-1.0);

                state++;
                break;

            case 2:
                if (!follower.isBusy()) {
                    follower.followPath(scoreSample);
                    state++;
                }
                break;

            case 3:
                if (!follower.isBusy()) {
                    armMotor.setTargetPosition(1100);
                    armMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

                    intakeMotorL.setPower(-1.0);
                    intakeMotorR.setPower(1.0);

                    state++;
                }
                break;

            case 5:
                slideMotor.setTargetPosition(0);
                slideMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                armMotor.setTargetPosition(0);
                armMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

                intakeMotorL.setPower(0);
                intakeMotorR.setPower(0);

                running = false;
                break;
        }
    }
}