package id.rmpt.mobile.model;

public class ChoiceItem {
    public final String value;
    public final String label;

    public ChoiceItem(String value, String label) {
        this.value = value == null ? "" : value;
        this.label = label == null ? "" : label;
    }

    @Override public String toString() { return label; }
}
