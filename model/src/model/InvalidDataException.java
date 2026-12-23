package model;

/** חריגה מותאמת אישית: נזרקת כאשר מתקבל נתון לא תקין. */
public class InvalidDataException extends RuntimeException {
    public InvalidDataException(String message) {
        super(message);
    }
}
