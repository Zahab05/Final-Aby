package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.network.NetworkManager;
import com.finalaby.client.network.SessionManager;

public class LoginState extends State {
    private BitmapFont titleFont;
    private BitmapFont font;
    private BitmapFont smallFont;
    private ShapeRenderer shapeRenderer;

    private int currentSelection = 0;
    private String[] options = {"Login", "Register", "Quit"};

    private String inputUsername = "";
    private String inputPassword = "";
    private String statusMessage = "";
    private Color statusColor = Color.WHITE;
    private boolean waitingForResponse = false;

    // 0 = Menu selection, 1 = Typing Username, 2 = Typing Password
    private int inputMode = 0;
    private boolean isRegisterMode = false;
    private float stateTime = 0;

    public LoginState(GameStateManager gsm) {
        super(gsm);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(3f);
        titleFont.setColor(Color.valueOf("FF6B35")); // Orange

        font = new BitmapFont();
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);

        smallFont = new BitmapFont();
        smallFont.getData().setScale(1.1f);
        smallFont.setColor(Color.LIGHT_GRAY);

        shapeRenderer = new ShapeRenderer();

        // Gunakan in-game input processor untuk menggantikan native pop-up dialog
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (waitingForResponse) return true;

                if (inputMode == 0) {
                    if (keycode == Input.Keys.UP || keycode == Input.Keys.W) {
                        currentSelection = (currentSelection - 1 + options.length) % options.length;
                    } else if (keycode == Input.Keys.DOWN || keycode == Input.Keys.S) {
                        currentSelection = (currentSelection + 1) % options.length;
                    } else if (keycode == Input.Keys.ENTER) {
                        if (currentSelection == 0) { // Login
                            isRegisterMode = false;
                            inputMode = 1;
                            inputUsername = ""; inputPassword = "";
                            statusMessage = "Ketik Username, lalu tekan ENTER";
                            statusColor = Color.YELLOW;
                        } else if (currentSelection == 1) { // Register
                            isRegisterMode = true;
                            inputMode = 1;
                            inputUsername = ""; inputPassword = "";
                            statusMessage = "Ketik Username, lalu tekan ENTER";
                            statusColor = Color.YELLOW;
                        } else if (currentSelection == 2) {
                            Gdx.app.exit();
                        }
                    }
                } else {
                    if (keycode == Input.Keys.ESCAPE) {
                        inputMode = 0; // Cancel
                        statusMessage = "Input dibatalkan.";
                        statusColor = Color.YELLOW;
                    } else if (keycode == Input.Keys.ENTER) {
                        if (inputMode == 1) {
                            if (!inputUsername.isEmpty()) {
                                inputMode = 2;
                                statusMessage = "Ketik Password, lalu tekan ENTER";
                                statusColor = Color.YELLOW;
                            }
                        } else if (inputMode == 2) {
                            if (!inputPassword.isEmpty()) {
                                inputMode = 0;
                                if (isRegisterMode) doRegister(); else doLogin();
                            }
                        }
                    } else if (keycode == Input.Keys.BACKSPACE) {
                        if (inputMode == 1 && inputUsername.length() > 0) {
                            inputUsername = inputUsername.substring(0, inputUsername.length() - 1);
                        } else if (inputMode == 2 && inputPassword.length() > 0) {
                            inputPassword = inputPassword.substring(0, inputPassword.length() - 1);
                        }
                    }
                }
                return true;
            }

            @Override
            public boolean keyTyped(char character) {
                if (waitingForResponse) return true;
                // Backspace and Enter are handled in keyDown
                if (character == '\b' || character == '\r' || character == '\n') return true;
                
                // Allow standard characters
                if (character >= 32 && character <= 126) {
                    if (inputMode == 1 && inputUsername.length() < 20) {
                        inputUsername += character;
                    } else if (inputMode == 2 && inputPassword.length() < 20) {
                        inputPassword += character;
                    }
                }
                return true;
            }
        });
    }

    @Override
    public void handleInput() {
        // Input logic is now inside the InputProcessor defined in the constructor
    }

    private void doLogin() {
        waitingForResponse = true;
        statusMessage = "Logging in...";
        statusColor = Color.CYAN;

        NetworkManager.login(inputUsername, inputPassword, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.postRunnable(() -> {
                    waitingForResponse = false;
                    SessionManager.startSession(inputUsername);
                    gsm.set(new MenuState(gsm));
                });
            }
            @Override
            public void onFailure(String error) {
                Gdx.app.postRunnable(() -> {
                    waitingForResponse = false;
                    statusMessage = "Login gagal: " + error;
                    statusColor = Color.RED;
                });
            }
        });
    }

    private void doRegister() {
        waitingForResponse = true;
        statusMessage = "Registering...";
        statusColor = Color.CYAN;

        NetworkManager.register(inputUsername, inputPassword, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.postRunnable(() -> {
                    waitingForResponse = false;
                    statusMessage = "Registrasi berhasil! Silakan Login.";
                    statusColor = Color.GREEN;
                });
            }
            @Override
            public void onFailure(String error) {
                Gdx.app.postRunnable(() -> {
                    waitingForResponse = false;
                    statusMessage = "Registrasi gagal: " + error;
                    statusColor = Color.RED;
                });
            }
        });
    }

    @Override
    public void update(float dt) {
        stateTime += dt;
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0.12f, 0.06f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Draw decorative background panel
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.18f, 0.1f, 0.16f, 0.8f);
        shapeRenderer.rect(100, 80, 600, 480);
        // Accent line
        shapeRenderer.setColor(1f, 0.42f, 0.21f, 1f); // Orange accent
        shapeRenderer.rect(100, 555, 600, 4);
        shapeRenderer.rect(100, 80, 600, 3);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        sb.begin();

        // Title
        titleFont.draw(sb, "FINAL ABY", 230, 530);

        // Subtitle
        smallFont.setColor(Color.LIGHT_GRAY);
        smallFont.draw(sb, "Selamat Datang, Mahasiswa!", 260, 440);

        // Blinking cursor
        boolean blink = (int)(stateTime * 2) % 2 == 0;

        // Username display
        smallFont.setColor(inputMode == 1 ? Color.WHITE : Color.GRAY);
        String userDisp = "User: " + (inputUsername.isEmpty() && inputMode != 1 ? "[belum diisi]" : inputUsername);
        if (inputMode == 1 && blink) userDisp += "|";
        smallFont.draw(sb, userDisp, 200, 390);

        // Password display
        smallFont.setColor(inputMode == 2 ? Color.WHITE : Color.GRAY);
        String passMask = inputPassword.replaceAll(".", "*");
        String passDisp = "Pass: " + (inputPassword.isEmpty() && inputMode != 2 ? "[belum diisi]" : passMask);
        if (inputMode == 2 && blink) passDisp += "|";
        smallFont.draw(sb, passDisp, 200, 360);

        // Options
        for (int i = 0; i < options.length; i++) {
            if (i == currentSelection && inputMode == 0) {
                font.setColor(Color.valueOf("FF6B35")); // Orange
                font.draw(sb, ">> " + options[i] + " <<", 300, 300 - i * 50);
            } else {
                font.setColor(Color.LIGHT_GRAY);
                font.draw(sb, "   " + options[i], 300, 300 - i * 50);
            }
        }

        // Status message
        if (!statusMessage.isEmpty()) {
            smallFont.setColor(statusColor);
            smallFont.draw(sb, statusMessage, 180, 120);
        }

        // Tips
        smallFont.setColor(Color.DARK_GRAY);
        if (inputMode == 0) {
            smallFont.draw(sb, "W/S: Navigasi  |  ENTER: Pilih", 240, 100);
        } else {
            smallFont.draw(sb, "Ketik langsung...  |  ENTER: Lanjut  |  ESC: Batal", 200, 100);
        }

        sb.end();
    }

    @Override
    public void dispose() {
        Gdx.input.setInputProcessor(null); // Clear processor!
        titleFont.dispose();
        font.dispose();
        smallFont.dispose();
        shapeRenderer.dispose();
    }
}
