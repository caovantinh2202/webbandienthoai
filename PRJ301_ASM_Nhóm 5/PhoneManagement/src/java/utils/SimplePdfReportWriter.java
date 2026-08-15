package utils;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public final class SimplePdfReportWriter {

    private static final int PAGE_WIDTH_POINTS = 842;
    private static final int PAGE_HEIGHT_POINTS = 595;
    private static final int IMAGE_WIDTH = 1684;
    private static final int IMAGE_HEIGHT = 1190;
    private static final int MARGIN = 80;
    private static final int LINE_HEIGHT = 34;
    private static final int MAX_LINES_PER_PAGE = 28;

    private SimplePdfReportWriter() {
    }

    public static void write(OutputStream output, List<String> lines) throws IOException {
        List<List<String>> pages = paginate(lines == null ? new ArrayList<>() : lines);
        List<byte[]> pageImages = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            pageImages.add(renderPage(pages.get(i), i + 1, pages.size()));
        }
        writePdf(output, pageImages);
    }

    private static List<List<String>> paginate(List<String> lines) {
        List<List<String>> pages = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String line : lines) {
            if (current.size() >= MAX_LINES_PER_PAGE) {
                pages.add(current);
                current = new ArrayList<>();
            }
            current.add(line == null ? "" : line);
        }
        if (current.isEmpty()) {
            current.add("Không có dữ liệu.");
        }
        pages.add(current);
        return pages;
    }

    private static byte[] renderPage(List<String> lines, int pageNumber, int pageCount) throws IOException {
        BufferedImage image = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);

            Font titleFont = new Font("SansSerif", Font.BOLD, 34);
            Font sectionFont = new Font("SansSerif", Font.BOLD, 24);
            Font bodyFont = new Font("SansSerif", Font.PLAIN, 22);
            Font footerFont = new Font("SansSerif", Font.PLAIN, 18);

            int y = MARGIN;
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (i == 0 && pageNumber == 1) {
                    graphics.setFont(titleFont);
                    graphics.setColor(new Color(21, 34, 54));
                } else if (!line.isEmpty() && !line.startsWith(" ") && !line.matches("^\\d+\\. .*")
                        && !line.contains("|") && !line.contains(":")) {
                    graphics.setFont(sectionFont);
                    graphics.setColor(new Color(21, 34, 54));
                } else {
                    graphics.setFont(bodyFont);
                    graphics.setColor(new Color(43, 52, 69));
                }
                y = drawWrappedLine(graphics, line, MARGIN, y, IMAGE_WIDTH - (MARGIN * 2), LINE_HEIGHT);
            }

            graphics.setColor(new Color(220, 225, 232));
            graphics.drawLine(MARGIN, IMAGE_HEIGHT - 70, IMAGE_WIDTH - MARGIN, IMAGE_HEIGHT - 70);
            graphics.setColor(new Color(99, 110, 125));
            graphics.setFont(footerFont);
            graphics.drawString("Trang " + pageNumber + "/" + pageCount, IMAGE_WIDTH - MARGIN - 120, IMAGE_HEIGHT - 35);
        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream imageBytes = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", imageBytes);
        return imageBytes.toByteArray();
    }

    private static int drawWrappedLine(Graphics2D graphics, String line, int x, int y, int width, int lineHeight) {
        if (line == null || line.isEmpty()) {
            return y + lineHeight;
        }
        FontMetrics metrics = graphics.getFontMetrics();
        StringBuilder current = new StringBuilder();
        for (String word : line.split("\\s+")) {
            String next = current.length() == 0 ? word : current + " " + word;
            if (metrics.stringWidth(next) <= width) {
                current.setLength(0);
                current.append(next);
                continue;
            }
            graphics.drawString(current.toString(), x, y);
            y += lineHeight;
            current.setLength(0);
            current.append(word);
        }
        graphics.drawString(current.toString(), x, y);
        return y + lineHeight;
    }

    private static void writePdf(OutputStream output, List<byte[]> images) throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        int pageCount = images.size();
        int totalObjects = 2 + pageCount * 3;

        writeAscii(pdf, "%PDF-1.4\n");
        writeObject(pdf, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            int pageObject = 3 + i * 3;
            kids.append(pageObject).append(" 0 R ");
        }
        writeObject(pdf, offsets, 2, "<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>");

        for (int i = 0; i < pageCount; i++) {
            int pageObject = 3 + i * 3;
            int contentObject = pageObject + 1;
            int imageObject = pageObject + 2;
            writeObject(pdf, offsets, pageObject, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 "
                    + PAGE_WIDTH_POINTS + " " + PAGE_HEIGHT_POINTS + "] /Resources << /XObject << /Im0 "
                    + imageObject + " 0 R >> >> /Contents " + contentObject + " 0 R >>");

            byte[] content = ("q\n" + PAGE_WIDTH_POINTS + " 0 0 " + PAGE_HEIGHT_POINTS
                    + " 0 0 cm\n/Im0 Do\nQ\n").getBytes(StandardCharsets.US_ASCII);
            writeStreamObject(pdf, offsets, contentObject, "<< /Length " + content.length + " >>", content);

            byte[] image = images.get(i);
            writeStreamObject(pdf, offsets, imageObject, "<< /Type /XObject /Subtype /Image /Width " + IMAGE_WIDTH
                    + " /Height " + IMAGE_HEIGHT + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
                    + image.length + " >>", image);
        }

        int xrefOffset = pdf.size();
        writeAscii(pdf, "xref\n0 " + (totalObjects + 1) + "\n");
        writeAscii(pdf, "0000000000 65535 f \n");
        for (Integer offset : offsets) {
            writeAscii(pdf, String.format("%010d 00000 n \n", offset));
        }
        writeAscii(pdf, "trailer\n<< /Size " + (totalObjects + 1) + " /Root 1 0 R >>\n");
        writeAscii(pdf, "startxref\n" + xrefOffset + "\n%%EOF");
        output.write(pdf.toByteArray());
    }

    private static void writeObject(ByteArrayOutputStream pdf, List<Integer> offsets, int objectNumber, String body)
            throws IOException {
        offsets.add(pdf.size());
        writeAscii(pdf, objectNumber + " 0 obj\n" + body + "\nendobj\n");
    }

    private static void writeStreamObject(ByteArrayOutputStream pdf, List<Integer> offsets, int objectNumber,
                                          String dictionary, byte[] stream) throws IOException {
        offsets.add(pdf.size());
        writeAscii(pdf, objectNumber + " 0 obj\n" + dictionary + "\nstream\n");
        pdf.write(stream);
        writeAscii(pdf, "\nendstream\nendobj\n");
    }

    private static void writeAscii(ByteArrayOutputStream output, String value) throws IOException {
        output.write(value.getBytes(StandardCharsets.US_ASCII));
    }
}
