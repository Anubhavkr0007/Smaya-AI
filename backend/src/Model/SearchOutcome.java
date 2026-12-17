package Model;

import java.util.List;

/** Results plus information about whether the search had to stop early. */
public class SearchOutcome {

    private final List<SearchResult> results;
    private final boolean partial;
    private final long tookMs;

    public SearchOutcome(List<SearchResult> results, boolean partial, long tookMs) {
        this.results = results;
        this.partial = partial;
        this.tookMs = tookMs;
    }

    public List<SearchResult> getResults() { return results; }
    public boolean isPartial() { return partial; }
    public long getTookMs() { return tookMs; }
}
