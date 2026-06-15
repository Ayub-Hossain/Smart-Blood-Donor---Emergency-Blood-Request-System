package ui;

import java.awt.*;

/**
 * UIConstants – Centralized design system for the application.
 *
 * All colours, fonts, spacing values, and animation parameters
 * are defined here so that every panel uses a consistent,
 * professional dark-red blood-themed palette.
 *
 * Enhanced with:
 *   • Chart colour palette
 *   • Animation timing constants
 *   • Gradient helper methods
 */
public final class UIConstants {

    // ---------------------------------------------------------------
    //  Colour Palette  (dark, professional, blood-red accent)
    // ---------------------------------------------------------------

    /** Deep near-black background for the main frame and sidebars. */
    public static final Color BG_DARK       = new Color(18, 18, 24);

    /** Slightly lighter surface colour for cards and panels. */
    public static final Color BG_SURFACE    = new Color(28, 28, 38);

    /** Elevated card / input background. */
    public static final Color BG_CARD       = new Color(38, 38, 52);

    /** Primary accent – deep crimson red. */
    public static final Color ACCENT_RED    = new Color(192, 38, 55);

    /** Brighter hover state of the accent. */
    public static final Color ACCENT_HOVER  = new Color(220, 50, 70);

    /** Muted dark-red for secondary elements. */
    public static final Color ACCENT_DARK   = new Color(140, 25, 40);

    /** Sidebar selected highlight. */
    public static final Color SIDEBAR_ACTIVE = new Color(192, 38, 55, 60);

    /** Primary text on dark backgrounds. */
    public static final Color TEXT_PRIMARY   = new Color(240, 240, 245);

    /** Secondary / muted text. */
    public static final Color TEXT_SECONDARY = new Color(160, 160, 175);

    /** Placeholder / disabled text. */
    public static final Color TEXT_MUTED     = new Color(100, 100, 115);

    /** Success green for "Fulfilled" status. */
    public static final Color SUCCESS        = new Color(39, 174, 96);

    /** Warning amber for "Pending" status. */
    public static final Color WARNING        = new Color(230, 160, 30);

    /** Danger for "Critical" urgency. */
    public static final Color DANGER         = new Color(231, 76, 60);

    /** Info blue for informational tags. */
    public static final Color INFO           = new Color(52, 152, 219);

    /** Border / divider colour. */
    public static final Color BORDER         = new Color(55, 55, 70);

    /** Input field background. */
    public static final Color INPUT_BG       = new Color(45, 45, 60);

    /** Input field text. */
    public static final Color INPUT_FG       = new Color(235, 235, 240);

    // ---------------------------------------------------------------
    //  Chart Colour Palette  (8 distinct colours for blood groups)
    // ---------------------------------------------------------------

    public static final Color[] CHART_COLORS = {
        new Color(231, 76, 60),    // A+  – red
        new Color(192, 57, 43),    // A-  – dark red
        new Color(52, 152, 219),   // B+  – blue
        new Color(41, 128, 185),   // B-  – dark blue
        new Color(155, 89, 182),   // AB+ – purple
        new Color(142, 68, 173),   // AB- – dark purple
        new Color(39, 174, 96),    // O+  – green
        new Color(22, 160, 133),   // O-  – teal
    };

    /** Notification badge colour. */
    public static final Color BADGE_RED = new Color(220, 50, 50);

    // ---------------------------------------------------------------
    //  Fonts
    // ---------------------------------------------------------------

    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  24);
    public static final Font FONT_HEADING  = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_SUBHEAD  = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON   = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_INPUT    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TABLE    = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_TABLE_H  = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_BRAND    = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FONT_STAT     = new Font("Segoe UI", Font.BOLD,  36);
    public static final Font FONT_CHART    = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font FONT_BADGE    = new Font("Segoe UI", Font.BOLD,  10);

    // ---------------------------------------------------------------
    //  Sizing
    // ---------------------------------------------------------------

    public static final int SIDEBAR_WIDTH  = 220;
    public static final int ROW_HEIGHT     = 36;
    public static final int CORNER_RADIUS  = 10;
    public static final int GAP            = 12;
    public static final int GAP_LG         = 20;

    // ---------------------------------------------------------------
    //  Animation
    // ---------------------------------------------------------------

    /** Milliseconds per frame for counter animations. */
    public static final int ANIM_FRAME_MS  = 16;    // ~60 fps

    /** Duration of count-up animation in milliseconds. */
    public static final int ANIM_DURATION  = 800;

    // ---------------------------------------------------------------
    //  Helper Methods
    // ---------------------------------------------------------------

    /**
     * Creates a vertical linear gradient paint between two colours.
     *
     * @param top     colour at the top
     * @param bottom  colour at the bottom
     * @param height  height of the gradient area
     * @return        a GradientPaint suitable for Graphics2D.setPaint()
     */
    public static GradientPaint verticalGradient(Color top, Color bottom, int height) {
        return new GradientPaint(0, 0, top, 0, height, bottom);
    }

    /**
     * Returns a semi-transparent version of the given colour.
     *
     * @param c      the base colour
     * @param alpha  0–255 transparency
     * @return       new colour with the specified alpha
     */
    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    // ---------------------------------------------------------------
    //  Private constructor – utility class, no instantiation
    // ---------------------------------------------------------------
    private UIConstants() {}
}
