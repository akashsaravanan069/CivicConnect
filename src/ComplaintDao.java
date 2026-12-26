import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data-access layer for complaints. All queries use PreparedStatement. */
public class ComplaintDao {

    public String createComplaint(long userId, long categoryId, String title,
                                  String description, String location, String priority)
            throws SQLException {
        String trackingId = "CIV" + System.currentTimeMillis();
        String sql = "INSERT INTO complaints "
                + "(tracking_id, user_id, category_id, title, description, location, priority) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trackingId);
            ps.setLong(2, userId);
            ps.setLong(3, categoryId);
            ps.setString(4, title);
            ps.setString(5, description);
            ps.setString(6, location);
            ps.setString(7, priority);
            ps.executeUpdate();
        }
        return trackingId;
    }

    public List<String> findByStatus(String status) throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT c.tracking_id, c.title, cat.name, c.location, c.priority, c.status "
                + "FROM complaints c JOIN categories cat ON c.category_id = cat.category_id "
                + "WHERE c.status = ? ORDER BY c.created_at DESC";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(rs.getString(1) + " | " + rs.getString(2) + " | "
                            + rs.getString(3) + " | " + rs.getString(4) + " | "
                            + rs.getString(5) + " | " + rs.getString(6));
                }
            }
        }
        return rows;
    }

    /** Admin updates status; the timeline entry is written in the same transaction. */
    public boolean updateStatus(String trackingId, String newStatus, String remarks)
            throws SQLException {
        try (Connection con = DbConnection.get()) {
            con.setAutoCommit(false);
            long complaintId = -1;
            String find = "SELECT complaint_id FROM complaints WHERE tracking_id = ?";
            try (PreparedStatement ps = con.prepareStatement(find)) {
                ps.setString(1, trackingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) complaintId = rs.getLong(1);
                }
            }
            if (complaintId == -1) {
                con.rollback();
                return false;
            }
            String upd = "UPDATE complaints SET status = ?, "
                    + "resolved_at = IF(? = 'RESOLVED', NOW(), resolved_at) "
                    + "WHERE complaint_id = ?";
            try (PreparedStatement ps = con.prepareStatement(upd)) {
                ps.setString(1, newStatus);
                ps.setString(2, newStatus);
                ps.setLong(3, complaintId);
                ps.executeUpdate();
            }
            String log = "INSERT INTO complaint_updates (complaint_id, status, remarks) "
                    + "VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(log)) {
                ps.setLong(1, complaintId);
                ps.setString(2, newStatus);
                ps.setString(3, remarks);
                ps.executeUpdate();
            }
            con.commit();
            return true;
        }
    }

    public List<String> categoryReport() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT cat.name, COUNT(c.complaint_id) AS total, "
                + "SUM(c.status = 'RESOLVED') AS resolved "
                + "FROM categories cat LEFT JOIN complaints c "
                + "ON c.category_id = cat.category_id GROUP BY cat.name";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(rs.getString(1) + ": total=" + rs.getLong(2)
                        + ", resolved=" + rs.getLong(3));
            }
        }
        return rows;
    }
}
