import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/*
 * Event sınıfı bir topluluğun düzenlediği etkinliği temsil eder.
 * Etkinliğin adı, açıklaması, tarihi, yeri ve kontenjanı vardır.
 *
 * Bu sınıfın içinde EventDetails adında bir INNER CLASS (iç içe sınıf) bulunmaktadır.
 */
public class Event {

    // Tarihleri ekranda "gg.aa.yyyy" formatında göstermek için kullandığımız biçimlendirici.
    // static final: tüm etkinlikler aynı formatı kullanır ve değeri değişmez.
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static int nextId = 1;

    private int id;
    private String title;
    private String description;
    private LocalDate date;
    private String location;
    private int capacity;
    private boolean cancelled;
    private Community community;
    private ArrayList<EventRegistration> registrations;

    // Etkinliğe ait detay nesnesi. Bu nesne aşağıda tanımlanan inner class'tan oluşturulur.
    private EventDetails details;

    // CONSTRUCTOR OVERLOADING (1. constructor): Ek not verilmeden etkinlik oluşturur.
    // this(...) ile 2. constructor'ı çağırıyoruz, not kısmına varsayılan metin gönderiyoruz.
    public Event(String title, String description, LocalDate date, String location, int capacity,
                 Community community) {
        this(title, description, date, location, capacity, community, "Ek not bulunmuyor.");
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Ek not (ör: "Sertifika verilecektir") ile oluşturur.
    public Event(String title, String description, LocalDate date, String location, int capacity,
                 Community community, String note) {
        // Kontenjan 0 veya negatif olamaz. Hazır Java exception'ı olan IllegalArgumentException kullanıyoruz.
        // Böylece hatalı bir Event nesnesinin hiç oluşmasına izin vermiyoruz.
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kontenjan 0'dan büyük olmalıdır!");
        }
        this.id = nextId++;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.capacity = capacity;
        this.community = community;
        this.cancelled = false;
        this.registrations = new ArrayList<>();
        // INNER CLASS KULLANIMI: Inner class nesnesini dış sınıfın içinden oluşturuyoruz.
        // EventDetails, bu Event nesnesine bağlı olarak çalışır.
        this.details = new EventDetails(note);
        // Etkinliği ait olduğu topluluğun listesine ekliyoruz.
        community.addEvent(this);
    }

    /*
     * Bu metot öğrenciyi etkinliğe kaydeder.
     * Kayıt yapılmadan önce 3 kontrol yapılır:
     * 1) Etkinlik iptal edildiyse kayıt yapılamaz (InvalidOperationException).
     * 2) Aynı öğrenci aynı etkinliğe ikinci kez kayıt olamaz (AlreadyRegisteredException).
     * 3) Kontenjan dolduysa kayıt yapılamaz (EventFullException).
     * "throws" ile bu hataların çağıran metoda iletileceğini belirtiyoruz; try-catch Main sınıfında yapılır.
     */
    public EventRegistration registerStudent(Student student)
            throws EventFullException, AlreadyRegisteredException, InvalidOperationException {
        if (cancelled) {
            throw new InvalidOperationException("'" + title + "' etkinliği iptal edildiği için kayıt yapılamaz!");
        }
        // Bu kontrol aynı öğrencinin aynı etkinliğe tekrar kayıt olmasını engeller.
        if (isStudentRegistered(student)) {
            throw new AlreadyRegisteredException(student.getName(), title);
        }
        // Kontenjan kontrolü: kayıtlı kişi sayısı kontenjana ulaştıysa kayıt engellenir.
        if (isFull()) {
            throw new EventFullException(title, capacity);
        }
        EventRegistration registration = new EventRegistration(student, this);
        registrations.add(registration);
        // Kaydı öğrencinin listesine de ekliyoruz; böylece öğrenci "kayıtlarım" ekranında görebilir.
        student.addRegistration(registration);
        return registration;
    }

    // Öğrencinin bu etkinlikteki kaydını iptal eder.
    public void unregisterStudent(Student student) throws InvalidOperationException {
        EventRegistration registration = findRegistration(student);
        if (registration == null) {
            throw new InvalidOperationException("'" + title + "' etkinliğine kaydınız bulunmuyor!");
        }
        if (cancelled) {
            throw new InvalidOperationException("İptal edilmiş bir etkinliğin kaydı değiştirilemez!");
        }
        registrations.remove(registration);
        student.removeRegistration(registration);
    }

    // Öğrencinin bu etkinlikteki kayıt nesnesini bulur, yoksa null döndürür.
    // Sadece bu sınıf içinde kullanıldığı için PRIVATE yaptık (dışarıya gereksiz metot açmıyoruz).
    private EventRegistration findRegistration(Student student) {
        for (EventRegistration registration : registrations) {
            if (registration.getStudent() == student) {
                return registration;
            }
        }
        return null;
    }

    // Öğrencinin bu etkinliğe zaten kayıtlı olup olmadığını kontrol eder.
    public boolean isStudentRegistered(Student student) {
        return findRegistration(student) != null;
    }

    // Kontenjanın dolup dolmadığını kontrol eder.
    public boolean isFull() {
        return registrations.size() >= capacity;
    }

