package sale;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import product.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterException;
import java.util.List;

public class Receipt {
    // Shows the receipt of the newest sale
    public static void showLast(java.awt.Component parent) {
        try {
            show(parent, new SaleService().getAll().size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Receipt error: " + ex.getMessage());
        }
    }

    // number = line number in sales.txt, starting from 1
    public static void show(java.awt.Component parent, int number) {
        try {
            BufferedImage image = draw(number);
            Object[] options = {"Print", "Close"};
            JScrollPane scroll = new JScrollPane(new JLabel(new ImageIcon(image)));
            scroll.setPreferredSize(new java.awt.Dimension(image.getWidth() + 30, 520));
            int choice = JOptionPane.showOptionDialog(parent, scroll, "INV-" + number,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, "Close");
            if (choice == 0) print(image);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Receipt error: " + ex.getMessage());
        }
    }

    static BufferedImage draw(int number) throws Exception {
        String[] s = new SaleService().getAll().get(number - 1).split(",");
        String product = s[1];
        for (Product p : new ProductService().getAll()) {
            if (p.getId().equals(s[1])) product = p.getName();
        }
        int quantity = Integer.parseInt(s[2]);
        double total = Double.parseDouble(s[3]);
        double discount = s.length > 5 ? Double.parseDouble(s[5]) : 0;
        int points = s.length > 9 ? Integer.parseInt(s[9]) : 0;
        double subtotal = (total + points) / (1 - discount / 100);

        List<String> lines = List.of(
                "     TechZone Computer Shop",
                "--------------------------------",
                "Invoice : INV-" + number,
                "Date    : " + s[4] + (s.length > 6 ? " " + s[6] : ""),
                "Customer: " + s[0],
                "Staff   : " + (s.length > 8 ? s[8] : "-"),
                "--------------------------------",
                product,
                row(quantity + " x " + money(subtotal / quantity), subtotal),
                "--------------------------------",
                row("Subtotal", subtotal),
                row("Discount", subtotal * discount / 100),
                row("Points used", points),
                row("TOTAL (Tk)", total),
                row("Paid by", s.length > 7 ? s[7] : "-"),
                "--------------------------------",
                "     Thank you, come again!");

        int width = 320, qrSize = 140;
        int height = 40 + lines.size() * 18 + qrSize;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        int y = 24;
        for (String line : lines) {
            g.drawString(line, 32, y);
            y += 18;
        }

        String code = "TechZone|INV-" + number + "|" + s[4] + "|" + s[0] + "|" + total + " Tk";
        BitMatrix qr = new QRCodeWriter().encode(code, BarcodeFormat.QR_CODE, qrSize, qrSize);
        for (int i = 0; i < qrSize; i++) {
            for (int j = 0; j < qrSize; j++) {
                if (qr.get(i, j)) image.setRGB((width - qrSize) / 2 + i, y - 10 + j, 0);
            }
        }
        g.dispose();
        return image;
    }

    private static String money(double value) { return String.format("%.2f", value); }

    private static String row(String label, double value) { return row(label, money(value)); }

    private static String row(String label, String value) {
        return String.format("%-18s%14s", label, value);
    }

    private static void print(BufferedImage image) throws PrinterException {
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setPrintable((graphics, format, page) -> {
            if (page > 0) return java.awt.print.Printable.NO_SUCH_PAGE;
            graphics.drawImage(image, (int) format.getImageableX(), (int) format.getImageableY(),
                    image.getWidth() * 3 / 4, image.getHeight() * 3 / 4, null);
            return java.awt.print.Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) job.print();
    }
}