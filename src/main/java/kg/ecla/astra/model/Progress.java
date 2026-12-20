package kg.ecla.astra.model;

public record Progress(int attempts, int hits, String solved, boolean bookmark, boolean wrong) {
    public boolean complete() { return solved != null; }
    public static final Progress EMPTY = new Progress(0,0,null,false,false);
}
