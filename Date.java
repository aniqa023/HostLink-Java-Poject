package hostlink;

import java.io.Serializable;
import java.text.SimpleDateFormat;

public class Date implements Serializable {
    private static final long serialVersionUID = 1L;
    private long timeInMillis;

    public Date(java.util.Date date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        timeInMillis = date.getTime();
    }

    public java.util.Date toUtilDate() {
        return new java.util.Date(timeInMillis);
    }

    public String toString() {
        return new SimpleDateFormat("dd-MM-yyyy").format(toUtilDate());
    }
}