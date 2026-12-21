import java.time.LocalDate;
import java.util.ArrayList;

/*
 * Platform sınıfı sistemin "merkezi"dir.
 * Tüm kullanıcıları, toplulukları ve etkinlikleri ArrayList'lerde tutar ve
 * kayıt olma, giriş yapma, topluluğa katılma, etkinlik oluşturma, arama gibi
 * ana işlemleri yönetir. Main sınıfı menüden gelen istekleri bu sınıfa iletir.
 */
public class Platform {

    private String platformName;

    // Verileri tutmak için ArrayList kullanıyoruz (veritabanı yerine).
    // POLYMORPHISM: users listesi User tipinde ama içinde hem Student hem CommunityManager nesneleri durabilir.
    private ArrayList<User> users;
    private ArrayList<Community> communities;
    private ArrayList<Event> events;

    // Parametreli constructor: Platform adı ile oluşturulur, listeler boş başlatılır.
    public Platform(String platformName) {
        this.platformName = platformName;
        this.users = new ArrayList<>();
        this.communities = new ArrayList<>();
        this.events = new ArrayList<>();
    }

    // ===================== KULLANICI İŞLEMLERİ =====================

    // METHOD OVERLOADING (1. versiyon): Bölüm bilgisi olmadan öğrenci kaydı.
    public Student registerStudent(String name, String email, String password, String studentNumber)
            throws InvalidOperationException {
        return registerStudent(name, email, password, studentNumber, "Belirtilmedi");
    }

    // METHOD OVERLOADING (2. versiyon): Aynı metot adı, bir parametre daha fazla (bölüm).
    // Kayıt sırasında e-posta formatı, şifre uzunluğu ve e-posta tekrarını kontrol ediyoruz.
    public Student registerStudent(String name, String email, String password, String studentNumber,
                                   String department) throws InvalidOperationException {
        if (!email.contains("@") || !email.contains(".")) {
            throw new InvalidOperationException("Geçersiz e-posta adresi!");
        }
        if (password.length() < 4) {
            throw new InvalidOperationException("Şifre en az 4 karakter olmalıdır!");
        }
        if (isEmailTaken(email)) {
            throw new InvalidOperationException("Bu e-posta adresi ile zaten kayıt olunmuş!");
        }
        if (isStudentNumberTaken(studentNumber)) {
            throw new InvalidOperationException("Bu öğrenci numarası ile zaten kayıt olunmuş!");
        }
        Student student = new Student(name, email, password, studentNumber, department);
        users.add(student);
        return student;
    }

    // Sisteme yönetici ekler (örnek verilerde kullanılır).
    public void addManager(CommunityManager manager) {
        users.add(manager);
    }

