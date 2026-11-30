package awesomegarn.presentation.core;

import awesomegarn.domain.Material;
import awesomegarn.domain.Statistics;
import awesomegarn.domain.Yarn;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Udregner statistikken (FK-12) ud fra beholdningen. Beregnes på ny, hver gang statistikfanen åbnes. */
public class StatisticsCalculator {

    /**
     * Antal garntyper (= antal Yarn-poster), samlet antal nøgler, samlet vægt og pr. materiale:
     * antal typer, antal nøgler og procent af typer. Kun materialer med mindst én type tages med,
     * sorteret med flest typer først. Procenterne skal udregnes, ikke hardcodes.
     */
    public Statistics calculate(List<Yarn> yarns) {
        int totalSkeins = 0;
        double totalWeight = 0;
        Map<Material, MaterialTotals> totalsByMaterial = new EnumMap<>(Material.class);

        for (Yarn yarn : yarns) {
            totalSkeins += yarn.getNumberOfSkeins();
            totalWeight += yarn.getWeight();

            Material material = yarn.getMaterial();
            if (material != null) {
                MaterialTotals totals = totalsByMaterial.computeIfAbsent(material, ignored -> new MaterialTotals());
                totals.yarnTypes++;
                totals.skeins += yarn.getNumberOfSkeins();
            }
        }

        List<Statistics.MaterialStat> materialStats = new ArrayList<>();
        for (Material material : Material.values()) {
            MaterialTotals totals = totalsByMaterial.get(material);
            if (totals != null) {
                double percent = yarns.isEmpty() ? 0 : totals.yarnTypes * 100.0 / yarns.size();
                materialStats.add(new Statistics.MaterialStat(material, totals.yarnTypes, totals.skeins, percent));
            }
        }
        materialStats.sort((first, second) -> Integer.compare(second.getYarnTypes(), first.getYarnTypes()));

        return new Statistics(yarns.size(), totalSkeins, totalWeight, materialStats);
    }

    private static class MaterialTotals {
        private int yarnTypes;
        private int skeins;
    }
}
