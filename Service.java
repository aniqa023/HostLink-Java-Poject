package hostlink;

import java.io.Serializable;

public class Service implements Serializable {
    private static final long serialVersionUID = 1L;
    private String serviceName;
    private double price;

    public Service(String serviceName, double price) {
        this.serviceName = serviceName;
        this.price = price;
    }

    public String getServiceName() { return serviceName; }
    public double getPrice() { return price; }

    public String toString() {
        return serviceName + " - BDT " + String.format("%.2f", price);
    }
}