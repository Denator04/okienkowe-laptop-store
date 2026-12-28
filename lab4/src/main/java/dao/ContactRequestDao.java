package dao;

import model.Branch;
import model.ContactRequest;
import model.Laptop;
import org.hibernate.Session;

import java.util.List;

public class ContactRequestDao {
    private final Session session;

    public ContactRequestDao(Session session) {
        this.session = session;
    }

    public void persist(ContactRequest request) {
        session.persist(request);
    }

    public List<ContactRequest> findAll() {
        return session.createSelectionQuery(
                "from ContactRequest r join fetch r.laptop l join fetch l.branch order by r.createdAt",
                ContactRequest.class).getResultList();
    }

    public long count() {
        return session.createSelectionQuery("select count(r) from ContactRequest r", Long.class)
                .getSingleResult();
    }

    public void deleteById(Long id) {
        session.createMutationQuery("delete from ContactRequest r where r.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }

    public void deleteByLaptop(Laptop laptop) {
        session.createMutationQuery("delete from ContactRequest r where r.laptop = :laptop")
                .setParameter("laptop", laptop)
                .executeUpdate();
    }

    public void deleteByBranch(Branch branch) {
        session.createMutationQuery("delete from ContactRequest r where r.laptop.branch = :branch")
                .setParameter("branch", branch)
                .executeUpdate();
    }
}
