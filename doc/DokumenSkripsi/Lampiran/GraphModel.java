package id.ac.unpar;

import java.util.ArrayList;
import java.util.List;

public class GraphModel {
    private List<GraphNode> nodes = new ArrayList<>();
    private List<GraphEdge> edges = new ArrayList<>();

    public void addNode(GraphNode node) {
        if (findNodeByLabel(node.getTagName()) == null) {
            nodes.add(node);
        }
    }

    public void addEdge(GraphEdge newEdge) {
        for (GraphEdge edge : edges) {
            if (edge.getSourceId() == newEdge.getSourceId() && edge.getTargetId() == newEdge.getTargetId()) {
                edge.incrementWeight(); // Tambah bobot jika edge sudah ada
                return;
            }
        }
        edges.add(newEdge);
    }

    public GraphNode findNodeByLabel(String label) {
        for (GraphNode node : nodes) {
            if (node.getTagName().equals(label)) {
                return node;
            }
        }
        return null;
    }

    public GraphNode findNodeById(int id) {
        for (GraphNode node : nodes) {
            if (node.getId() == id) {
                return node;
            }
        }
        return null;
    }

    public List<GraphNode> getNodes() {
        return nodes;
    }

    public List<GraphEdge> getEdges() {
        return edges;
    }
}