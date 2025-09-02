package pedroPathing.teleop;

import static java.lang.Math.tan;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Pose;
import com.pedropathing.pathgen.BezierCurve;
import com.pedropathing.pathgen.BezierLine;
import com.pedropathing.pathgen.Path;
import com.pedropathing.pathgen.PathChain;
import com.pedropathing.pathgen.Point;
import com.pedropathing.util.Constants;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import java.util.List;

import pedroPathing.constants.FConstants;
import pedroPathing.constants.LConstants;
public class teleop extends OpMode {
    private Follower follower;
    private DcMotor slideMotor;
    private DcMotor lfMotor = null;
    private DcMotor lrMotor = null;
    private DcMotor rfMotor = null;
    private DcMotor rrMotor = null;
    private Limelight3A limelight;
    private SamplePickupMacro pickupMacro;
    private SpecimenMacro specimenMacro;

    @Override
    public void init() {
        follower = new Follower(hardwareMap, FConstants.class, LConstants.class);

        slideMotor = hardwareMap.get(DcMotor.class, "Slide Motor");
        slideMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        slideMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();



        pickupMacro = new SamplePickupMacro(follower, slideMotor, limelight);
    }

    @Override
    public void loop() {
        if (pickupMacro.isRunning()) {
            pickupMacro.update();
        } else {

            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            double lf = drive + strafe + turn;
            double lr = drive - strafe + turn;
            double rf = drive - strafe - turn;
            double rr = drive + strafe - turn;

            double max = Math.max(Math.abs(lf), Math.max(Math.abs(lr), Math.max(Math.abs(rf), Math.abs(rr))));
            if (max > 1) {
                lf /= max;
                lr /= max;
                rf /= max;
                rr /= max;
            }

            lfMotor.setPower(lf);
            lrMotor.setPower(lr);
            rfMotor.setPower(rf);
            rrMotor.setPower(rr);
            follower.update();

            if (gamepad2.a) {
                pickupMacro.start();
            }
            if (gamepad2.b){
                specimenMacro.start();
            }
        }

        telemetry.addData("Pose", follower.getPose());
        telemetry.addData("Macro Running", pickupMacro.isRunning());
        telemetry.update();
    }
}