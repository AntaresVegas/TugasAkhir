package id.ac.unpar;

public class GraphVisualizer {
    public void visualize(String dotFileName) {
        if (dotFileName == null) {
            System.err.println("File DOT tidak ditemukan, visualisasi dibatalkan.");
            return;
        }

        String outputImage = dotFileName.replace(".dot", ".png");

        try {
            System.out.println("Sedang merender gambar " + outputImage + "...");
            ProcessBuilder pb = new ProcessBuilder("dot", "-Tpng", dotFileName, "-o", outputImage);
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                System.out.println("Visualisasi graf berhasil disimpan ke: " + outputImage);
            } else {
                System.out.println("Graphviz gagal dijalankan. Pastikan Graphviz terinstal, atau jalankan manual:");
                System.out.println("dot -Tpng " + dotFileName + " -o " + outputImage);
            }
        } catch (Exception e) {
            System.out.println("Jalankan perintah berikut di terminal untuk membuat gambar:");
            System.out.println("dot -Tpng " + dotFileName + " -o " + outputImage);
        }
    }
}