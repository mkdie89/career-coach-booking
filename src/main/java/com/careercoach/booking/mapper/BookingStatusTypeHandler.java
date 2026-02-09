package com.careercoach.booking.mapper;

import com.careercoach.booking.domain.enumeration.BookingStatus;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * MyBatis BookingStatus 枚举类型处理器
 */
@MappedTypes(BookingStatus.class)
public class BookingStatusTypeHandler extends BaseTypeHandler<BookingStatus> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, BookingStatus parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, parameter.name());
    }

    @Override
    public BookingStatus getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String s = rs.getString(columnName);
        return s == null ? null : BookingStatus.valueOf(s);
    }

    @Override
    public BookingStatus getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String s = rs.getString(columnIndex);
        return s == null ? null : BookingStatus.valueOf(s);
    }

    @Override
    public BookingStatus getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String s = cs.getString(columnIndex);
        return s == null ? null : BookingStatus.valueOf(s);
    }
}
