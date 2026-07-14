package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getCon() {

        Connection con = null;

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://mysql-svc:3306/onlinebookstore?useSSL=false&allowPublicKeyRetrieval=true",
                "root",
                "root"
            );

            System.out.println("MYSQL CONNECTION SUCCESS");

        } catch(Exception e) {

            System.out.println("MYSQL CONNECTION FAILED");
            e.printStackTrace();

        }

        return con;
    }
}
