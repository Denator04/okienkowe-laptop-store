package dao;

import model.Branch;
import org.hibernate.Session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BranchDao {
    private final Session session;

    public BranchDao(Session session) {
        this.session = session;
    }

    public List<Branch> findAll(boolean sortByLoad) {
        String hql = "select b from Branch b left join fetch b.laptopList "
                + (sortByLoad
                ? "order by size(b.laptopList) * 1.0 / b.maxCapacity desc, b.branchName"
                : "order by b.id");
        List<Branch> branches = session.createSelectionQuery(hql, Branch.class).getResultList();
        fillRatingStats(branches);
        return branches;
    }

    private void fillRatingStats(List<Branch> branches) {
        List<Object[]> rows = session.createSelectionQuery(
                "select r.branch.id, count(r), avg(r.score) from Rating r group by r.branch.id",
                Object[].class).getResultList();
        Map<Long, Object[]> byBranch = new HashMap<>();
        for (Object[] row : rows) {
            byBranch.put((Long) row[0], row);
        }
        for (Branch b : branches) {
            Object[] row = byBranch.get(b.getId());
            if (row == null) {
                b.setRatingStats(0, null);
            } else {
                b.setRatingStats((Long) row[1], (Double) row[2]);
            }
        }
    }

    public Branch findWithLaptops(Long id) {
        if (id == null) {
            return null;
        }
        Branch branch = session.createSelectionQuery(
                        "select b from Branch b left join fetch b.laptopList where b.id = :id", Branch.class)
                .setParameter("id", id)
                .uniqueResult();
        if (branch != null) {
            fillRatingStats(List.of(branch));
        }
        return branch;
    }

    public Branch findById(Long id) {
        return id == null ? null : session.find(Branch.class, id);
    }

    public Branch findByName(String name) {
        if (name == null) {
            return null;
        }
        return session.createSelectionQuery(
                        "from Branch b where lower(b.branchName) = lower(:name)", Branch.class)
                .setParameter("name", name.trim())
                .uniqueResult();
    }

    public long count() {
        return session.createSelectionQuery("select count(b) from Branch b", Long.class).getSingleResult();
    }

    public void persist(Branch branch) {
        session.persist(branch);
    }

    public void remove(Branch branch) {
        new ContactRequestDao(session).deleteByBranch(branch);
        new RatingDao(session).deleteByBranch(branch);
        session.remove(branch);
    }

    public void deleteAll() {
        session.createMutationQuery("delete from ContactRequest").executeUpdate();
        session.createMutationQuery("delete from Rating").executeUpdate();
        session.createMutationQuery("delete from Laptop").executeUpdate();
        session.createMutationQuery("delete from Branch").executeUpdate();
    }
}
