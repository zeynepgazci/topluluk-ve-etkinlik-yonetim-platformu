import java.time.LocalDate;

/*
 * EventRegistration sınıfı bir öğrencinin bir etkinliğe yaptığı kaydı temsil eder.
 * Öğrenci ile etkinlik arasında bir "bağlantı" görevi görür.
 * Kaydın hangi öğrenciye, hangi etkinliğe ait olduğunu ve ne zaman yapıldığını tutar.
 */
public class EventRegistration {

    private static int nextId = 1;

    private int id;
    private Student student;
    private Event event;
    private LocalDate registrationDate;

    // CONSTRUCTOR OVERLOADING (1. constructor): Kayıt tarihi verilmezse bugünün tarihi kullanılır.
    // Normal kullanımda (öğrenci menüden kayıt olduğunda) bu constructor çalışır.
    public EventRegistration(Student student, Event event) {
        this(student, event, LocalDate.now());
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Kayıt tarihi dışarıdan verilebilir.
    // Örneğin geçmiş tarihli bir kaydı sisteme aktarmak gerekirse kullanılabilir.
    public EventRegistration(Student student, Event event, LocalDate registrationDate) {
        this.id = nextId++;
        this.student = student;
        this.event = event;
        this.registrationDate = registrationDate;
    }

    // Kaydın aktif olup olmadığını döndürür. Etkinlik iptal edildiyse kayıt da geçersiz sayılır.
    public boolean isActive() {
        return !event.isCancelled();
    }

    // GETTER metotları
    public int getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Event getEvent() {
        return event;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public String getFormattedDate() {
        return registrationDate.format(Event.DATE_FORMAT);
    }

    // OVERRIDING: Kaydın okunabilir bir özetini döndürür.
    @Override
    public String toString() {
        String status = isActive() ? "Aktif" : "ETKİNLİK İPTAL EDİLDİ";
        return "Kayıt #" + id + " | Etkinlik [" + event.getId() + "] " + event.getTitle()
                + " | Etkinlik tarihi: " + event.getFormattedDate()
                + " | Yer: " + event.getLocation()
                + " | Kayıt tarihi: " + getFormattedDate()
                + " | Durum: " + status;
    }
}
