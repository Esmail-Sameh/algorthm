package com.university.registration.ui;

import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;

/** Modal dialog for the simplified catalog entry (paste text or load a CSV file). */
public final class CatalogImportDialog extends JDialog {

    private CatalogImportPanel.Result result;

    private CatalogImportDialog(Window owner) {
        super(owner, "Import catalog", Dialog.ModalityType.APPLICATION_MODAL);
        setContentPane(new CatalogImportPanel(r -> {
            result = r;
            dispose();
        }, this::dispose));
        pack();
        setLocationRelativeTo(owner);
    }

    /** @return the parsed catalog, or null if the user cancelled */
    public static CatalogImportPanel.Result show(Component parent) {
        CatalogImportDialog dialog = new CatalogImportDialog(SwingUtilities.getWindowAncestor(parent));
        dialog.setVisible(true);
        return dialog.result;
    }
}
