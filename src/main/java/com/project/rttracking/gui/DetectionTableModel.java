package com.project.rttracking.gui;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.project.rttracking.model.DetectedObject;

public class DetectionTableModel extends AbstractTableModel {

    private final List<DetectedObject> rows = new ArrayList<>();
    private final String[] cols = {"ID", "Label", "Conf", "X", "Y", "W", "H", "Time"};
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");

    public void add(DetectedObject d) {
        rows.add(0, d); // add to top (most recent first)
        if (rows.size() > 200) rows.remove(rows.size() - 1);
        fireTableDataChanged();
    }

    public void clear() {
        rows.clear();
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int col) { return cols[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        DetectedObject d = rows.get(rowIndex);
        switch (columnIndex) {
            case 0: return d.getId();
            case 1: return d.getObjectLabel();
            case 2: return String.format("%.2f", d.getConfidence());
            case 3: return d.getX();
            case 4: return d.getY();
            case 5: return d.getWidth();
            case 6: return d.getHeight();
            case 7: return d.getDetectedAt() == null ? "" : d.getDetectedAt().toLocalTime().format(fmt);
            default: return "";
        }
    }
}
