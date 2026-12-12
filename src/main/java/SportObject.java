public class SportObject {
    private int number;
    private String name;
    private String region;
    private String address;
    private String date;

    public SportObject(int number, String name, String region, String address, String date) {
        this.number = number;
        this.name = name;
        this.region = region;
        this.address = address;
        this.date = date;
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getAddress() {
        return address;
    }

    public String getDate() {
        return date;
    }
}