    // E-posta adresinin daha önce kullanılıp kullanılmadığını kontrol eder.
    // Sadece bu sınıfın içinde kullanıldığı için PRIVATE tanımlandı.
    private boolean isEmailTaken(String email) {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    // Öğrenci numarasının daha önce kullanılıp kullanılmadığını kontrol eder.
    private boolean isStudentNumberTaken(String studentNumber) {
        for (User user : users) {
            // instanceof ile kullanıcının öğrenci olup olmadığını kontrol edip, sonra cast ediyoruz.
            if (user instanceof Student && ((Student) user).getStudentNumber().equals(studentNumber)) {
                return true;
            }
        }
        return false;
    }

    // E-posta ile kullanıcı arar. Bulamazsa UserNotFoundException fırlatır.
    public User findUserByEmail(String email) throws UserNotFoundException {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        throw new UserNotFoundException(email);
    }

    // Giriş işlemi: önce kullanıcı bulunur, sonra şifre kontrol edilir.
    // Kullanıcı yoksa UserNotFoundException, şifre yanlışsa InvalidOperationException fırlatılır.
    public User login(String email, String password) throws UserNotFoundException, InvalidOperationException {
        User user = findUserByEmail(email);
        if (!user.checkPassword(password)) {
            throw new InvalidOperationException("Şifre hatalı!");
        }
        return user;
    }

    // ===================== TOPLULUK İŞLEMLERİ =====================

    // Yeni topluluk oluşturur ve listeye ekler.
    public Community createCommunity(String name, String description, String category, CommunityManager manager) {
        Community community = new Community(name, description, category, manager);
        communities.add(community);
        return community;
    }

    // Tüm toplulukları listeler.
    public void listCommunities() {
        System.out.println("========== TOPLULUKLAR ==========");
        if (communities.isEmpty()) {
            System.out.println("Sistemde kayıtlı topluluk yok.");
            return;
        }
        for (Community community : communities) {
            System.out.println(community);
        }
    }

    // Id'ye göre topluluk bulur. Bulamazsa hatalı işlem olarak exception fırlatır.
    public Community findCommunityById(int communityId) throws InvalidOperationException {
        for (Community community : communities) {
            if (community.getId() == communityId) {
                return community;
            }
        }
        throw new InvalidOperationException(communityId + " numaralı topluluk bulunamadı!");
    }

    // Öğrenciyi topluluğa katar. Asıl kontrol Community.addMember içinde yapılır.
    public void joinCommunity(Student student, int communityId) throws InvalidOperationException {
        Community community = findCommunityById(communityId);
        community.addMember(student);
    }

    // Öğrenciyi topluluktan çıkarır.
    public void leaveCommunity(Student student, int communityId) throws InvalidOperationException {
        Community community = findCommunityById(communityId);
        community.removeMember(student);
    }

    // METHOD OVERLOADING (1. versiyon): Sadece anahtar kelimeye göre topluluk arar.
    // Arama hem ada hem açıklamaya bakar ve büyük/küçük harf duyarsızdır.
    public ArrayList<Community> searchCommunities(String keyword) {
        ArrayList<Community> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        for (Community community : communities) {
            if (community.getName().toLowerCase().contains(lowerKeyword)
                    || community.getDescription().toLowerCase().contains(lowerKeyword)) {
                results.add(community);
            }
        }
        return results;
    }

    // METHOD OVERLOADING (2. versiyon): Anahtar kelimeye EK OLARAK kategoriye göre de filtreler.
    // Önce 1. versiyonu çağırıp sonucu kategoriye göre daraltıyoruz (kod tekrarı yok).
    public ArrayList<Community> searchCommunities(String keyword, String category) {
        ArrayList<Community> results = new ArrayList<>();
        for (Community community : searchCommunities(keyword)) {
            if (community.getCategory().equalsIgnoreCase(category)) {
                results.add(community);
            }
        }
        return results;
    }

    // ===================== ETKİNLİK İŞLEMLERİ =====================

    // METHOD OVERLOADING (1. versiyon): Ek not olmadan etkinlik oluşturur.
    public Event createEvent(CommunityManager manager, String title, String description, LocalDate date,
                             String location, int capacity) throws InvalidOperationException {
        return createEvent(manager, title, description, date, location, capacity, "Ek not bulunmuyor.");
    }

    // METHOD OVERLOADING (2. versiyon): Ek not parametresi ile etkinlik oluşturur.
    // Yönetici sadece kendi topluluğu adına etkinlik oluşturabilir.
    public Event createEvent(CommunityManager manager, String title, String description, LocalDate date,
                             String location, int capacity, String note) throws InvalidOperationException {
        if (!manager.hasCommunity()) {
            throw new InvalidOperationException("Yönettiğiniz bir topluluk olmadığı için etkinlik oluşturamazsınız!");
        }
        // Geçmiş tarihli etkinlik oluşturulmasını engelliyoruz.
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidOperationException("Geçmiş bir tarihe etkinlik oluşturulamaz!");
        }
        if (capacity <= 0) {
            throw new InvalidOperationException("Kontenjan 0'dan büyük olmalıdır!");
        }
        Event event = new Event(title, description, date, location, capacity, manager.getManagedCommunity(), note);
        events.add(event);
        return event;
    }

    // Id'ye göre etkinlik bulur.
    public Event findEventById(int eventId) throws InvalidOperationException {
        for (Event event : events) {
            if (event.getId() == eventId) {
                return event;
            }
        }
        throw new InvalidOperationException(eventId + " numaralı etkinlik bulunamadı!");
    }

