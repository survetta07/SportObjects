import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class ChartMaker {

    // Рисуем диаграмму и сохраняем её в картинку
    public static void saveChart(ArrayList<RegionCount> counts, String fileName) {
        // данные для диаграммы: регион и количество объектов
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (RegionCount rc : counts) {
            dataset.addValue(rc.getCount(), "Объекты спорта", rc.getRegion());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Количество объектов спорта по регионам",
                "Регион",
                "Количество объектов",
                dataset,
                PlotOrientation.HORIZONTAL,
                false, false, false);

        try {
            // картинка высокая, чтобы поместились все 85 регионов
            ChartUtils.saveChartAsPNG(new File(fileName), chart, 1200, 2200);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения диаграммы: " + e.getMessage());
        }
    }
}