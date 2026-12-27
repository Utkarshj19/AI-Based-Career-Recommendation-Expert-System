package com.careerexpert.ui;

/*
 * Module owner : Utkarsh Jaiswal (992510170018)
 *
 * Item shown in a JComboBox / JCheckBox: the user sees the LABEL,
 * while the program uses the CODE (which becomes a FOL constant).
 */
public class Option {

    private final String code;
    private final String label;

    public Option(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() { return code; }
    public String getLabel() { return label; }

    @Override
    public String toString() {
        return label;   // JComboBox displays toString()
    }
}
