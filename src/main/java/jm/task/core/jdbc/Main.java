package jm.task.core.jdbc;

import jm.task.core.jdbc.dao.UserDaoJDBCImpl;
import jm.task.core.jdbc.service.UserService;
import jm.task.core.jdbc.service.UserServiceImpl;

public class Main {
    public static void main(String[] args) {
        UserService service = new UserServiceImpl();


        service.createUsersTable();

        service.saveUser("John", "Doe", (byte) 25);
        service.saveUser("Jane", "Smith", (byte) 30);
        service.saveUser("Mike", "Brown", (byte) 41);
        service.saveUser("Sara", "Lee", (byte) 22);


        service.getAllUsers().forEach(System.out::println);


        service.cleanUsersTable();


        service.dropUsersTable();

    }
}
