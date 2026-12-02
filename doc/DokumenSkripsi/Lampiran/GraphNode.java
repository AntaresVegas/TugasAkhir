package id.ac.unpar;

public class GraphNode {
    private int id;
    private String tagName; // Menyimpan url-path, "header", atau "footer"

    public GraphNode(int id, String tagName) {
        this.id = id;
        this.tagName = tagName;
    }

    public int getId() {
        return id;
    }

    public String getTagName() {
        return tagName;
    }
}