package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

/**
 * It is a bench test that prints what the Limelight sees for each AprilTag,
 * so you can measure the axis directions.
 * It doesn't build a robot because it only needs the camera, not the drive or the shooter.
 */
@TeleOp(name = "Limelight Cluster Probe")
public class LimelightClusterProbe extends LinearOpMode
{
    @Override
    public void runOpMode()
    {
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.start();
        limelight.pipelineSwitch(0);

        waitForStart();
        while (opModeIsActive())
        {
            LLResult result = limelight.getLatestResult();
            if (result == null || !result.isValid() || result.getFiducialResults().isEmpty())
            {
                telemetry.addLine("no target");
            }
            else
            {
                for (LLResultTypes.FiducialResult tag : result.getFiducialResults())
                {
                    Pose3D pose = tag.getTargetPoseCameraSpace();
                    telemetry.addData("ID", tag.getFiducialId());
                    telemetry.addData("  tx (deg)", tag.getTargetXDegrees());
                    telemetry.addData("  x (m)", pose.getPosition().x);
                    telemetry.addData("  y (m)", pose.getPosition().y);
                    telemetry.addData("  z (m)", pose.getPosition().z);
                    telemetry.addData("  yaw (deg)", pose.getOrientation().getYaw(AngleUnit.DEGREES));
                }
            }
            telemetry.update();
        }
        limelight.stop();
    }
}
