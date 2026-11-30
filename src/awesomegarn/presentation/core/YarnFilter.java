package awesomegarn.presentation.core;

import awesomegarn.domain.Material;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * De fire filtre fra mockuppen (farve, materiale, producent, pind) plus søgetekst (FK-09, FK-10).
 * Alle aktive betingelser skal være opfyldt (AND). null = "Alle".
 */
public class YarnFilter {

    private YarnColor color;
    private Material material;
    private String manufacturer;
    private Double needleThickness;
    private String searchText = "";

    public YarnColor getColor() { return color; }
    public void setColor(YarnColor color) { this.color = color; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public Double getNeedleThickness() { return needleThickness; }
    public void setNeedleThickness(Double needleThickness) { this.needleThickness = needleThickness; }
    public String getSearchText() { return searchText; }
    public void setSearchText(String searchText) { this.searchText = searchText == null ? "" : searchText; }

    /** Nulstiller de fire filtre. Søgeteksten røres IKKE. */
    public void reset() {
        color = null;
        material = null;
        manufacturer = null;
        needleThickness = null;
    }

    /** True, hvis mindst ét af de fire filtre er aktivt. */
    public boolean hasActiveFilters() {
        return color != null || material != null || hasText(manufacturer) || needleThickness != null;
    }

    /** True, hvis et filter eller en søgning er aktiv (bruges til "Viser X af Y garn"). */
    public boolean isNarrowing() {
        return hasActiveFilters() || hasText(searchText);
    }

    /**
     * True, hvis garnet opfylder alle filtre og søgningen.
     * Søgning: ikke case-sensitiv, delstreng i alle tekstfelter (farve, materiale, vægt, nøgler,
     * fibersammensætning, producent, indfarvningsnr., pindetykkelse, vaskeanvisning).
     */
    public boolean matches(Yarn yarn) {
        Objects.requireNonNull(yarn, "yarn");

        if (color != null && yarn.getColor() != color) return false;
        if (material != null && yarn.getMaterial() != material) return false;
        if (hasText(manufacturer) && !manufacturer.equalsIgnoreCase(yarn.getManufacturer())) return false;
        if (needleThickness != null
            && (yarn.getRecommendedNeedleThickness() == null
                || Double.compare(needleThickness, yarn.getRecommendedNeedleThickness()) != 0)) {
            return false;
        }

        String query = searchText.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return true;

        List<String> searchableValues = new ArrayList<>();
        addIfPresent(searchableValues, yarn.getColor() == null ? null : yarn.getColor().getLabel());
        addIfPresent(searchableValues, yarn.getMaterial() == null ? null : yarn.getMaterial().getLabel());
        addIfPresent(searchableValues, NumberText.plain(yarn.getWeight()));
        addIfPresent(searchableValues, NumberText.grouped(yarn.getWeight()));
        addIfPresent(searchableValues, Integer.toString(yarn.getNumberOfSkeins()));
        addIfPresent(searchableValues, yarn.getFiberComposition());
        addIfPresent(searchableValues, yarn.getManufacturer());
        addIfPresent(searchableValues, yarn.getDyeLotNumber());
        if (yarn.getRecommendedNeedleThickness() != null) {
            addIfPresent(searchableValues, NumberText.plain(yarn.getRecommendedNeedleThickness()));
            addIfPresent(searchableValues, NumberText.grouped(yarn.getRecommendedNeedleThickness()));
        }
        addIfPresent(searchableValues, yarn.getWashingInstruction() == null
            ? null : yarn.getWashingInstruction().getLabel());

        return searchableValues.stream()
            .map(value -> value.toLowerCase(Locale.ROOT))
            .anyMatch(value -> value.contains(query));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private void addIfPresent(List<String> values, String value) {
        if (value != null) values.add(value);
    }
}
