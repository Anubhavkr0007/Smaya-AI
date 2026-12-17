package Model;

public class SearchResult {

    private final String name;
    private final String path;
    private final String type;
    private final String matchedBy; // "name" or "content"

    public SearchResult(String name, String path, String type, String matchedBy) {
        this.name = name;
        this.path = path;
        this.type = type;
        this.matchedBy = matchedBy;
    }

    public String getName() { return name; }
    public String getPath() { return path; }
    public String getType() { return type; }
    public String getMatchedBy() { return matchedBy; }
}