    // Tüm etkinlikleri (iptal edilenler dahil) listeler.
    public void listAllEvents() {
        System.out.println("========== TÜM ETKİNLİKLER ==========");
        if (events.isEmpty()) {
            System.out.println("Sistemde etkinlik yok.");
            return;
        }
        for (Event event : events) {
            System.out.println(event);
        }
    }

    // Sadece iptal edilmemiş etkinlikleri listeler (öğrencilerin göreceği liste).
    public void listActiveEvents() {
        System.out.println("========== AKTİF ETKİNLİKLER ==========");
        int count = 0;
        for (Event event : events) {
            if (!event.isCancelled()) {
                System.out.println(event);
                count++;
            }
        }
        if (count == 0) {
            System.out.println("Şu anda aktif etkinlik bulunmuyor.");
        }
    }

    // Öğrenciyi etkinliğe kaydeder. Hatalar Event.registerStudent içinde fırlatılır,
    // burada yakalamıyoruz; "throws" ile Main sınıfına iletiyoruz ki kullanıcıya mesaj gösterilsin.
    public EventRegistration registerToEvent(Student student, int eventId)
            throws EventFullException, AlreadyRegisteredException, InvalidOperationException {
        Event event = findEventById(eventId);
        return event.registerStudent(student);
    }

    // Öğrencinin etkinlik kaydını iptal eder.
    public void cancelRegistration(Student student, int eventId) throws InvalidOperationException {
        Event event = findEventById(eventId);
        event.unregisterStudent(student);
    }

    // Yöneticinin etkinliği yönetme yetkisini kontrol eden yardımcı metot.
    // Birden fazla metotta (iptal, kontenjan güncelleme, katılımcı görüntüleme) aynı kontrol
    // gerektiği için tek bir private metotta topladık.
    private Event getManagedEvent(CommunityManager manager, int eventId) throws InvalidOperationException {
        Event event = findEventById(eventId);
        if (!manager.canManage(event)) {
            throw new InvalidOperationException("Bu etkinlik sizin topluluğunuza ait değil, yönetme yetkiniz yok!");
        }
        return event;
    }

    // Yönetici kendi topluluğunun etkinliğini iptal eder.
    public void cancelEvent(CommunityManager manager, int eventId) throws InvalidOperationException {
        Event event = getManagedEvent(manager, eventId);
        event.cancel();
    }

    // Yönetici kendi topluluğunun etkinliğinin kontenjanını günceller.
    public void updateEventCapacity(CommunityManager manager, int eventId, int newCapacity)
            throws InvalidOperationException {
        Event event = getManagedEvent(manager, eventId);
        event.updateCapacity(newCapacity);
    }

    // Yönetici kendi etkinliğinin katılımcılarını görüntüler.
    public void showEventParticipants(CommunityManager manager, int eventId) throws InvalidOperationException {
        Event event = getManagedEvent(manager, eventId);
        event.displayParticipants();
    }

    // METHOD OVERLOADING (1. versiyon): Anahtar kelimeye göre tüm etkinliklerde arar.
    public ArrayList<Event> searchEvents(String keyword) {
        return searchEvents(keyword, false);
    }

    // METHOD OVERLOADING (2. versiyon): onlyActive true ise iptal edilen etkinlikleri sonuçlara katmaz.
    // Arama etkinlik adı, açıklaması ve yerinde yapılır.
    public ArrayList<Event> searchEvents(String keyword, boolean onlyActive) {
        ArrayList<Event> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        for (Event event : events) {
            if (onlyActive && event.isCancelled()) {
                continue;
            }
            if (event.getTitle().toLowerCase().contains(lowerKeyword)
                    || event.getDescription().toLowerCase().contains(lowerKeyword)
                    || event.getLocation().toLowerCase().contains(lowerKeyword)) {
                results.add(event);
            }
        }
        return results;
    }

    // ===================== ÖRNEK VERİLER =====================

