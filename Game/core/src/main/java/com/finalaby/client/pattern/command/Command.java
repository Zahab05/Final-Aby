package com.finalaby.client.pattern.command;

import com.finalaby.client.state.ExplorationState;

public interface Command {
    void execute(ExplorationState state, float delta);
}
