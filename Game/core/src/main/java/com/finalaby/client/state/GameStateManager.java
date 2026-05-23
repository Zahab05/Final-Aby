package com.finalaby.client.state;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.util.Stack;

public class GameStateManager {
    private Stack<State> states;

    public GameStateManager() {
        states = new Stack<>();
    }

    public void push(State state) {
        states.push(state);
    }

    public void pop() {
        if (!states.isEmpty()) {
            states.pop().dispose();
        }
    }

    public void set(State state) {
        pop();
        push(state);
    }

    public void update(float dt) {
        if (!states.isEmpty()) {
            states.peek().handleInput();
            states.peek().update(dt);
        }
    }

    public void render(SpriteBatch sb) {
        if (!states.isEmpty()) {
            State top = states.peek();
            // Overlay states: render the state beneath as background first
            if ((top instanceof PauseState
                    || top instanceof StatusState
                    || top instanceof ShopState
                    || top instanceof SaveLoadState)
                    && states.size() > 1) {
                states.get(states.size() - 2).render(sb);
            }
            top.render(sb);
        }
    }
}
