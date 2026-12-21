import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

/*
 * Main sınıfı programın başlangıç noktasıdır.
 * Konsol tabanlı menü sistemini çalıştırır, kullanıcıdan veri alır ve
 * işlemleri Platform sınıfına iletir. Hatalar burada try-catch ile yakalanıp
 * kullanıcıya anlaşılır mesajlar olarak gösterilir.
 */
public class Main {

    // Scanner ve Platform tüm menü metotlarında kullanıldığı için static alan olarak tanımlandı.
    private static Scanner scanner = new Scanner(System.in);
    private static Platform platform = new Platform("MCBÜ Topluluk ve Etkinlik Platformu");

    // Main sınıfından nesne oluşturmayacağız ama "her sınıfta constructor" şartı gereği
    // private constructor ekledik. Private olduğu için dışarıdan new Main() yapılamaz.
    private Main() {
    }

    public static void main(String[] args) {
        platform.loadSampleData();
        System.out.println("*******************************************************");
        System.out.println("  " + platform.getPlatformName());
        System.out.println("  Kullanıcı: " + platform.getUserCount() + " | Topluluk: "
                + platform.getCommunityCount() + " | Etkinlik: " + platform.getEventCount());
        System.out.println("*******************************************************");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("========== ANA MENÜ ==========");
            System.out.println("1) Öğrenci kaydı oluştur");
            System.out.println("2) Giriş yap");
            System.out.println("3) Toplulukları listele");
            System.out.println("4) Aktif etkinlikleri listele");
            System.out.println("5) Arama yap");
            System.out.println("0) Çıkış");
            int choice = readInt("Seçiminiz: ");

            switch (choice) {
                case 1:
                    registerMenu();
                    break;
                case 2:
                    loginMenu();
                    break;
                case 3:
                    platform.listCommunities();
                    break;
                case 4:
                    platform.listActiveEvents();
                    break;
                case 5:
                    searchMenu();
                    break;
                case 0:
                    running = false;
                    System.out.println("Programdan çıkılıyor. İyi günler!");
                    break;
                default:
                    System.out.println("Geçersiz seçim, tekrar deneyin.");
            }
        }
        scanner.close();
    }

    // ===================== YARDIMCI GİRİŞ METOTLARI =====================

    // Kullanıcıdan güvenli şekilde sayı okur.
    // Kullanıcı harf girerse Integer.parseInt NumberFormatException fırlatır;
    // bu hatayı try-catch ile yakalayıp programın çökmesini engelliyor ve tekrar soruyoruz.
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Hata: Lütfen geçerli bir sayı giriniz!");
            }
        }
    }

    // Boş bırakılmayan bir metin okur.
    private static String readText(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Hata: Bu alan boş bırakılamaz!");
        }
    }

    // "gg.aa.yyyy" formatında tarih okur.
    // Yanlış formatta girilirse Java'nın hazır DateTimeParseException hatası try-catch ile yakalanır.
    private static LocalDate readDate(String message) {
        while (true) {
            String input = readText(message);
            try {
                return LocalDate.parse(input, Event.DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Hata: Tarih gg.aa.yyyy formatında olmalıdır! (Örnek: 25.12.2026)");
            }
        }
    }

    // ===================== KAYIT VE GİRİŞ =====================

    private static void registerMenu() {
        System.out.println("------ ÖĞRENCİ KAYDI ------");
        String name = readText("Ad Soyad: ");
        String email = readText("E-posta: ");
        String password = readText("Şifre (en az 4 karakter): ");
        String studentNumber = readText("Öğrenci numarası: ");
        System.out.print("Bölüm (boş bırakabilirsiniz): ");
        String department = scanner.nextLine().trim();

        // try-catch: Kayıt sırasında e-posta tekrarı, kısa şifre gibi hatalar InvalidOperationException ile gelir.
        try {
            Student student;
            // Bölüm girilip girilmemesine göre OVERLOAD edilmiş iki farklı metottan birini çağırıyoruz.
            if (department.isEmpty()) {
                student = platform.registerStudent(name, email, password, studentNumber);
            } else {
                student = platform.registerStudent(name, email, password, studentNumber, department);
            }
            System.out.println("Kayıt başarılı! Hoş geldin " + student.getName() + ". Artık giriş yapabilirsin.");
        } catch (InvalidOperationException e) {
            System.out.println("Kayıt başarısız: " + e.getMessage());
        }
    }

    private static void loginMenu() {
        System.out.println("------ GİRİŞ ------");
        String email = readText("E-posta: ");
        String password = readText("Şifre: ");

        // Birden fazla catch bloğu: Her hata türü için farklı mesaj gösterebiliyoruz.
        try {
            User user = platform.login(email, password);
            System.out.println("Giriş başarılı! Hoş geldin " + user.getName() + " (" + user.getRole() + ")");

            // POLYMORPHISM: login metodu User döndürür, ama gerçek nesne Student veya CommunityManager'dır.
            // instanceof ile gerçek türü kontrol edip ilgili menüyü açıyoruz.
            if (user instanceof Student) {
                studentMenu((Student) user);
            } else if (user instanceof CommunityManager) {
                managerMenu((CommunityManager) user);
            }
        } catch (UserNotFoundException e) {
            System.out.println("Giriş başarısız: " + e.getMessage());
        } catch (InvalidOperationException e) {
            System.out.println("Giriş başarısız: " + e.getMessage());
        }
    }

    // ===================== ÖĞRENCİ MENÜSÜ =====================

    private static void studentMenu(Student student) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("========== ÖĞRENCİ MENÜSÜ (" + student.getName() + ") ==========");
            System.out.println("1) Profilimi görüntüle");
            System.out.println("2) Toplulukları listele");
            System.out.println("3) Topluluk detayını görüntüle");
            System.out.println("4) Topluluğa katıl");
            System.out.println("5) Topluluktan ayrıl");
            System.out.println("6) Üye olduğum topluluklar");
            System.out.println("7) Aktif etkinlikleri görüntüle");
            System.out.println("8) Etkinlik detayını görüntüle");
            System.out.println("9) Etkinliğe kayıt ol");
            System.out.println("10) Kayıtlı olduğum etkinlikler");
            System.out.println("11) Etkinlik kaydımı iptal et");
            System.out.println("12) Arama yap");
            System.out.println("13) Şifre değiştir");
            System.out.println("0) Çıkış yap");
            int choice = readInt("Seçiminiz: ");

            // Her işlem kendi try-catch bloğu içinde olduğu için bir hata olsa bile
            // program kapanmaz, kullanıcı menüye geri döner.
            try {
                switch (choice) {
                    case 1:
                        // POLYMORPHISM: displayInfo() Student sınıfındaki override edilmiş hali ile çalışır.
                        student.displayInfo();
                        break;
                    case 2:
                        platform.listCommunities();
                        break;
                    case 3:
                        platform.findCommunityById(readInt("Topluluk ID: ")).displayDetails();
                        break;
                    case 4:
                        platform.listCommunities();
                        platform.joinCommunity(student, readInt("Katılmak istediğiniz topluluk ID: "));
                        System.out.println("Topluluğa başarıyla katıldınız.");
                        break;
                    case 5:
                        student.displayJoinedCommunities();
                        platform.leaveCommunity(student, readInt("Ayrılmak istediğiniz topluluk ID: "));
                        System.out.println("Topluluktan ayrıldınız.");
                        break;
                    case 6:
                        student.displayJoinedCommunities();
                        break;
                    case 7:
                        platform.listActiveEvents();
                        break;
                    case 8:
                        // INNER CLASS KULLANIMI: Etkinliğin detaylarını EventDetails nesnesi üzerinden yazdırıyoruz.
                        Event event = platform.findEventById(readInt("Etkinlik ID: "));
                        event.getDetails().printFullDetails();
                        break;
                    case 9:
                        registerToEventMenu(student);
                        break;
                    case 10:
                        // OVERLOADING: Kullanıcının tercihine göre parametreli veya parametresiz metot çağrılıyor.
                        int listChoice = readInt("1) Tüm kayıtlar  2) Sadece aktif kayıtlar : ");
                        if (listChoice == 2) {
                            student.displayRegistrations(true);
                        } else {
                            student.displayRegistrations();
                        }
                        break;
                    case 11:
                        student.displayRegistrations(true);
                        platform.cancelRegistration(student, readInt("Kaydını iptal etmek istediğiniz etkinlik ID: "));
                        System.out.println("Etkinlik kaydınız iptal edildi.");
                        break;
                    case 12:
                        searchMenu();
                        break;
                    case 13:
                        changePasswordMenu(student);
                        break;
                    case 0:
                        loggedIn = false;
                        System.out.println("Çıkış yapıldı.");
                        break;
                    default:
                        System.out.println("Geçersiz seçim!");
                }
            } catch (InvalidOperationException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
    }

    // Etkinliğe kayıt işlemi. Burada 3 farklı exception'ı ayrı ayrı yakalıyoruz.
    private static void registerToEventMenu(Student student) {
        platform.listActiveEvents();
        int eventId = readInt("Kayıt olmak istediğiniz etkinlik ID: ");
        try {
            EventRegistration registration = platform.registerToEvent(student, eventId);
            System.out.println("Kayıt başarılı! Kayıt numaranız: " + registration.getId());
            // INNER CLASS KULLANIMI: Kayıttan sonra kalan kontenjanı EventDetails üzerinden gösteriyoruz.
            System.out.println("Kalan kontenjan: " + registration.getEvent().getDetails().getRemainingQuota());
        } catch (EventFullException e) {
            // Burada try-catch kullanarak kontenjan dolu hatasını yakalıyoruz.
            System.out.println("Kayıt yapılamadı: " + e.getMessage());
        } catch (AlreadyRegisteredException e) {
            // Aynı etkinliğe ikinci kez kayıt olma hatası burada yakalanır.
            System.out.println("Kayıt yapılamadı: " + e.getMessage());
        } catch (InvalidOperationException e) {
            // Etkinlik bulunamadı veya iptal edilmiş gibi durumlar.
            System.out.println("Kayıt yapılamadı: " + e.getMessage());
        }
    }

    private static void changePasswordMenu(User user) {
        String oldPassword = readText("Eski şifre: ");
        String newPassword = readText("Yeni şifre: ");
        try {
            user.changePassword(oldPassword, newPassword);
            System.out.println("Şifreniz başarıyla değiştirildi.");
        } catch (InvalidOperationException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // ===================== YÖNETİCİ MENÜSÜ =====================

    private static void managerMenu(CommunityManager manager) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("========== YÖNETİCİ MENÜSÜ (" + manager.getName() + ") ==========");
            System.out.println("1) Profilimi görüntüle");
            System.out.println("2) Topluluğumun bilgileri");
            System.out.println("3) Topluluğumun üyeleri");
            System.out.println("4) Yeni etkinlik oluştur");
            System.out.println("5) Topluluğumun etkinlikleri");
            System.out.println("6) Etkinlik katılımcılarını görüntüle");
            System.out.println("7) Etkinlik kontenjanını güncelle");
            System.out.println("8) Etkinliği iptal et");
            System.out.println("9) Arama yap");
            System.out.println("10) Şifre değiştir");
            System.out.println("0) Çıkış yap");
            int choice = readInt("Seçiminiz: ");

            try {
                switch (choice) {
                    case 1:
                        // POLYMORPHISM: Bu sefer CommunityManager sınıfındaki displayInfo() çalışır.
                        manager.displayInfo();
                        break;
                    case 2:
                        getCommunityOf(manager).displayDetails();
                        break;
                    case 3:
                        getCommunityOf(manager).displayMembers();
                        break;
                    case 4:
                        createEventMenu(manager);
                        break;
                    case 5:
                        getCommunityOf(manager).displayEvents();
                        break;
                    case 6:
                        getCommunityOf(manager).displayEvents();
                        platform.showEventParticipants(manager, readInt("Etkinlik ID: "));
                        break;
                    case 7:
                        getCommunityOf(manager).displayEvents();
                        int eventId = readInt("Etkinlik ID: ");
                        int newCapacity = readInt("Yeni kontenjan: ");
                        platform.updateEventCapacity(manager, eventId, newCapacity);
                        System.out.println("Kontenjan güncellendi.");
                        break;
                    case 8:
                        getCommunityOf(manager).displayEvents();
                        int cancelId = readInt("İptal edilecek etkinlik ID: ");
                        String confirm = readText("Emin misiniz? (E/H): ");
                        if (confirm.equalsIgnoreCase("E")) {
                            platform.cancelEvent(manager, cancelId);
                            System.out.println("Etkinlik iptal edildi.");
                        } else {
                            System.out.println("İptal işlemi vazgeçildi.");
                        }
                        break;
                    case 9:
                        searchMenu();
                        break;
                    case 10:
                        changePasswordMenu(manager);
                        break;
                    case 0:
                        loggedIn = false;
                        System.out.println("Çıkış yapıldı.");
                        break;
                    default:
                        System.out.println("Geçersiz seçim!");
                }
            } catch (InvalidOperationException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
    }

    // Yöneticinin topluluğunu döndürür; topluluğu yoksa hata fırlatır.
    private static Community getCommunityOf(CommunityManager manager) throws InvalidOperationException {
        if (!manager.hasCommunity()) {
            throw new InvalidOperationException("Yönettiğiniz bir topluluk bulunmuyor!");
        }
        return manager.getManagedCommunity();
    }

    private static void createEventMenu(CommunityManager manager) throws InvalidOperationException {
        System.out.println("------ YENİ ETKİNLİK ------");
        String title = readText("Etkinlik adı: ");
        String description = readText("Açıklama: ");
        LocalDate date = readDate("Tarih (gg.aa.yyyy): ");
        String location = readText("Yer: ");
        int capacity = readInt("Kontenjan: ");
        System.out.print("Ek not (boş bırakabilirsiniz): ");
        String note = scanner.nextLine().trim();

        Event event;
        // Not girilip girilmemesine göre OVERLOAD edilmiş createEvent metotlarından biri çağrılır.
        if (note.isEmpty()) {
            event = platform.createEvent(manager, title, description, date, location, capacity);
        } else {
            event = platform.createEvent(manager, title, description, date, location, capacity, note);
        }
        System.out.println("Etkinlik oluşturuldu! Etkinlik ID: " + event.getId());
    }

    // ===================== ARAMA MENÜSÜ =====================

    private static void searchMenu() {
        System.out.println("------ ARAMA ------");
        System.out.println("1) Topluluk ara (ada/açıklamaya göre)");
        System.out.println("2) Topluluk ara (kelime + kategori)");
        System.out.println("3) Etkinlik ara (tüm etkinlikler)");
        System.out.println("4) Etkinlik ara (sadece aktif etkinlikler)");
        int choice = readInt("Seçiminiz: ");

        // Arama metotlarının OVERLOAD edilmiş versiyonları burada kullanılıyor.
        switch (choice) {
            case 1:
                printCommunityResults(platform.searchCommunities(readText("Aranacak kelime: ")));
                break;
            case 2:
                String keyword = readText("Aranacak kelime: ");
                String category = readText("Kategori (Teknoloji/Sanat/Spor...): ");
                printCommunityResults(platform.searchCommunities(keyword, category));
                break;
            case 3:
                printEventResults(platform.searchEvents(readText("Aranacak kelime: ")));
                break;
            case 4:
                printEventResults(platform.searchEvents(readText("Aranacak kelime: "), true));
                break;
            default:
                System.out.println("Geçersiz seçim!");
        }
    }

    private static void printCommunityResults(ArrayList<Community> results) {
        System.out.println("Bulunan topluluk sayısı: " + results.size());
        for (Community community : results) {
            System.out.println(community);
        }
    }

    private static void printEventResults(ArrayList<Event> results) {
        System.out.println("Bulunan etkinlik sayısı: " + results.size());
        for (Event event : results) {
            System.out.println(event);
        }
    }
}
