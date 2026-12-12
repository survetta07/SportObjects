import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        ArrayList<SportObject> list = CsvParser.read("sports.csv");
        System.out.println("Прочитано объектов: " + list.size());

        int withoutRegion = 0;
        for (SportObject o : list) {
            if (o.getRegion().isEmpty()) {
                withoutRegion++;
            }
        }
        System.out.println("Из них без указанного региона: " + withoutRegion);

        Database db = new Database("sports.db");
        db.createTables();
        db.saveAll(list);
        System.out.println("В таблице regions строк: " + db.count("regions"));
        System.out.println("В таблице sport_objects строк: " + db.count("sport_objects"));
        System.out.println();

        // Запрос 1: количество объектов по регионам
        System.out.println("Количество объектов спорта по регионам:");
        ArrayList<RegionCount> counts = db.getCounts();
        for (RegionCount rc : counts) {
            System.out.println(rc.getRegion() + ": " + rc.getCount());
        }
        System.out.println();

        // Диаграмма по этим данным
        ChartMaker.saveChart(counts, "chart.png");

        // Запрос 2: среднее количество объектов в регионе
        System.out.printf("Среднее количество объектов в регионе: %.2f%n", db.getAverage());
        System.out.println();

        // Запрос 3: три региона с самым большим количеством объектов
        System.out.println("Три региона с самым большим количеством объектов:");
        ArrayList<RegionCount> top = db.getTopRegions(3);
        for (int i = 0; i < top.size(); i++) {
            System.out.println((i + 1) + ". " + top.get(i).getRegion() + ": " + top.get(i).getCount());
        }

        db.close();
    }
}
