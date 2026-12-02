package id.ac.unpar;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class DotGenerator {
    public String generate(GraphModel graph, String baseFileName) {
        String dotFileName = baseFileName + ".dot";

        try (FileWriter writer = new FileWriter(dotFileName)) {
            writer.write("digraph G {\n");
            writer.write("    rankdir=LR;\n");
            writer.write("    ranksep=1.4;\n");
            writer.write("    nodesep=0.15;\n");
            writer.write("    splines=bezier;\n");
            writer.write("    dpi=150;\n");
            writer.write("    node [shape=oval, fontname=\"Arial\", fontsize=11, margin=\"0.08,0.04\"];\n");
            writer.write("    edge [color=\"#77777760\", penwidth=0.8, arrowsize=0.5, labelfontname=\"Arial\", labelfontsize=9, labeldistance=2.0, labelangle=-15, labelfontcolor=\"#111111\"];\n\n");

            // Tulis semua node dalam bentuk oval
            for (GraphNode node : graph.getNodes()) {
                String idLabel = node.getTagName().replace("\"", "\\\"");
                writer.write("    \"" + idLabel + "\";\n");
            }

            writer.write("\n");

            // Tandai node awal (header, footer, dan node halaman pertama) sebagai kolom akar
            Set<Integer> hasPrimaryRank = new HashSet<>();
            for (GraphNode node : graph.getNodes()) {
                String tag = node.getTagName();
                if ("header".equals(tag) || "footer".equals(tag) || "/".equals(tag)) {
                    hasPrimaryRank.add(node.getId());
                }
            }

            // Tulis semua directed edge beserta bobotnya
            for (GraphEdge edge : graph.getEdges()) {
                GraphNode source = graph.findNodeById(edge.getSourceId());
                GraphNode target = graph.findNodeById(edge.getTargetId());

                if (source != null && target != null) {
                    String srcLabel = source.getTagName().replace("\"", "\\\"");
                    String tgtLabel = target.getTagName().replace("\"", "\\\"");

                    // Hanya edge pertama menuju target baru yang menentukan posisi kolom (tree backbone)
                    boolean isTreeEdge = hasPrimaryRank.add(target.getId());
                    String constraintAttr = isTreeEdge ? "" : ", constraint=false, color=\"#99999935\"";

                    writer.write("    \"" + srcLabel + "\" -> \"" + tgtLabel +
                            "\" [headlabel=" + edge.getWeight() + constraintAttr + "];\n");
                }
            }

            writer.write("}\n");
            System.out.println("File " + dotFileName + " berhasil dibuat.");
            return dotFileName;

        } catch (IOException e) {
            System.err.println("Gagal menulis file DOT: " + e.getMessage());
            return null;
        }
    }
}