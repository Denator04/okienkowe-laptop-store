package dao;

import exceptions.StoreException;
import org.hibernate.Session;

@FunctionalInterface
public interface Work<R> {
    R execute(Session session) throws StoreException;
}
