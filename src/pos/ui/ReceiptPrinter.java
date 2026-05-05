package pos.ui;
import pos.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;

public class ReceiptPrinter implements Printable {
    private DefaultTableModel cartModel;
    private String total;
    private User cashier;

    public ReceiptPrinter(DefaultTableModel cartModel, String total, User cashier) {
        this.cartModel = cartModel;
        this.total = total;
        this.cashier = cashier;
    }

    public void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        if (job.printDialog()) {
            try { job.print(); }
            catch (PrinterException e) { JOptionPane.showMessageDialog(null, "Print failed: " + e.getMessage()); }
        }
    }

    public int print(Graphics g, PageFormat pf, int page) {
        if (page > 0) return NO_SUCH_PAGE;
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(pf.getImageableX(), pf.getImageableY());
        int y = 20;
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.drawString("===== RECEIPT =====", 10, y); y += 20;
        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String line = cartModel.getValueAt(i, 0) + " x" +
                          cartModel.getValueAt(i, 1) + " = " +
                          cartModel.getValueAt(i, 3);
            g2.drawString(line, 10, y); y += 16;
        }
        g2.drawString("-------------------", 10, y); y += 16;
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2.drawString(total, 10, y); y += 20;
        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.drawString("Served by: " + cashier.getFullName(), 10, y);
        return PAGE_EXISTS;
    }
}