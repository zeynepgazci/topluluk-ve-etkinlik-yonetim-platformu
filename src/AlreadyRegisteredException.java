/*
 * ÖZEL EXCEPTION SINIFI
 *
 * Bir öğrenci aynı etkinliğe ikinci kez kayıt olmaya çalıştığında fırlatılır.
 * Bu durumu genel bir hata yerine ayrı bir exception ile ifade ettik;
 * böylece catch bloğunda bu hatayı diğerlerinden ayırıp farklı mesaj gösterebiliyoruz.
 */
public class AlreadyRegisteredException extends Exception {

    // CONSTRUCTOR OVERLOADING (1. constructor): Hazır mesaj ile oluşturur.
    public AlreadyRegisteredException(String message) {
        super(message);
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Öğrenci ve etkinlik adından mesaj üretir.
    public AlreadyRegisteredException(String studentName, String eventTitle) {
        super(studentName + " zaten '" + eventTitle + "' etkinliğine kayıtlı! Aynı etkinliğe iki kez kayıt olunamaz.");
    }
}