    /*
     * Program açıldığında sistemin boş olmaması ve sunumda hızlı demo yapabilmek için
     * örnek yönetici, topluluk, öğrenci ve etkinlik verilerini yükler.
     * Etkinlik tarihlerini LocalDate.now().plusDays(...) ile veriyoruz;
     * böylece program hangi gün çalıştırılırsa çalıştırılsın etkinlikler ileri tarihte olur.
     */
    public void loadSampleData() {
        try {
            // Topluluk yöneticileri (CommunityManager)
            CommunityManager manager1 = new CommunityManager("Mehmet Yılmaz", "mehmet@mcbu.edu.tr", "1234");
            CommunityManager manager2 = new CommunityManager("Zeynep Kaya", "zeynep@mcbu.edu.tr", "1234", "Başkan Yardımcısı");
            CommunityManager manager3 = new CommunityManager("Can Demir", "can@mcbu.edu.tr", "1234");
            addManager(manager1);
            addManager(manager2);
            addManager(manager3);

            // Topluluklar (her biri bir yöneticiye bağlı)
            createCommunity("Yazılım Topluluğu", "Kodlama, yazılım ve teknoloji etkinlikleri düzenler.", "Teknoloji", manager1);
            createCommunity("Müzik Topluluğu", "Konserler ve müzik atölyeleri düzenler.", "Sanat", manager2);
            createCommunity("Doğa Sporları Topluluğu", "Doğa yürüyüşü ve kamp etkinlikleri düzenler.", "Spor", manager3);

            // Öğrenciler (overloading: biri bölümsüz, diğerleri bölümlü kayıt)
            Student ali = registerStudent("Ali Çelik", "ali@ogr.mcbu.edu.tr", "1234", "220316001", "Yazılım Mühendisliği");
            Student ayse = registerStudent("Ayşe Şahin", "ayse@ogr.mcbu.edu.tr", "1234", "220316002", "Yazılım Mühendisliği");
            Student emre = registerStudent("Emre Aydın", "emre@ogr.mcbu.edu.tr", "1234", "220316003");

            // Topluluk üyelikleri
            joinCommunity(ali, 1);
            joinCommunity(emre, 1);
            joinCommunity(ayse, 2);

            // Etkinlikler
            createEvent(manager1, "Java ile OOP Atölyesi", "Nesneye yönelik programlamaya giriş atölyesi.",
                    LocalDate.now().plusDays(7), "Mühendislik Fakültesi Lab-1", 30, "Bilgisayarınızı getirmeyi unutmayın.");
            // Bu etkinliğin kontenjanı bilerek 2 yapıldı: demo sırasında "kontenjan dolu" hatasını göstermek için.
            Event hackathon = createEvent(manager1, "Mini Hackathon", "24 saatlik takım halinde yazılım yarışması.",
                    LocalDate.now().plusDays(14), "Kütüphane Konferans Salonu", 2);
            createEvent(manager2, "Akustik Müzik Gecesi", "Öğrencilerden akustik performanslar.",
                    LocalDate.now().plusDays(10), "Kültür Merkezi", 50, "Giriş ücretsizdir.");
            createEvent(manager3, "Spil Dağı Yürüyüşü", "Spil Dağı Milli Parkı'nda doğa yürüyüşü.",
                    LocalDate.now().plusDays(20), "Spil Dağı Milli Parkı", 20, "Rahat ayakkabı giyiniz.");

            // Hackathon'a 2 öğrenci kaydı yapılıyor, böylece kontenjanı doluyor.
            hackathon.registerStudent(ali);
            hackathon.registerStudent(emre);
        } catch (Exception e) {
            // Örnek veriler sabit olduğu için normalde buraya düşülmez.
            // Yine de beklenmeyen bir hata olursa programın çökmemesi için yakalıyoruz.
            System.out.println("Örnek veriler yüklenirken hata oluştu: " + e.getMessage());
        }
    }

    // GETTER metotları
    public String getPlatformName() {
        return platformName;
    }

    public int getUserCount() {
        return users.size();
    }

    public int getCommunityCount() {
        return communities.size();
    }

    public int getEventCount() {
        return events.size();
    }
}
