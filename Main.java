import java.util.*;
import java.util.stream.*;

public class Main {
    // HashMap<Integer, Product> — id làm khóa
    static HashMap<Integer, Product> products = new HashMap<>();
    static Scanner sc  = new Scanner(System.in);
    static int     seq = 1; // auto-increment ID

    public static void main(String[] args) {
        // Dữ liệu mẫu
        addProduct("Laptop Dell XPS 13",    1200.00);
        addProduct("Chuột Logitech MX",       85.00);
        addProduct("Bàn phím Keychron K2",   150.00);
        addProduct("Màn hình LG 27\"",       350.00);
        addProduct("USB Hub 7 cổng",          45.00);
        addProduct("Tai nghe Sony WH-1000",  280.00);

        int choice;
        do {
            printMenu();
            choice = readInt("Nhập lựa chọn: ");
            System.out.println();
            switch (choice) {
                case 1 -> inputAndAdd();
                case 2 -> updateProduct();
                case 3 -> deleteProduct();
                case 4 -> showProducts();
                case 5 -> filterByPrice();
                case 6 -> totalValue();
                case 0 -> System.out.println("Thoát chương trình. Tạm biệt!");
                default -> System.out.println("⚠ Lựa chọn không hợp lệ.");
            }
        } while (choice != 0);

        sc.close();
    }

    // ── MENU ──────────────────────────────────
    static void printMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║      🛍  QUẢN LÝ SẢN PHẨM  🛍             ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Thêm sản phẩm mới                    ║");
        System.out.println("║  2. Sửa sản phẩm                         ║");
        System.out.println("║  3. Xóa sản phẩm                         ║");
        System.out.println("║  4. Hiển thị danh sách                   ║");
        System.out.println("║  5. Lọc sản phẩm giá > 100$              ║");
        System.out.println("║  6. Tính tổng giá trị                    ║");
        System.out.println("║  0. Thoát                                ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ── HELPER: thêm nội bộ (dùng khi khởi tạo) ──
    static void addProduct(String name, double price) {
        products.put(seq, new Product(seq, name, price));
        seq++;
    }

    // ── 1. THÊM SẢN PHẨM ─────────────────────
    static void inputAndAdd() {
        System.out.println("=== THÊM SẢN PHẨM MỚI ===");
        System.out.print("Tên sản phẩm : ");
        String name  = sc.nextLine().trim();
        double price = readDouble("Giá ($)       : ");

        Product p = new Product(seq, name, price);
        products.put(seq, p);
        System.out.printf("✔ Đã thêm: [ID=%d] %s%n", seq, p);
        seq++;
    }

    // ── 2. SỬA SẢN PHẨM ──────────────────────
    static void updateProduct() {
        System.out.println("=== SỬA SẢN PHẨM ===");
        showProducts();
        if (products.isEmpty()) return;

        int id = readInt("Nhập ID cần sửa: ");

        // Dùng HashMap.get() — O(1)
        Product p = products.get(id);
        if (p == null) {
            System.out.println("✘ Không tìm thấy sản phẩm với ID = " + id);
            return;
        }

        System.out.println("Thông tin hiện tại: " + p);
        System.out.print("Tên mới (Enter giữ nguyên): ");
        String newName = sc.nextLine().trim();
        if (!newName.isEmpty()) p.setName(newName);

        System.out.print("Giá mới (0 = giữ nguyên): ");
        String priceInput = sc.nextLine().trim();
        if (!priceInput.isEmpty()) {
            try {
                double newPrice = Double.parseDouble(priceInput);
                if (newPrice > 0) p.setPrice(newPrice);
            } catch (NumberFormatException e) {
                System.out.println("⚠ Giá không hợp lệ. Giữ nguyên.");
            }
        }

        System.out.println("✔ Đã cập nhật: " + p);
    }

    // ── 3. XÓA SẢN PHẨM ──────────────────────
    static void deleteProduct() {
        System.out.println("=== XÓA SẢN PHẨM ===");
        showProducts();
        if (products.isEmpty()) return;

        int id = readInt("Nhập ID cần xóa: ");
        Product p = products.get(id);

        if (p == null) {
            System.out.println("✘ Không tìm thấy sản phẩm với ID = " + id);
            return;
        }

        System.out.printf("Xác nhận xóa \"%s\"? (y/n): ", p.getName());
        String confirm = sc.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            products.remove(id);           // HashMap.remove() — O(1)
            System.out.println("✔ Đã xóa: " + p.getName());
        } else {
            System.out.println("Hủy thao tác.");
        }
    }

