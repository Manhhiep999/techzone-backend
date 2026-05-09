package com.techzone.dao;

import com.techzone.model.Discount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class DiscountDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<Discount> rowMapper = new RowMapper<Discount>() {
        @Override
        public Discount mapRow(ResultSet rs, int rowNum) throws SQLException {
            Discount d = new Discount();
            d.setId(rs.getInt("id"));
            d.setCode(rs.getString("code"));
            d.setDiscountAmount(rs.getLong("discount_amount"));
            d.setDiscountPercent(rs.getInt("discount_percent"));
            d.setActive(rs.getBoolean("is_active"));
            return d;
        }
    };

    public List<Discount> getAllDiscounts() {
        return jdbcTemplate.query("SELECT * FROM discounts ORDER BY id DESC", rowMapper);
    }

    public Discount getDiscountByCode(String code) {
        List<Discount> list = jdbcTemplate.query("SELECT * FROM discounts WHERE code = ? AND is_active = TRUE", rowMapper, code);
        return list.isEmpty() ? null : list.get(0);
    }

    public void addDiscount(String code, long discountAmount, int discountPercent) {
        jdbcTemplate.update("INSERT INTO discounts (code, discount_amount, discount_percent, is_active) VALUES (?, ?, ?, TRUE)",
                code, discountAmount, discountPercent);
    }

    public void updateDiscount(int id, String code, long discountAmount, int discountPercent, boolean isActive) {
        jdbcTemplate.update("UPDATE discounts SET code = ?, discount_amount = ?, discount_percent = ?, is_active = ? WHERE id = ?",
                code, discountAmount, discountPercent, isActive, id);
    }

    public void deleteDiscount(int id) {
        jdbcTemplate.update("DELETE FROM discounts WHERE id = ?", id);
    }
}
