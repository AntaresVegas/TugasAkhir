package id.ac.unpar;

public class GraphEdge {
    private int sourceId;
    private int targetId;
    private int weight; // Bobot jumlah hyperlink dari source ke target

    public GraphEdge(int sourceId, int targetId) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.weight = 1;
    }

    public void incrementWeight() {
        this.weight++;
    }

    public int getSourceId() {
        return sourceId;
    }

    public int getTargetId() {
        return targetId;
    }

    public int getWeight() {
        return weight;
    }
}