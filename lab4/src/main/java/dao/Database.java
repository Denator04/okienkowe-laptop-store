package dao;

import exceptions.DatabaseException;
import exceptions.StoreException;
import model.Branch;
import model.ContactRequest;
import model.Laptop;
import model.Rating;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public final class Database implements AutoCloseable {
    static {
        System.setProperty("org.jboss.logging.provider", "slf4j");
    }

    private final SessionFactory sessionFactory;

    private Database(Configuration configuration) {
        configuration.addAnnotatedClass(Branch.class)
                .addAnnotatedClass(Laptop.class)
                .addAnnotatedClass(Rating.class)
                .addAnnotatedClass(ContactRequest.class);
        this.sessionFactory = configuration.buildSessionFactory();
    }

    public static Database fromConfig() {
        return new Database(new Configuration());
    }

    public static Database inMemory(String name) {
        Configuration cfg = new Configuration();
        cfg.setProperty("jakarta.persistence.jdbc.url", "jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        return new Database(cfg);
    }

    public <R> R inTransaction(Work<R> work) throws StoreException {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            R result = work.execute(session);
            tx.commit();
            return result;
        } catch (StoreException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DatabaseException("Błąd bazy danych: " + rootMessage(e), e);
        } finally {
            session.close();
        }
    }

    private static void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage();
    }

    @Override
    public void close() {
        sessionFactory.close();
    }
}
