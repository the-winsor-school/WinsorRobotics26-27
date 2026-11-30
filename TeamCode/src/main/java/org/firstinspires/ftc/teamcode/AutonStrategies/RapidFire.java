package org.firstinspires.ftc.teamcode.AutonStrategies;

import org.firstinspires.ftc.teamcode.RobotModel.Mechs.Assemblies.MechAssembly;
import org.firstinspires.ftc.teamcode.RobotModel.Mechs.Components.DoubleShooter;
import org.firstinspires.ftc.teamcode.RobotModel.Mechs.Components.PusherServo;

import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.Set;


/**
 * State machine that fires a fixed number of balls by sequencing the shooter,
 * ball pusher, and retract states. Previously accepted a raw {@code Telemetry}
 * argument and called {@code telemetry.update()} mid-state, which produced
 * flickering on the driver station and could flush incomplete data (Susan Zuo —
 * Bug #2: "mid-cycle {@code telemetry.update()} in state machines"). All
 * reporting now goes through {@code mechAssembly.reportStatus/reportData} so the
 * single-flush rule in {@code Robot.updateTelemetry()} is respected.
 * The steps are built with SequenceBuilder in reset().
 */
public class RapidFire<P> extends StateMachine
        implements MechAssembly.IMacroAssemblyStrategy<P>
{
    private final MechAssembly.AutonomousMechBehaviors reporter;
    private final DoubleShooter.AutonomousShooterBehavior flywheel;
    private final PusherServo.AutonomousBallPusherBehaviors pusher;
    private final double flywheelPower;
    private final int shotsPerRun;
    private final Set<P> claimedParts;

    /**
     * @param ma         the live autonomous behavior object — not constructed here,
     *                   so no raw {@code Telemetry} reference is needed (Susan Zuo
     *                   — Bug #6: "autonomous strategies held raw telemetry
     *                   references, bypassing the object model").
     * @param ballCount  initial number of balls to fire
     */
    public RapidFire(MechAssembly.AutonomousMechBehaviors reporter,
                    DoubleShooter.AutonomousShooterBehavior flywheel,
                    PusherServo.AutonomousBallPusherBehaviors pusher,
                    Set<P> claimedParts,
                    double flywheelPower,
                    int ballCount)
    {
        this.reporter = reporter;
        this.flywheel = flywheel;
        this.pusher = pusher;
        this.claimedParts = claimedParts;
        this.flywheelPower = flywheelPower;
        shotsPerRun = ballCount;
    }

    @Override
    public Set<P> claims()
    {
        return claimedParts;
    }

    @Override
    public void start()
    {
        reset(shotsPerRun);
    }

    @Override
    public void update(Gamepad gamepad)
    {
        updateState();
    }

    @Override
    public void cancel()
    {
        abort();
        flywheel.StopShoot();
        pusher.retractPusher();
    }

    public void reset(int ballCount)
    {
        SequenceBuilder seq = new SequenceBuilder(this)
                .doAndWait(() -> {
                    reporter.reportStatus("startShooter");
                    flywheel.setPower(flywheelPower);
                }, 2200);

        for (int i = 0; i < ballCount; i++)
        {
            seq.doAndWait(() -> {
                reporter.reportStatus("fire");
                pusher.pushBalls();
            }, 1000)
               .doAndWait(() -> {
                reporter.reportStatus("retract");
                pusher.retractPusher();
            }, 1000);
        }

        seq.doAndWait(() -> {
            reporter.reportStatus("stopShooter");
            flywheel.StopShoot();
        }, 0);

        currentState = seq.build();
    }

    @Override
    public String name()
    {
        return "RapidFire";
    }
}
