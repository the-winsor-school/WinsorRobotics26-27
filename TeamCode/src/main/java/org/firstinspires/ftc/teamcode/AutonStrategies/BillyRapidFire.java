package org.firstinspires.ftc.teamcode.AutonStrategies;


import org.firstinspires.ftc.teamcode.RobotModel.Mechs.Assemblies.BillyMA;
import org.firstinspires.ftc.teamcode.RobotModel.Mechs.Assemblies.MechAssembly;

import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.EnumSet;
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
public class BillyRapidFire extends StateMachine
        implements MechAssembly.IMacroAssemblyStrategy<BillyMA.Part>
{
    private final BillyMA.AutonomousBillyMA mechAssembly;
    private final int shotsPerRun;

    /**
     * @param ma         the live autonomous behavior object — not constructed here,
     *                   so no raw {@code Telemetry} reference is needed (Susan Zuo
     *                   — Bug #6: "autonomous strategies held raw telemetry
     *                   references, bypassing the object model").
     * @param ballCount  initial number of balls to fire
     */
    public BillyRapidFire(BillyMA.AutonomousBillyMA ma, int ballCount)
    {
        mechAssembly = ma;
        shotsPerRun = ballCount;
    }

    @Override
    public Set<BillyMA.Part> claims()
    {
        return EnumSet.of(BillyMA.Part.PUSHER, BillyMA.Part.FLYWHEEL);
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
        mechAssembly.autonFlywheel.StopShoot();
        mechAssembly.autonBallPusher.retractPusher();
    }

    public void reset(int ballCount)
    {
        SequenceBuilder seq = new SequenceBuilder(this)
                .doAndWait(() -> {
                    mechAssembly.reportStatus("startShooter");
                    mechAssembly.autonFlywheel.setPower(0.6);
                }, 2200);

        for (int i = 0; i < ballCount; i++)
        {
            seq.doAndWait(() -> {
                mechAssembly.reportStatus("fire");
                mechAssembly.autonBallPusher.pushBalls();
            }, 1000)
               .doAndWait(() -> {
                mechAssembly.reportStatus("retract");
                mechAssembly.autonBallPusher.retractPusher();
            }, 1000);
        }

        seq.doAndWait(() -> {
            mechAssembly.reportStatus("stopShooter");
            mechAssembly.autonFlywheel.StopShoot();
        }, 0);

        currentState = seq.build();
    }

    @Override
    public String name()
    {
        return "BillyRapidFire";
    }
}
