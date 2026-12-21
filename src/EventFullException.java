/*
 * ÖZEL EXCEPTION SINIFI
 *
 * Etkinliğin kontenjanı dolduğunda fırlatılır.
 * Exception sınıfından türetildiği için "checked exception"dır; yani bu hatayı fırlatabilecek
 * metotlar "throws" ile belirtmek, çağıranlar da try-catch ile yakalamak zorundadır.
 * Bu sayede kontenjan dolması durumunun gözden kaçması engellenir.
 */
public class EventFullException extends Exception {

    private int capacity;

    // CONSTRUCTOR OVERLOADING (1. constructor): Sadece mesaj ile hata oluşturur.
    public EventFullException(String message) {
        // super(message): Hata mesajını üst sınıf olan Exception'a iletiyoruz.
        // Böylece getMessage() çağrıldığında bu mesaj döner.
        super(message);
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Etkinlik adı ve kontenjandan otomatik mesaj üretir.
    public EventFullException(String eventTitle, int capacity) {
        super("'" + eventTitle + "' etkinliğinin kontenjanı dolu! (Kontenjan: " + capacity + ")");
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }
}