    // Etkinliği iptal eder. Zaten iptal edilmiş bir etkinlik tekrar iptal edilemez.
    public void cancel() throws InvalidOperationException {
        if (cancelled) {
            throw new InvalidOperationException("'" + title + "' etkinliği zaten iptal edilmiş!");
        }
        cancelled = true;
    }

    // Kontenjanı günceller. Yeni kontenjan mevcut kayıt sayısından az olamaz,
    // aksi halde kayıtlı öğrencilerin bir kısmı "fazlalık" durumuna düşerdi.
    public void updateCapacity(int newCapacity) throws InvalidOperationException {
        if (cancelled) {
            throw new InvalidOperationException("İptal edilmiş etkinliğin kontenjanı değiştirilemez!");
        }
        if (newCapacity < registrations.size()) {
            throw new InvalidOperationException("Yeni kontenjan (" + newCapacity
                    + ") mevcut kayıt sayısından (" + registrations.size() + ") az olamaz!");
        }
        this.capacity = newCapacity;
    }

    // Etkinliğe kayıtlı öğrencileri listeler (yönetici bu metodu kullanır).
    public void displayParticipants() {
        System.out.println("------ '" + title + "' KATILIMCILARI ------");
        if (registrations.isEmpty()) {
            System.out.println("Bu etkinliğe henüz kayıt olan yok.");
            return;
        }
        int order = 1;
        for (EventRegistration registration : registrations) {
            Student student = registration.getStudent();
            System.out.println(order + ") " + student.getName() + " | " + student.getStudentNumber()
                    + " | Kayıt tarihi: " + registration.getFormattedDate());
            order++;
        }
    }

    // GETTER metotları
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getFormattedDate() {
        return date.format(DATE_FORMAT);
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getRegisteredCount() {
        return registrations.size();
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public Community getCommunity() {
        return community;
    }

    // Inner class nesnesini dışarıya veren getter. Main sınıfı detay ekranında bunu kullanır.
    public EventDetails getDetails() {
        return details;
    }

    // OVERRIDING: toString() metodu, etkinliğin tek satırlık özetini verir.
    // Özet bilgiyi inner class'taki metotlardan alıyoruz.
    @Override
    public String toString() {
        return "[" + id + "] " + title + " | " + getFormattedDate() + " | " + location
                + " | " + community.getName() + " | " + details.getStatusText();
    }

    /*
     * NESTED CLASS (INNER CLASS) ÖRNEĞİ
     *
     * EventDetails, Event sınıfının İÇİNDE tanımlanmış bir inner class'tır.
     * "static" olmadığı için her EventDetails nesnesi bir Event nesnesine bağlıdır ve
     * dış sınıfın private alanlarına (title, capacity, registrations vb.) doğrudan erişebilir.
     *
     * Neden kullandık? Etkinliğin doluluk oranı, kalan kontenjan, durum metni ve ek not gibi
     * "detay/hesaplama" işlerini ayrı bir yerde toplayarak Event sınıfını daha düzenli tuttuk.
     * Bu detaylar Event olmadan anlamsız olduğu için ayrı bir dosya yerine Event'in içine koyduk.
     */
    public class EventDetails {

        // Etkinlik için ek not (örneğin "Sertifika verilecektir", "Bilgisayarınızı getirin").
        private String note;

        // Inner class'ın parametreli constructor'ı.
        public EventDetails(String note) {
            this.note = note;
        }

        // Kalan kontenjanı hesaplar. Dış sınıfın private alanlarına doğrudan erişiyoruz.
        public int getRemainingQuota() {
            return capacity - registrations.size();
        }

        // Doluluk oranını yüzde olarak hesaplar.
        // (double) dönüşümü yapmazsak tam sayı bölmesi olur ve sonuç hep 0 çıkar.
        public double getOccupancyRate() {
            return (double) registrations.size() / capacity * 100;
        }

        // Etkinliğin durumunu metin olarak döndürür.
        public String getStatusText() {
            if (cancelled) {
                return "İPTAL EDİLDİ";
            } else if (isFull()) {
                return "KONTENJAN DOLU";
            } else {
                return "Aktif (" + getRemainingQuota() + " yer kaldı)";
            }
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }

        // Etkinliğin tüm detaylarını ekrana yazdırır.
        // Event.this.title ifadesi dış sınıfın alanına erişimi açıkça göstermek için yazılmıştır.
        public void printFullDetails() {
            System.out.println("========== ETKİNLİK DETAYI ==========");
            System.out.println("ID         : " + id);
            System.out.println("Etkinlik   : " + Event.this.title);
            System.out.println("Açıklama   : " + description);
            System.out.println("Topluluk   : " + community.getName());
            System.out.println("Tarih      : " + getFormattedDate());
            System.out.println("Yer        : " + location);
            System.out.println("Kontenjan  : " + registrations.size() + " / " + capacity);
            System.out.printf("Doluluk    : %%%.1f%n", getOccupancyRate());
            System.out.println("Durum      : " + getStatusText());
            System.out.println("Not        : " + note);
            System.out.println("=====================================");
        }
    }
}
