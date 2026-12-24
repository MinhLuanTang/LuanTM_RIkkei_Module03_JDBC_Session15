package jdbc.product;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductDAO dao = new ProductDAO();

        while (true) {
            System.out.println("\n********************PRODUCT MANAGEMENT****************");
            System.out.println("1. Danh sach san pham");
            System.out.println("2. Them moi san pham");
            System.out.println("3. Cap nhat san pham");
            System.out.println("4. Xoa san pham");
            System.out.println("5. Tim kiem san pham theo ten san pham");
            System.out.println("6. Sap xep san pham theo gia tang dan");
            System.out.println("7. Thong ke so luong san pham theo danh muc");
            System.out.println("8. Thoat");
            System.out.print("Chon chuc nang (1-8): ");

            int choice = readIntInRange(scanner, 1, 8);
            switch (choice) {
                case 1:
                    printProducts(dao.getAllProducts());
                    break;
                case 2:
                    handleAdd(scanner, dao);
                    break;
                case 3:
                    handleUpdate(scanner, dao);
                    break;
                case 4:
                    handleDelete(scanner, dao);
                    break;
                case 5:
                    String kw = readNonEmpty(scanner, "Nhap ten can tim: ", 100);
                    printProducts(dao.searchProductsByName(kw));
                    break;
                case 6:
                    printProducts(dao.getProductsSortedByPriceAsc());
                    break;
                case 7:
                    Map<String, Integer> stats = dao.countProductsByCatalog();
                    if (stats.isEmpty()) {
                        System.out.println("Khong co du lieu thong ke.");
                    } else {
                        stats.forEach((cat, count) ->
                                System.out.println("Danh muc: " + cat + " | So luong: " + count)
                        );
                    }
                    break;
                case 8:
                    System.out.println("Thoat chuong trinh.");
                    scanner.close();
                    return;
                default:
                    break;
            }
        }
    }

    private static void handleAdd(Scanner scanner, ProductDAO dao) {
        String name = readNonEmpty(scanner, "Ten san pham (<=100): ", 100);
        float price = readPositiveFloat(scanner, "Gia san pham (>0): ");
        String title = readNonEmpty(scanner, "Tieu de (<=200): ", 200);
        LocalDate created = readDate(scanner, "Ngay tao (YYYY-MM-DD): ");
        String catalog = readNonEmpty(scanner, "Danh muc (<=100): ", 100);
        boolean status = readStatus(scanner, "Trang thai (1: hoat dong, 0: ngung): ");

        System.out.println("Danh muc co dang ton tai trong DB: " + dao.isCatalogExists(catalog));

        Product p = new Product(name, price, title, created, catalog, status);
        System.out.println(dao.addProduct(p) ? "Them san pham thanh cong!" : "Them san pham that bai!");
    }

    private static void handleUpdate(Scanner scanner, ProductDAO dao) {
        int id = readPositiveInt(scanner, "Nhap ID san pham can cap nhat: ");
        Product existing = dao.getProductById(id);
        if (existing == null) {
            System.out.println("Khong tim thay san pham ID = " + id);
            return;
        }
        System.out.println("Thong tin hien tai: " + existing);

        String name = readNonEmpty(scanner, "Ten moi (<=100): ", 100);
        float price = readPositiveFloat(scanner, "Gia moi (>0): ");
        String title = readNonEmpty(scanner, "Tieu de moi (<=200): ", 200);
        LocalDate created = readDate(scanner, "Ngay tao moi (YYYY-MM-DD): ");
        String catalog = readNonEmpty(scanner, "Danh muc moi (<=100): ", 100);
        boolean status = readStatus(scanner, "Trang thai moi (1: hoat dong, 0: ngung): ");

        Product p = new Product(name, price, title, created, catalog, status);
        p.setProductId(id);
        System.out.println(dao.updateProduct(p) ? "Cap nhat thanh cong!" : "Cap nhat that bai!");
    }

    private static void handleDelete(Scanner scanner, ProductDAO dao) {
        int id = readPositiveInt(scanner, "Nhap ID san pham can xoa: ");
        System.out.println(dao.deleteProduct(id) ? "Xoa thanh cong!" : "Khong tim thay hoac xoa that bai!");
    }

    private static void printProducts(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("Danh sach trong.");
            return;
        }
        list.forEach(System.out::println);
    }

    private static int readIntInRange(Scanner scanner, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.print("Nhap so tu " + min + " den " + max + ": ");
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                if (v > 0) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Loi: Vui long nhap so nguyen > 0.");
        }
    }

    private static float readPositiveFloat(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                float v = Float.parseFloat(scanner.nextLine().trim());
                if (v > 0 && !Float.isNaN(v) && !Float.isInfinite(v)) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Loi: Gia phai la so thuc > 0.");
        }
    }

    private static String readNonEmpty(Scanner scanner, String prompt, int maxLen) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println("Loi: Khong duoc de trong.");
                continue;
            }
            if (s.length() > maxLen) {
                System.out.println("Loi: Toi da " + maxLen + " ky tu.");
                continue;
            }
            return s;
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(scanner.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Loi: Dinh dang ngay phai la YYYY-MM-DD.");
            }
        }
    }

    private static boolean readStatus(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if ("1".equals(s)) {
                return true;
            }
            if ("0".equals(s)) {
                return false;
            }
            System.out.println("Loi: Chi nhap 1 hoac 0.");
        }
    }
}