package jdbc.product;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductDAO {

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "{CALL get_all_products()}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                list.add(mapProduct(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay danh sach san pham: " + e.getMessage());
        }
        return list;
    }

    public Product getProductById(int id) {
        String sql = "{CALL get_product_by_id(?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi lay san pham theo ID: " + e.getMessage());
        }
        return null;
    }

    public boolean isCatalogExists(String catalog) {
        String sql = "{CALL check_catalog_exists(?, ?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setString(1, catalog);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2) > 0;
        } catch (SQLException e) {
            System.out.println("Loi kiem tra danh muc: " + e.getMessage());
            return false;
        }
    }

    public boolean addProduct(Product p) {
        String sql = "{CALL add_product(?, ?, ?, ?, ?, ?)}";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setString(1, p.getProductName());
                cs.setFloat(2, p.getProductPrice());
                cs.setString(3, p.getProductTitle());
                cs.setDate(4, Date.valueOf(p.getProductCreated()));
                cs.setString(5, p.getProductCatalog());
                cs.setByte(6, (byte) (p.isProductStatus() ? 1 : 0));
                cs.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            System.out.println("Loi them san pham (co the trung ten hoac sai rang buoc): " + e.getMessage());
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean updateProduct(Product p) {
        String sql = "{CALL update_product(?, ?, ?, ?, ?, ?, ?)}";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int rows;
            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setInt(1, p.getProductId());
                cs.setString(2, p.getProductName());
                cs.setFloat(3, p.getProductPrice());
                cs.setString(4, p.getProductTitle());
                cs.setDate(5, Date.valueOf(p.getProductCreated()));
                cs.setString(6, p.getProductCatalog());
                cs.setByte(7, (byte) (p.isProductStatus() ? 1 : 0));
                rows = cs.executeUpdate();
            }

            if (rows == 0) {
                rollbackQuietly(conn);
                System.out.println("Khong tim thay san pham ID = " + p.getProductId());
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            System.out.println("Loi cap nhat san pham: " + e.getMessage());
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean deleteProduct(int id) {
        String sql = "{CALL delete_product(?)}";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int rows;
            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setInt(1, id);
                rows = cs.executeUpdate();
            }

            if (rows == 0) {
                rollbackQuietly(conn);
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            System.out.println("Loi xoa san pham: " + e.getMessage());
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    public List<Product> searchProductsByName(String keyword) {
        List<Product> list = new ArrayList<>();
        String sql = "{CALL search_products_by_name(?)}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setString(1, keyword);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi tim kiem san pham: " + e.getMessage());
        }
        return list;
    }

    public List<Product> getProductsSortedByPriceAsc() {
        List<Product> list = getAllProducts();
        list.sort(Comparator.comparingDouble(Product::getProductPrice));
        return list;
    }

    public Map<String, Integer> countProductsByCatalog() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String sql = "{CALL count_products_by_catalog()}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                stats.put(rs.getString("Product_catalog"), rs.getInt("total_products"));
            }
        } catch (SQLException e) {
            System.out.println("Loi thong ke theo danh muc: " + e.getMessage());
        }
        return stats;
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("Product_Id"));
        p.setProductName(rs.getString("Product_Name"));
        p.setProductPrice(rs.getFloat("Product_Price"));
        p.setProductTitle(rs.getString("Product_Title"));
        Date created = rs.getDate("Product_created");
        if (created != null) {
            p.setProductCreated(created.toLocalDate());
        }
        p.setProductCatalog(rs.getString("Product_catalog"));
        p.setProductStatus(rs.getByte("Product_Status") != 0);
        return p;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}