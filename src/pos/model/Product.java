package pos.model;

public class Product {
    private int id;
    private String name;
    private double price;
    private int quantityInStock;
    private String imagePath;

    public Product(int id, String name, double price, int quantityInStock, String imagePath) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantityInStock = quantityInStock;
        this.imagePath = imagePath;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantityInStock() { return quantityInStock; }
    public String getImagePath() { return imagePath; }
}