    // ── 4. HIỂN THỊ SẢN PHẨM ─────────────────
    static void showProducts() {
        System.out.println("=== DANH SÁCH SẢN PHẨM ===");
        if (products.isEmpty()) {
            System.out.println("Chưa có sản phẩm nào.");
            return;
        }

        printDivider();
        // Dùng Stream — sắp xếp theo ID, in ra
        products.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())          // Stream: sorted theo key (id)
                .map(Map.Entry::getValue)                    // Stream: lấy Product
                .forEach(System.out::println);               // Stream: in ra
        printDivider();
        System.out.println("Tổng: " + products.size() + " sản phẩm");
    }

    // ── 5. LỌC SẢN PHẨM GIÁ > 100$ ──────────
    static void filterByPrice() {
        System.out.println("=== SẢN PHẨM CÓ GIÁ > 100$ ===");

        List<Product> result = products.values().stream()
                .filter(p -> p.getPrice() > 100)             // Stream: filter
                .sorted(Comparator                           // Stream: sorted giảm dần
                        .comparingDouble(Product::getPrice)
                        .reversed())
                .collect(Collectors.toList());               // Stream: collect

        if (result.isEmpty()) {
            System.out.println("Không có sản phẩm nào có giá > 100$.");
            return;
        }

        printDivider();
        result.forEach(System.out::println);                 // Stream: forEach
        printDivider();
        System.out.println("Tìm thấy: " + result.size() + " sản phẩm");
    }

    // ── 6. TỔNG GIÁ TRỊ SẢN PHẨM ────────────
    static void totalValue() {
        System.out.println("=== TỔNG GIÁ TRỊ SẢN PHẨM ===");
        printDivider();

        // Stream: mapToDouble + sum
        double total = products.values().stream()
                .mapToDouble(Product::getPrice)              // Stream: mapToDouble
                .sum();                                      // Stream: sum

        // Stream: thống kê nhanh
        DoubleSummaryStatistics stats = products.values().stream()
                .mapToDouble(Product::getPrice)
                .summaryStatistics();                        // Stream: summaryStatistics

        // Tìm sản phẩm đắt nhất / rẻ nhất
        Optional<Product> mostExpensive = products.values().stream()
                .max(Comparator.comparingDouble(Product::getPrice)); // Stream: max

        Optional<Product> cheapest = products.values().stream()
                .min(Comparator.comparingDouble(Product::getPrice)); // Stream: min

        System.out.printf("  Số sản phẩm    : %d%n",       products.size());
        System.out.printf("  Tổng giá trị   : %,.2f$%n",   total);
        System.out.printf("  Giá trung bình : %,.2f$%n",   stats.getAverage());

        mostExpensive.ifPresent(p ->
                System.out.printf("  Đắt nhất       : %-25s %,.2f$%n",
                        p.getName(), p.getPrice()));
        cheapest.ifPresent(p ->
                System.out.printf("  Rẻ nhất        : %-25s %,.2f$%n",
                        p.getName(), p.getPrice()));
        printDivider();
    }

    // ── UTILITIES ─────────────────────────────
    static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Vui lòng nhập số nguyên.");
            }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Vui lòng nhập số hợp lệ.");
            }
        }
    }

    static void printDivider() {
        System.out.println("─".repeat(55));
    }
}