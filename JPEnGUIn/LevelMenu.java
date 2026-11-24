import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Shows a window listing every .pingu level found next to the game
 * (in the current folder, plus a "levels" subfolder if one exists),
 * and returns the one the player picks.
 */
public class LevelMenu
{
    private static final Color BACKGROUND = Color.BLACK;
    private static final Color TEXT = Color.WHITE;

    // One row in the list: the file's path, and the name shown to the player
    private static class Entry
    {
        final String path;
        final String label;

        Entry(String path, String label)
        {
            this.path = path;
            this.label = label;
        }

        // JList displays whatever toString() returns
        @Override
        public String toString()
        {
            return label;
        }
    }


    /**
     * Blocks until the player chooses a level or closes the window.
     *
     * @return the chosen level's file path, or null if they closed the
     *         menu (or no levels were found)
     */
    public static String choose()
    {
        List<Entry> entries = findLevels();

        if (entries.isEmpty())
        {
            JOptionPane.showMessageDialog(
                null,
                "No .pingu level files were found in:\n"
                    + new File(".").getAbsoluteFile().getParent(),
                "JPEnGUIn",
                JOptionPane.WARNING_MESSAGE
            );

            return null;
        }


        // Written to by the double-click / Enter handlers below
        final String[] chosen = { null };

        JDialog dialog =
            new JDialog((Frame) null, "JPEnGUIn - Choose a level", true);

        dialog.getContentPane().setBackground(BACKGROUND);


        // -------------------------
        // Level list (white on black, selection inverted)
        // -------------------------

        JList<Entry> list =
            new JList<>(entries.toArray(new Entry[0]));

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectedIndex(0);
        list.setFont(list.getFont().deriveFont(18f));
        list.setBackground(BACKGROUND);
        list.setForeground(TEXT);
        list.setSelectionBackground(TEXT);
        list.setSelectionForeground(BACKGROUND);

        Runnable accept = () ->
        {
            Entry selected = list.getSelectedValue();

            if (selected == null)
                return;

            chosen[0] = selected.path;
            dialog.dispose();
        };

        // Double-click a level to play it
        list.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                    accept.run();
            }
        });

        // Pressing Enter plays the selected level
        list.getInputMap(JComponent.WHEN_FOCUSED)
            .put(KeyStroke.getKeyStroke("ENTER"), "play");

        list.getActionMap().put("play", new AbstractAction()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                accept.run();
            }
        });


        // -------------------------
        // Title and hint
        // -------------------------

        JLabel title = new JLabel("Choose a level");
        title.setFont(title.getFont().deriveFont(20f));
        title.setForeground(TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 14));

        JLabel hint = new JLabel("Double-click a level, or select it and press Enter");
        hint.setFont(hint.getFont().deriveFont(12f));
        hint.setForeground(TEXT);
        hint.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));


        // -------------------------
        // Scroll area
        // -------------------------

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.setBackground(BACKGROUND);


        dialog.add(title, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(hint, BorderLayout.SOUTH);

        dialog.setSize(420, 400);
        dialog.setLocationRelativeTo(null);

        // Modal: this call doesn't return until the dialog closes
        dialog.setVisible(true);

        return chosen[0];
    }


    // =========================================================
    // FINDING LEVEL FILES
    // =========================================================

    private static List<Entry> findLevels()
    {
        List<Entry> entries = new ArrayList<>();

        for (String folder : new String[] { ".", "levels" })
        {
            File[] files = new File(folder).listFiles(
                (dir, name) -> name.toLowerCase().endsWith(".pingu")
            );

            // null means the folder doesn't exist
            if (files == null)
                continue;

            Arrays.sort(files, Comparator.comparing(File::getName));

            for (File file : files)
            {
                String label = LevelInterpreter.readName(file.getPath());

                // No usable "name" in the file: fall back to the filename
                if (label == null)
                {
                    label = file.getName().substring(
                        0,
                        file.getName().length() - ".pingu".length()
                    );
                }

                entries.add(new Entry(file.getPath(), label));
            }
        }

        return entries;
    }
}