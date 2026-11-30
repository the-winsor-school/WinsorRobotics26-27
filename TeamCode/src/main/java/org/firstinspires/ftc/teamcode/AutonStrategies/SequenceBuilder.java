package org.firstinspires.ftc.teamcode.AutonStrategies;

import org.firstinspires.ftc.teamcode.Extensions.IState;

import java.util.ArrayList;
import java.util.List;

/**
 * This is a macro as a list of timed steps, top to bottom.
 * build() chains the steps using the machine's own doAndWait() method.
 * This is a convenience class for building sequences of timed steps.
 */
public class SequenceBuilder
{
    private final StateMachine machine;
    private final List<Runnable> actions = new ArrayList<>();
    private final List<Integer> waits = new ArrayList<>();
    public SequenceBuilder(StateMachine machine)
    {
        this.machine = machine;
    }
    public SequenceBuilder doAndWait(Runnable action, int millis)
    {
        actions.add(action);
        waits.add(millis);
        return this;
    }
    public IState build()
    {
        IState next = null;
        //last step first: each step has to be given the step that comes after it.
        for (int i = actions.size() - 1; i >= 0; i--)
        {
            next = machine.doAndWait(actions.get(i), waits.get(i), next);
        }
        return next;
    }
}
