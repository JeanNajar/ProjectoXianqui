package xingqiuprojectoprogra;

import java.awt.Color;

public enum BoardColors {

    WOOD_LT (0xE8C888),
    WOOD_DK (0xC4924A),
    LINE     (0x7B5320),
    RIVER1   (0x4A7FA5),
    RIVER2   (0x2D6A8E),
    RED_F    (0xC0392B),
    RED_B    (0x7B241C),
    BLK_F    (0x1A1A2E),
    BLK_B    (0x000000),
    SELECT   (0xF1C40F),
    CAPTURE  (0xE74C3C),
    KING     (0x8E44AD),
    CHECK    (0xFF4500),

    SEL_FILL    (255, 215,   0, 160),
    SEL_RING    (255, 215,   0, 230),
    CAP_FILL    (220,  30,  30, 190),
    CAP_BORDER  (255,  30,  30, 255),
    CAP_INNER   (255, 140, 120, 210),
    KING_FILL   (200, 130, 255, 170),
    KING_BORDER (220, 160, 255, 255);

    
    public final Color color;

    
    BoardColors(int rgb) {
        this.color = new Color(rgb);
    }

    
    BoardColors(int r, int g, int b, int a) {
        this.color = new Color(r, g, b, a);
    }

    
    public Color get() { return color; }
}