package id.rmpt.mobile.model;

public class FieldSpec {
    public enum Type { TEXT, PHONE, MULTILINE, NUMBER, CHOICE, DATE, TIME, BOOLEAN }

    public final String key;
    public final String label;
    public final Type type;
    public final boolean required;
    public final String choiceSource;
    public final String[] options;
    public final boolean optionalChoice;
    public final String helper;

    private FieldSpec(String key, String label, Type type, boolean required,
                      String choiceSource, String[] options, boolean optionalChoice,
                      String helper) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.required = required;
        this.choiceSource = choiceSource;
        this.options = options;
        this.optionalChoice = optionalChoice;
        this.helper = helper;
    }

    public static FieldSpec text(String key, String label, boolean required) {
        return new FieldSpec(key, label, Type.TEXT, required, null, null, false, null);
    }
    public static FieldSpec phone(String key, String label, boolean required) {
        return new FieldSpec(key, label, Type.PHONE, required, null, null, false, null);
    }
    public static FieldSpec multiline(String key, String label, boolean required) {
        return new FieldSpec(key, label, Type.MULTILINE, required, null, null, false, null);
    }
    public static FieldSpec multiline(String key, String label, boolean required, String helper) {
        return new FieldSpec(key, label, Type.MULTILINE, required, null, null, false, helper);
    }
    public static FieldSpec number(String key, String label, boolean required) {
        return new FieldSpec(key, label, Type.NUMBER, required, null, null, false, null);
    }
    public static FieldSpec date(String key, String label, boolean required) {
        return new FieldSpec(key, label, Type.DATE, required, null, null, false, null);
    }
    public static FieldSpec time(String key, String label, boolean required) {
        return new FieldSpec(key, label, Type.TIME, required, null, null, false, null);
    }
    public static FieldSpec choice(String key, String label, boolean required, String... options) {
        return new FieldSpec(key, label, Type.CHOICE, required, null, options, false, null);
    }
    public static FieldSpec reference(String key, String label, boolean required, String source, boolean optional) {
        return new FieldSpec(key, label, Type.CHOICE, required, source, null, optional, null);
    }
    public static FieldSpec toggle(String key, String label, String helper) {
        return new FieldSpec(key, label, Type.BOOLEAN, false, null, null, false, helper);
    }
}
