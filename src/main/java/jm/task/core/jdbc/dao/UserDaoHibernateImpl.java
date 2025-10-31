package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.resource.transaction.spi.TransactionStatus;

import java.util.ArrayList;
import java.util.List;

public class UserDaoHibernateImpl implements UserDao {

    public UserDaoHibernateImpl() { }

    @Override
    public void createUsersTable() {
        final String sql =
                "CREATE TABLE IF NOT EXISTS users (" +
                        "  id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                        "  name VARCHAR(100) NOT NULL," +
                        "  last_name VARCHAR(100) NOT NULL," +
                        "  age TINYINT UNSIGNED," +
                        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.createNativeQuery(sql).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            safeRollback(tx);
            System.err.println("createUsersTable error: " + e.getMessage());
        } finally {
            safeClose(session);
        }
    }

    @Override
    public void dropUsersTable() {
        final String sql = "DROP TABLE IF EXISTS users";
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.createNativeQuery(sql).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            safeRollback(tx);
            System.err.println("dropUsersTable error: " + e.getMessage());
        } finally {
            safeClose(session);
        }
    }

    @Override
    public void cleanUsersTable() {
        final String sql = "TRUNCATE TABLE users";
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.createNativeQuery(sql).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            safeRollback(tx);
            System.err.println("cleanUsersTable error: " + e.getMessage());
        } finally {
            safeClose(session);
        }
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.persist(new User(name, lastName, age));
            tx.commit();
            System.out.println("User with name – " + name + " added to the database");
        } catch (Exception e) {
            safeRollback(tx);
            System.err.println("saveUser error: " + e.getMessage());
        } finally {
            safeClose(session);
        }
    }

    @Override
    public void removeUserById(long id) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            User u = session.get(User.class, id);
            if (u != null) {
                session.remove(u);
            }
            tx.commit();
        } catch (Exception e) {
            safeRollback(tx);
            System.err.println("removeUserById error: " + e.getMessage());
        } finally {
            safeClose(session);
        }
    }

    @Override
    public List<User> getAllUsers() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.createQuery("from User u order by u.id", User.class).list();
        } catch (Exception e) {
            System.err.println("getAllUsers error: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            safeClose(session);
        }
    }

    // --------- helpers ---------
    private void safeRollback(Transaction tx) {
        try {
            if (tx != null) {
                var st = tx.getStatus();
                if (st == TransactionStatus.ACTIVE || st == TransactionStatus.MARKED_ROLLBACK) {
                    tx.rollback();
                }
            }
        } catch (Exception ignore) { }
    }

    private void safeClose(Session session) {
        try {
            if (session != null && session.isOpen()) {
                session.close();
            }
        } catch (Exception ignore) { }
    }
}
