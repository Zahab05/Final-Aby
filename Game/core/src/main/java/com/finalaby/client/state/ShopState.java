package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.model.PlayerManager;

public class ShopState extends State {
    private BitmapFont titleFont;
    private BitmapFont font;
    private BitmapFont sectionFont;
    private ShapeRenderer shapeRenderer;
    private PlayerManager pm;

    private int shopId; // 0: Kantin Teknik, 1: ITC Depok
    private int selectedIndex = 0;
    private String feedbackMessage = "Tekan [ENTER] untuk membeli barang. [ESC/E] keluar.";

    // Catalog Kantin
    private String[] kantinItems = {"Kopi Kapal Api", "Mie Instan", "Obat Puyeng"};
    private String[] kantinLabels = {
        "Kopi Kapal Api (Rp10.000) - Pulihkan 20 Kafein", 
        "Mie Instan (Rp6.000) - Pulihkan 15 MH & 5 Kafein", 
        "Obat Puyeng (Rp15.000) - Pulihkan 30 Mental Health"
    };
    private int[] kantinPrices = {10000, 6000, 15000};

    // Catalog ITC Depok
    private String[] itcItems = {"Laptop Gaming ROG", "Jaket Himpunan", "Keyboard Mechanical", "Mouse Gaming RGB"};
    private String[] itcLabels = {
        "Laptop Gaming ROG (Rp25.000) - [Weapon] STR+10, INT+10", 
        "Jaket Himpunan (Rp15.000) - [Armor] STR+5", 
        "Keyboard Mechanical (Rp15.000) - [Accessory] LUK+5", 
        "Mouse Gaming RGB (Rp8.000) - [Accessory] AGI+3"
    };
    private int[] itcPrices = {25000, 15000, 15000, 8000};
    private int[] itcTypes = {1, 2, 3, 3}; // 1: Weapon, 2: Armor, 3: Accessory

    public ShopState(GameStateManager gsm, int shopId) {
        super(gsm);
        this.shopId = shopId;
        this.pm = PlayerManager.getInstance();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(1.7f);
        titleFont.setColor(Color.ORANGE);

        font = new BitmapFont();
        font.getData().setScale(1.1f);

        sectionFont = new BitmapFont();
        sectionFont.getData().setScale(1.3f);
        sectionFont.setColor(Color.GREEN);

        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void handleInput() {
        int catalogSize = (shopId == 0) ? kantinItems.length : itcItems.length;

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedIndex--;
            if (selectedIndex < 0) selectedIndex = catalogSize - 1;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedIndex++;
            if (selectedIndex >= catalogSize) selectedIndex = 0;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            gsm.pop();
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            buySelectedProduct();
        }
    }

    private void buySelectedProduct() {
        if (shopId == 0) {
            String itemName = kantinItems[selectedIndex];
            int price = kantinPrices[selectedIndex];

            if (pm.getUangJajan() >= price) {
                if (pm.buyItem(itemName, price)) {
                    feedbackMessage = "Sukses membeli " + itemName + "! Saldo berkurang Rp" + price + ".";
                } else {
                    feedbackMessage = "Gagal memproses pembelian item!";
                }
            } else {
                feedbackMessage = "Uang jajan Anda kurang untuk membeli " + itemName + "!";
            }
        } else {
            String itemName = itcItems[selectedIndex];
            int price = itcPrices[selectedIndex];
            int type = itcTypes[selectedIndex];

            if (pm.getUangJajan() >= price) {
                boolean success = false;
                if (type == 1) {
                    success = pm.buyWeapon(itemName, price);
                    if (success) pm.equipWeapon(itemName);
                } else if (type == 2) {
                    success = pm.buyArmor(itemName, price);
                    if (success) pm.equipArmor(itemName);
                } else if (type == 3) {
                    success = pm.buyAccessory(itemName, price);
                    if (success) pm.equipAccessory(itemName);
                }
                
                if (success) {
                    feedbackMessage = "Sukses membeli " + itemName + "! Otomatis terpasang.";
                } else {
                    feedbackMessage = "Gagal memproses pembelian perlengkapan!";
                }
            } else {
                feedbackMessage = "Uang jajan kurang untuk menebus barang ini!";
            }
        }
    }

    @Override
    public void update(float dt) {
        // Paused context, no physics update
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Glassmorphic main panel background (deep dark gray/orange border)
        shapeRenderer.setColor(0.08f, 0.05f, 0.05f, 0.92f); // Deep cozy shop tint
        shapeRenderer.rect(80, 60, 640, 480);

        // Header border box
        shapeRenderer.setColor(0.18f, 0.1f, 0.08f, 0.6f);
        shapeRenderer.rect(100, 450, 600, 60);

        // Highlight catalog row
        shapeRenderer.setColor(0.15f, 0.12f, 0.08f, 0.5f);
        shapeRenderer.rect(100, 140, 600, 240);

        // Selected option highlight box
        shapeRenderer.setColor(0.4f, 0.2f, 0.08f, 0.7f);
        shapeRenderer.rect(100, 310 - (selectedIndex * 70), 600, 50);

        // Footer feedback panel
        shapeRenderer.setColor(0.12f, 0.08f, 0.08f, 0.7f);
        shapeRenderer.rect(100, 80, 600, 45);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        sb.begin();

        // Header Text
        if (shopId == 0) {
            titleFont.setColor(Color.ORANGE);
            titleFont.draw(sb, "WARUNG MAKAN KANTIN TEKNIK - IBU KANTIN", 120, 485);
        } else {
            titleFont.setColor(Color.CYAN);
            titleFont.draw(sb, "ITC DEPOK PUSAT ELEKTRONIK - ABANG KOMPUTER", 120, 485);
        }

        // Subheader - Player's Cash
        sectionFont.draw(sb, "Saldo Uang Jajan Anda: Rp" + pm.getUangJajan(), 110, 420);

        // Render Catalog List
        String[] labels = (shopId == 0) ? kantinLabels : itcLabels;
        int rowY = 345;
        for (int i = 0; i < labels.length; i++) {
            if (i == selectedIndex) {
                font.setColor(Color.YELLOW);
                font.draw(sb, ">> " + labels[i], 115, rowY);
            } else {
                font.setColor(Color.WHITE);
                font.draw(sb, "   " + labels[i], 115, rowY);
            }
            rowY -= 70;
        }

        // Footer Notice
        font.setColor(Color.LIGHT_GRAY);
        font.draw(sb, feedbackMessage, 120, 108);

        sb.end();
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        font.dispose();
        sectionFont.dispose();
        shapeRenderer.dispose();
    }
}
