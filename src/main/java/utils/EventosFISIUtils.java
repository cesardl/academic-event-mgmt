package utils;

import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang.builder.ToStringStyle;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

/**
 * Created on 02/06/2018.
 *
 * @author Cesardl
 */
public class EventosFISIUtils {

    public static final String JDBC_Driver = "com.mysql.jdbc.Driver";
    public static final String DATABASE_URL = "jdbc:mysql://localhost:3306/Eventos_Fisi?zeroDateTimeBehavior=convertToNull";
    public static final String USERNAME = "travis";
    public static final String PASSWORD = "";

    public static final String SQL_LOG_TEMPLATE = "[SQL] {}";

    public static String toString(Object object) {
        return ToStringBuilder.reflectionToString(object, ToStringStyle.MULTI_LINE_STYLE);
    }

    public static LocalDate build(String year, String month, String dayOfMonth) {
        return LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(dayOfMonth));
    }

    public static String formatShortDate(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }
}
