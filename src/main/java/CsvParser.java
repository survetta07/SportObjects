import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class CsvParser {

    public static ArrayList<SportObject> read(String fileName) {
        ArrayList<SportObject> list = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(fileName), "windows-1251"));
            String line = reader.readLine(); // первая строка - заголовок, пропускаем
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                // номер,"название","регион","адрес","дата"
                int comma = line.indexOf(",");
                if (comma == -1) {
                    continue;
                }
                String number = line.substring(0, comma);
                String rest = line.substring(comma + 1);

                // с конца: сначала дата, потом адрес, потом регион
                String date = "";
                if (rest.endsWith(",")) {
                    rest = rest.substring(0, rest.length() - 1); // даты нет
                } else {
                    int p = rest.lastIndexOf(",\"");
                    date = rest.substring(p + 2, rest.length() - 1);
                    rest = rest.substring(0, p);
                }
                // адрес
                int p = rest.lastIndexOf(",\"");
                String address = rest.substring(p + 2, rest.length() - 1);
                rest = rest.substring(0, p);
                // регион
                String region = "";
                if (rest.endsWith(",")) {
                    rest = rest.substring(0, rest.length() - 1); // региона нет
                } else {
                    p = rest.lastIndexOf(",\"");
                    region = rest.substring(p + 2, rest.length() - 1);
                    rest = rest.substring(0, p);
                }
                String name = rest;
                if (name.startsWith("\"") && name.endsWith("\"") && name.length() >= 2) {
                    name = name.substring(1, name.length() - 1);
                }

                try {
                    list.add(new SportObject(Integer.parseInt(number), name, region, address, date));
                } catch (NumberFormatException e) {
                    System.out.println("Неверный номер в строке: " + line);
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
        return list;
    }
}
