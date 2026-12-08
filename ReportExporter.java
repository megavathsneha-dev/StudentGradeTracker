
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ReportExporter {

    private static final String[] SUBJECTS = {
        "Java", "Python", "DBMS", "OS", "Networks"
    };

    // Export student records as CSV
    public static void exportCsv(
            File file, List<Student> students) throws IOException {

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                    new FileOutputStream(file),
                    StandardCharsets.UTF_8))) {

            writer.println(
                "Student ID,Name,Java,Python,DBMS,OS,Networks,Total,Average,Grade"
            );

            for (Student s : students) {

                writer.print(csv(s.getId()) + ",");
                writer.print(csv(s.getName()));

                for (int i = 0; i < 5; i++) {
                    writer.print("," + s.getMark(i));
                }

                writer.print("," + s.calculateTotal());
                writer.print("," + String.format(
                    java.util.Locale.US, "%.2f",
                    s.calculateAverage()
                ));
                writer.println("," + s.calculateGrade());
            }
        }
    }

    // Handle commas and quotation marks in CSV values
    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Export student report as PDF
    public static void exportPdf(
            File file, List<Student> students) throws IOException {

        StringBuilder content = new StringBuilder();

        content.append("BT\n");
        content.append("/F1 10 Tf\n");
        content.append("50 790 Td\n");
        content.append("13 TL\n");

        addPdfLine(content, "STUDENT GRADE TRACKER REPORT");
        addPdfLine(content, "======================================");
        addPdfLine(content, "Total Students: " + students.size());
        addPdfLine(content, "");

        for (Student s : students) {

            addPdfLine(content,
                "Student ID: " + s.getId());

            addPdfLine(content,
                "Student Name: " + s.getName());

            for (int i = 0; i < 5; i++) {
                addPdfLine(content,
                    SUBJECTS[i] + ": " + s.getMark(i) + "/100");
            }

            addPdfLine(content,
                "Total: " + s.calculateTotal() + "/500");

            addPdfLine(content,
                "Average: " + String.format(
                    java.util.Locale.US, "%.2f%%",
                    s.calculateAverage()
                ));

            addPdfLine(content,
                "Grade: " + s.calculateGrade());

            addPdfLine(content,
                "--------------------------------------");
        }

        addPdfLine(content, "End of Report");
        content.append("ET\n");

        byte[] stream = content.toString().getBytes(
            StandardCharsets.ISO_8859_1
        );

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int[] offsets = new int[6];

        write(output, "%PDF-1.4\n");

        offsets[1] = output.size();
        write(output,
            "1 0 obj\n" +
            "<< /Type /Catalog /Pages 2 0 R >>\n" +
            "endobj\n");

        offsets[2] = output.size();
        write(output,
            "2 0 obj\n" +
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n" +
            "endobj\n");

        offsets[3] = output.size();
        write(output,
            "3 0 obj\n" +
            "<< /Type /Page /Parent 2 0 R " +
            "/MediaBox [0 0 595 842] " +
            "/Resources << /Font << /F1 4 0 R >> >> " +
            "/Contents 5 0 R >>\n" +
            "endobj\n");

        offsets[4] = output.size();
        write(output,
            "4 0 obj\n" +
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\n" +
            "endobj\n");

        offsets[5] = output.size();

        write(output,
            "5 0 obj\n" +
            "<< /Length " + stream.length + " >>\n" +
            "stream\n");

        output.write(stream);

        write(output,
            "\nendstream\n" +
            "endobj\n");

        int xref = output.size();

        write(output,
            "xref\n" +
            "0 6\n" +
            "0000000000 65535 f \n");

        for (int i = 1; i <= 5; i++) {
            write(output,
                String.format(
                    java.util.Locale.US,
                    "%010d 00000 n \n",
                    offsets[i]
                )
            );
        }

        write(output,
            "trailer\n" +
            "<< /Size 6 /Root 1 0 R >>\n" +
            "startxref\n" +
            xref + "\n" +
            "%%EOF\n"
        );

        try (FileOutputStream fos = new FileOutputStream(file)) {
            output.writeTo(fos);
        }
    }

    private static void addPdfLine(
            StringBuilder content, String text) {

        String safe = text
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)");

        StringBuilder ascii = new StringBuilder();

        for (char ch : safe.toCharArray()) {
            ascii.append(ch >= 32 && ch <= 126 ? ch : '?');
        }

        content.append("(")
            .append(ascii)
            .append(") Tj\nT*\n");
    }

    private static void write(
            ByteArrayOutputStream output, String text)
            throws IOException {

        output.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}