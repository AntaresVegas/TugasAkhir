package id.ac.unpar;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Minta input URL
        System.out.print("Input URL (tekan Enter untuk default https://informatika.unpar.ac.id): ");
        String inputUrl = scanner.nextLine().trim();
        if (inputUrl.isEmpty()) {
            inputUrl = "https://informatika.unpar.ac.id";
        }

        // 2. Input nama file
        System.out.print("Input nama file (tekan Enter untuk default 'sitemap'): ");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            fileName = "sitemap";
        }

        // 3. Input kedalaman link (0 = hanya halaman awal, 1 = halaman awal + link langsung, dst.)
        System.out.print("Input kedalaman link (tekan Enter untuk default 1): ");
        String maxDepthInput = scanner.nextLine().trim();
        int maxDepth = 1;
        if (!maxDepthInput.isEmpty()) {
            try {
                int parsed = Integer.parseInt(maxDepthInput);
                if (parsed >= 0) {
                    maxDepth = parsed;
                } else {
                    System.out.println("Input minimal 0, menggunakan default: 1");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid, menggunakan default: 1");
            }
        }

        // 4. Input maksimal halaman
        System.out.print("Input maksimal halaman (tekan Enter untuk default 5): ");
        String maxPagesInput = scanner.nextLine().trim();
        int maxPages = 5;
        if (!maxPagesInput.isEmpty()) {
            try {
                int parsed = Integer.parseInt(maxPagesInput);
                if (parsed >= 1) {
                    maxPages = parsed;
                } else {
                    System.out.println("Input minimal 1, menggunakan default: 5");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid, menggunakan default: 5");
            }
        }

        // 5. Memanggil controller untuk bagian visualisasi
        VisualizationController controller = new VisualizationController();
        controller.visualize(inputUrl, fileName, maxDepth, maxPages);
        scanner.close();
    }
}