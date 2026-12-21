import java.util.ArrayList;

/*
 * Community sınıfı üniversitedeki bir öğrenci topluluğunu temsil eder.
 * Topluluğun bir yöneticisi, üyeleri ve düzenlediği etkinlikler vardır.
 *
 * İlişkiler:
 * - Bir topluluğun bir yöneticisi (CommunityManager) vardır.
 * - Bir topluluğun birden fazla üyesi (Student) olabilir.
 * - Bir topluluğun birden fazla etkinliği (Event) olabilir.
 */
public class Community {

    // Her topluluğa otomatik ve benzersiz id vermek için static sayaç.
    private static int nextId = 1;

    private int id;
    private String name;
    private String description;
    private String category;
    private CommunityManager manager;
    private ArrayList<Student> members;
    private ArrayList<Event> events;

    // CONSTRUCTOR OVERLOADING (1. constructor): Kategori verilmezse "Genel" kategorisi atanır.
    public Community(String name, String description, CommunityManager manager) {
        this(name, description, "Genel", manager);
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Tüm bilgilerle topluluk oluşturur.
    public Community(String name, String description, String category, CommunityManager manager) {
        this.id = nextId++;
        this.name = name;
        this.description = description;
        this.category = category;
        this.manager = manager;
        this.members = new ArrayList<>();
        this.events = new ArrayList<>();
        // Yönetici ile topluluk arasındaki bağlantıyı iki yönlü kuruyoruz.
        // Böylece yönetici nesnesinden de hangi topluluğu yönettiğine ulaşabiliyoruz.
        if (manager != null) {
            manager.setManagedCommunity(this);
        }
    }

    // Öğrenciyi topluluğa üye yapar.
    // Aynı öğrencinin iki kez üye olmasını engellemek için önce kontrol yapıyoruz.
    // Hatalı işlemde kendi yazdığımız InvalidOperationException fırlatılır.
    public void addMember(Student student) throws InvalidOperationException {
        if (isMember(student)) {
            throw new InvalidOperationException("Zaten '" + name + "' topluluğunun üyesisiniz!");
        }
        members.add(student);
        // Öğrencinin kendi listesini de güncelliyoruz ki iki taraf tutarlı kalsın.
        student.addCommunity(this);
    }

    // Öğrenciyi topluluktan çıkarır. Üye olmayan biri ayrılamaz.
    public void removeMember(Student student) throws InvalidOperationException {
        if (!isMember(student)) {
            throw new InvalidOperationException("'" + name + "' topluluğunun üyesi olmadığınız için ayrılamazsınız!");
        }
        members.remove(student);
        student.removeCommunity(this);
    }

    // Öğrencinin bu topluluğun üyesi olup olmadığını kontrol eder.
    public boolean isMember(Student student) {
        return members.contains(student);
    }

    // Topluluğa yeni bir etkinlik ekler. Event nesnesi oluşturulurken bu metot çağrılır.
    public void addEvent(Event event) {
        if (!events.contains(event)) {
            events.add(event);
        }
    }

    // İptal edilmemiş etkinlikleri döndürür.
    public ArrayList<Event> getActiveEvents() {
        ArrayList<Event> activeEvents = new ArrayList<>();
        for (Event event : events) {
            if (!event.isCancelled()) {
                activeEvents.add(event);
            }
        }
        return activeEvents;
    }

    // Topluluğun üyelerini listeler.
    public void displayMembers() {
        System.out.println("------ " + name + " ÜYELERİ (" + members.size() + ") ------");
        if (members.isEmpty()) {
            System.out.println("Bu topluluğun henüz üyesi yok.");
            return;
        }
        for (Student student : members) {
            System.out.println("- " + student.getName() + " | " + student.getStudentNumber()
                    + " | " + student.getDepartment());
        }
    }

    // Topluluğun tüm etkinliklerini (iptal edilenler dahil) listeler.
    public void displayEvents() {
        System.out.println("------ " + name + " ETKİNLİKLERİ ------");
        if (events.isEmpty()) {
            System.out.println("Bu topluluğun henüz etkinliği yok.");
            return;
        }
        for (Event event : events) {
            System.out.println(event);
        }
    }

    // Topluluğun detaylı bilgisini gösterir.
    public void displayDetails() {
        System.out.println("------ TOPLULUK BİLGİSİ ------");
        System.out.println("ID         : " + id);
        System.out.println("Ad         : " + name);
        System.out.println("Kategori   : " + category);
        System.out.println("Açıklama   : " + description);
        System.out.println("Yönetici   : " + (manager != null ? manager.getName() : "Yok"));
        System.out.println("Üye sayısı : " + members.size());
        System.out.println("Aktif etkinlik sayısı: " + getActiveEvents().size());
    }

    // GETTER metotları
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public CommunityManager getManager() {
        return manager;
    }

    public int getMemberCount() {
        return members.size();
    }

    // Listenin kopyasını döndürerek dışarıdan değiştirilmesini engelliyoruz.
    public ArrayList<Event> getEvents() {
        return new ArrayList<>(events);
    }

    // OVERRIDING: Object sınıfının toString() metodunu eziyoruz.
    @Override
    public String toString() {
        return "[" + id + "] " + name + " | Kategori: " + category + " | Üye: " + members.size()
                + " | Yönetici: " + (manager != null ? manager.getName() : "Yok");
    }
}
