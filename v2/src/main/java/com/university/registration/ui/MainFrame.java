package com.university.registration.ui;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Application window. */
public final class MainFrame extends JFrame {

    public MainFrame() {
        super("Smart Course Registration & Credit Optimizer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new MainPanel());
        setSize(1200, 840);
        setMinimumSize(new Dimension(1040, 760));
        setLocationRelativeTo(null);
    }
}
