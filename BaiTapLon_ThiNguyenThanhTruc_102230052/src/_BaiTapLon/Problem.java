package _BaiTapLon;

public class Problem {
    private int id;
    private String description;
    private String inputFormat;
    private String outputFormat;

    // Constructor
    public Problem(int id, String description, String inputFormat, String outputFormat) {
        this.id = id;
        this.description = description;
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
    }

    public int getId() { return id; }
    public String getDescription() { return description; }
    public String getInputFormat() { return inputFormat; }
    public String getOutputFormat() { return outputFormat; }
}