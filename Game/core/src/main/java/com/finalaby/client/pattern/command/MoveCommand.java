package com.finalaby.client.pattern.command;

import com.finalaby.client.state.ExplorationState;

public class MoveCommand implements Command {
    private float dx;
    private float dy;

    public MoveCommand(float dx, float dy) {
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute(ExplorationState state, float delta) {
        state.movePlayer(dx, dy, delta);
    }
}
