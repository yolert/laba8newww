package client.gui;

import common.model.StudyGroup;

import javax.swing.table.AbstractTableModel;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * TableModel для коллекции StudyGroup.
 * Числа и дата форматируются по текущей локали.
 * Фильтрация и сортировка через Streams API.
 */
public class GroupTableModel extends AbstractTableModel {

    private static final String[] COL_KEYS = {
            "table.col.id", "table.col.name", "table.col.coord_x", "table.col.coord_y",
            "table.col.creation_date", "table.col.students", "table.col.expelled",
            "table.col.form", "table.col.semester", "table.col.admin", "table.col.owner"
    };

    private List<StudyGroup> allRows = new ArrayList<>();
    private List<StudyGroup> filteredRows = new ArrayList<>();
    private List<String> ownersList = new ArrayList<>();

    private int filterColIdx = -1;
    private String filterValue = "";
    private int sortColIdx = -1;
    private boolean sortAsc = true;

    private final LocaleManager lm = LocaleManager.getInstance();

    @Override public int getRowCount() { return filteredRows.size(); }
    @Override public int getColumnCount() { return COL_KEYS.length; }
    @Override public String getColumnName(int col) { return lm.get(COL_KEYS[col]); }

    @Override
    public Object getValueAt(int row, int col) {
        if (row >= filteredRows.size()) return null;
        StudyGroup sg = filteredRows.get(row);
        int fullIdx = allRows.indexOf(sg);
        String owner = (fullIdx >= 0 && fullIdx < ownersList.size()) ? ownersList.get(fullIdx) : "";

        Locale locale = lm.getLocale();
        NumberFormat nf = NumberFormat.getNumberInstance(locale);
        nf.setMaximumFractionDigits(2);
        DateTimeFormatter dtf = DateTimeFormatter
                .ofLocalizedDateTime(FormatStyle.SHORT)
                .withLocale(locale);

        return switch (col) {
            case 0  -> sg.getId();
            case 1  -> sg.getName();
            case 2  -> nf.format(sg.getCoordinates().getX());
            case 3  -> nf.format(sg.getCoordinates().getY());
            case 4  -> sg.getCreationDate() != null
                    ? sg.getCreationDate().format(dtf) : "";
            case 5  -> nf.format(sg.getStudentsCount());
            case 6  -> nf.format(sg.getShouldBeExpelled());
            case 7  -> sg.getFormOfEducation() != null
                    ? sg.getFormOfEducation().name() : "";
            case 8  -> sg.getSemesterEnum() != null
                    ? sg.getSemesterEnum().name() : "";
            case 9  -> sg.getGroupAdmin() != null
                    ? sg.getGroupAdmin().getName() : "";
            case 10 -> owner;
            default -> "";
        };
    }

    public void setData(List<StudyGroup> groups, List<String> owners) {
        this.allRows   = new ArrayList<>(groups);
        this.ownersList = new ArrayList<>(owners);
        applyFilterAndSort();
    }

    public void setFilter(int colIdx, String value) {
        this.filterColIdx = colIdx;
        this.filterValue  = value == null ? "" : value.toLowerCase();
        applyFilterAndSort();
    }

    public void clearFilter() {
        filterColIdx = -1;
        filterValue  = "";
        applyFilterAndSort();
    }

    public void setSort(int colIdx, boolean asc) {
        this.sortColIdx = colIdx;
        this.sortAsc    = asc;
        applyFilterAndSort();
    }

    /** Streams API: фильтрация + сортировка */
    private void applyFilterAndSort() {
        // Фильтрация
        filteredRows = allRows.stream()
                .filter(sg -> {
                    if (filterColIdx < 0 || filterValue.isEmpty()) return true;
                    int fullIdx = allRows.indexOf(sg);
                    String cell = String.valueOf(getValueAtFull(sg, filterColIdx,
                                    fullIdx < ownersList.size() ? ownersList.get(fullIdx) : ""))
                            .toLowerCase();
                    return cell.contains(filterValue);
                })
                .collect(Collectors.toList());

        // Сортировка
        if (sortColIdx >= 0) {
            filteredRows = filteredRows.stream()
                    .sorted((a, b) -> {
                        int ia = allRows.indexOf(a);
                        int ib = allRows.indexOf(b);
                        String oa = ia < ownersList.size() ? ownersList.get(ia) : "";
                        String ob = ib < ownersList.size() ? ownersList.get(ib) : "";
                        Object va = getValueAtFull(a, sortColIdx, oa);
                        Object vb = getValueAtFull(b, sortColIdx, ob);
                        int cmp = compareObjects(va, vb);
                        return sortAsc ? cmp : -cmp;
                    })
                    .collect(Collectors.toList());
        }

        fireTableStructureChanged(); // обновить заголовки + данные
    }

    /** Возвращает сырое (нелокализованное) значение для сортировки/фильтрации */
    private Object getValueAtFull(StudyGroup sg, int col, String owner) {
        return switch (col) {
            case 0  -> sg.getId();
            case 1  -> sg.getName();
            case 2  -> sg.getCoordinates().getX();
            case 3  -> sg.getCoordinates().getY();
            case 4  -> sg.getCreationDate() != null ? sg.getCreationDate().toString() : "";
            case 5  -> sg.getStudentsCount();
            case 6  -> sg.getShouldBeExpelled();
            case 7  -> sg.getFormOfEducation() != null ? sg.getFormOfEducation().name() : "";
            case 8  -> sg.getSemesterEnum() != null ? sg.getSemesterEnum().name() : "";
            case 9  -> sg.getGroupAdmin() != null ? sg.getGroupAdmin().getName() : "";
            case 10 -> owner;
            default -> "";
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private int compareObjects(Object a, Object b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        if (a instanceof Comparable && b instanceof Comparable)
            return ((Comparable) a).compareTo(b);
        return a.toString().compareTo(b.toString());
    }

    public StudyGroup getGroupAt(int row) {
        if (row < 0 || row >= filteredRows.size()) return null;
        return filteredRows.get(row);
    }
}
