package id.ac.unpar;

public class VisualizationController {
    public void visualize(String url, String baseFileName, int maxDepth, int maxPages) {
        try {
            System.out.println("Memulai web crawling pada: " + url +
                    " (Maksimal kedalaman: " + maxDepth + ", Maksimal halaman: " + maxPages + ")");

            DomTraversal traversal = new DomTraversal(maxDepth, maxPages);
            GraphModel graph = traversal.traverse(url);

            DotGenerator dotGen = new DotGenerator();
            String generatedDotFile = dotGen.generate(graph, baseFileName);

            GraphVisualizer visualizer = new GraphVisualizer();
            visualizer.visualize(generatedDotFile);

            showDetails(graph);

        } catch (Exception e) {
            System.err.println("Terjadi kesalahan saat memproses situs: " + e.getMessage());
        }
    }

    public void showDetails(GraphModel graph) {
        System.out.println("\n=== Ringkasan Analisis Graf Situs Web ===");
        System.out.println("Total Node (Halaman + Header/Footer) : " + graph.getNodes().size());
        System.out.println("Total Directed Edge (Relasi Link)    : " + graph.getEdges().size());

        System.out.println("\nDaftar Relasi & Bobot Link:");
        for (GraphEdge edge : graph.getEdges()) {
            String src = graph.findNodeById(edge.getSourceId()).getTagName();
            String tgt = graph.findNodeById(edge.getTargetId()).getTagName();
            System.out.println("  " + src + " -> " + tgt + " (Bobot: " + edge.getWeight() + ")");
        }
    }
}