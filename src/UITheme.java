import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class UITheme {

    // =====================================================
    // PROFESSIONAL HOSPITAL NAVY THEME
    // =====================================================

    public static final Color PRIMARY =
            new Color(20, 55, 90);

    public static final Color PRIMARY_DARK =
            new Color(15, 42, 68);

    public static final Color PRIMARY_LIGHT =
            new Color(35, 75, 115);

    public static final Color BACKGROUND =
            new Color(245, 247, 250);

    public static final Color SURFACE =
            Color.WHITE;

    public static final Color TEXT =
            new Color(35, 45, 55);

    public static final Color TEXT_SECONDARY =
            new Color(100, 115, 130);

    public static final Color BORDER =
            new Color(215, 222, 230);

    public static final Color DISABLED =
            new Color(190, 198, 205);


    // =====================================================
    // FONT
    // =====================================================

    public static final Font TITLE_FONT =
            new Font("Segoe UI", Font.BOLD, 22);

    public static final Font SUBTITLE_FONT =
            new Font("Segoe UI", Font.BOLD, 14);

    public static final Font LABEL_FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    public static final Font NORMAL_FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    public static final Font BUTTON_FONT =
            new Font("Segoe UI", Font.BOLD, 13);


    // =====================================================
    // APPLY GLOBAL SWING THEME
    // =====================================================

    public static void install() {

        UIManager.put(
                "Panel.background",
                BACKGROUND
        );

        UIManager.put(
                "Label.foreground",
                TEXT
        );

        UIManager.put(
                "Label.font",
                NORMAL_FONT
        );

        UIManager.put(
                "Button.font",
                BUTTON_FONT
        );

        UIManager.put(
                "Button.foreground",
                Color.WHITE
        );

        UIManager.put(
                "Button.background",
                PRIMARY
        );

        UIManager.put(
                "Button.focus",
                PRIMARY_LIGHT
        );

        UIManager.put(
                "TextField.font",
                NORMAL_FONT
        );

        UIManager.put(
                "TextField.background",
                Color.WHITE
        );

        UIManager.put(
                "TextField.foreground",
                TEXT
        );

        UIManager.put(
                "ComboBox.font",
                NORMAL_FONT
        );

        UIManager.put(
                "ComboBox.background",
                Color.WHITE
        );

        UIManager.put(
                "ComboBox.foreground",
                TEXT
        );

        UIManager.put(
                "Table.font",
                NORMAL_FONT
        );

        UIManager.put(
                "Table.foreground",
                TEXT
        );

        UIManager.put(
                "Table.background",
                Color.WHITE
        );

        UIManager.put(
                "Table.selectionBackground",
                PRIMARY_LIGHT
        );

        UIManager.put(
                "Table.selectionForeground",
                Color.WHITE
        );

        UIManager.put(
                "TableHeader.font",
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13
                )
        );

        UIManager.put(
                "TableHeader.background",
                PRIMARY
        );

        UIManager.put(
                "TableHeader.foreground",
                Color.WHITE
        );
    }


    // =====================================================
    // STANDARD BUTTON
    // =====================================================

    public static JButton button(String text) {

        JButton button = new JButton(text);

        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setBorder(
                new EmptyBorder(
                        10,
                        22,
                        10,
                        22
                )
        );

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        return button;
    }


    // =====================================================
    // STANDARD TEXT FIELD
    // =====================================================

    public static void styleTextField(
            JTextField field) {

        field.setFont(NORMAL_FONT);
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER
                        ),
                        BorderFactory.createEmptyBorder(
                                6,
                                8,
                                6,
                                8
                        )
                )
        );
    }


    // =====================================================
    // STANDARD COMBO BOX
    // =====================================================

    public static void styleComboBox(
            JComboBox<?> box) {

        box.setFont(NORMAL_FONT);
        box.setForeground(TEXT);
        box.setBackground(Color.WHITE);
    }


    // =====================================================
    // STANDARD TABLE
    // =====================================================

    public static void styleTable(
            JTable table) {

        table.setFont(NORMAL_FONT);
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);

        table.setRowHeight(30);

        table.setSelectionBackground(
                PRIMARY_LIGHT
        );

        table.setSelectionForeground(
                Color.WHITE
        );

        table.getTableHeader().setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13
                )
        );

        table.getTableHeader().setBackground(
                PRIMARY
        );

        table.getTableHeader().setForeground(
                Color.WHITE
        );

        table.getTableHeader().setPreferredSize(
                new Dimension(
                        table.getWidth(),
                        32
                )
        );
    }


    // =====================================================
    // STANDARD FORM PANEL
    // =====================================================

    public static JPanel createFormPanel(
            String title) {

        JPanel panel =
                new JPanel(
                        new GridBagLayout()
                );

        panel.setBackground(SURFACE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(

                        BorderFactory.createTitledBorder(
                                BorderFactory.createLineBorder(
                                        BORDER
                                ),
                                title,
                                TitledBorder.LEFT,
                                TitledBorder.TOP,
                                SUBTITLE_FONT,
                                PRIMARY
                        ),

                        BorderFactory.createEmptyBorder(
                                10,
                                10,
                                10,
                                10
                        )
                )
        );

        return panel;
    }
}