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
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                int comma = line.indexOf(",");
                if (comma == -1) {
                    continue;
                }
                String number = line.substring(0, comma);
                String rest = line.substring(comma + 1);
                if (rest.length() < 2) {
                    continue;
                }
                rest = rest.substring(1, rest.length() - 1);
                String[] parts = rest.split("\",\"");
                // если частей не 4, строка повреждена - пропускаем
                if (parts.length != 4) {
                    continue;
                }
                try {
                    list.add(new SportObject(Integer.parseInt(number), parts[0], parts[1], parts[2], parts[3]));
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
