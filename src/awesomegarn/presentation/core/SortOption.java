package awesomegarn.presentation.core;

import awesomegarn.domain.Material;
import awesomegarn.domain.WashingInstruction;
import awesomegarn.domain.YarnColor;
import awesomegarn.domain.Yarn;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/**
 * Hvilket felt der sorteres på, og i hvilken retning (FK-06). field == null betyder ingen sortering
 * (så vises garn i indtastningsrækkefølge).
 * Navnene i SortField bruges som id på kolonneoverskrifterne i YarnOverview.fxml.
 */
public class SortOption {

    public enum SortField {
        COLOR, WEIGHT, SKEINS, MATERIAL, MANUFACTURER, NEEDLE, WASHING, DYE_LOT, FIBER
    }

    public static final SortOption NONE = new SortOption(null, true);

    private final SortField field;
    private final boolean ascending;

    public SortOption(SortField field, boolean ascending) {
        this.field = field;
        this.ascending = ascending;
    }

    public SortField getField() { return field; }

    public boolean isAscending() { return ascending; }

    /**
     * Comparator for det valgte felt. Tekst sorteres alfabetisk (dansk, Collator), tal efter talværdi.
     * Tomme (null) værdier havner altid til sidst, uanset retning.
     */
    public Comparator<Yarn> comparator() {
        if (field == null) {
            return (first, second) -> 0;
        }

        Collator danishCollator = Collator.getInstance(Locale.forLanguageTag("da-DK"));
        return (first, second) -> switch (field) {
            case COLOR -> compareNullable(label(first.getColor()), label(second.getColor()), danishCollator);
            case WEIGHT -> compareValues(first.getWeight(), second.getWeight(), Double::compare);
            case SKEINS -> compareValues(first.getNumberOfSkeins(), second.getNumberOfSkeins(), Integer::compare);
            case MATERIAL -> compareNullable(label(first.getMaterial()), label(second.getMaterial()), danishCollator);
            case MANUFACTURER -> compareNullable(first.getManufacturer(), second.getManufacturer(), danishCollator);
            case NEEDLE -> compareNullable(first.getRecommendedNeedleThickness(),
                second.getRecommendedNeedleThickness(), Double::compare);
            case WASHING -> compareNullable(label(first.getWashingInstruction()),
                label(second.getWashingInstruction()), danishCollator);
            case DYE_LOT -> compareNullable(first.getDyeLotNumber(), second.getDyeLotNumber(), danishCollator);
            case FIBER -> compareNullable(first.getFiberComposition(), second.getFiberComposition(), danishCollator);
        };
    }

    private <T> int compareValues(T first, T second, Comparator<T> valueOrder) {
        int result = valueOrder.compare(first, second);
        return ascending ? result : -result;
    }

    private <T> int compareNullable(T first, T second, Comparator<T> valueOrder) {
        boolean firstEmpty = isEmpty(first);
        boolean secondEmpty = isEmpty(second);
        if (firstEmpty || secondEmpty) {
            if (firstEmpty && secondEmpty) return 0;
            return firstEmpty ? 1 : -1;
        }
        return compareValues(first, second, valueOrder);
    }

    private boolean isEmpty(Object value) {
        return value == null || value instanceof String text && text.isBlank();
    }

    private String label(YarnColor color) {
        return color == null ? null : color.getLabel();
    }

    private String label(Material material) {
        return material == null ? null : material.getLabel();
    }

    private String label(WashingInstruction instruction) {
        return instruction == null ? null : instruction.getLabel();
    }
}
