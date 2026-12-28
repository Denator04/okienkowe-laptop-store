package dao;

import model.Branch;
import model.Rating;
import org.hibernate.Session;

import java.util.List;

public class RatingDao {
    private final Session session;

    public RatingDao(Session session) {
        this.session = session;
    }

    public void persist(Rating rating) {
        session.persist(rating);
    }

    public List<Rating> findByBranch(Long branchId) {
        return session.createSelectionQuery(
                        "from Rating r where r.branch.id = :branchId order by r.createdAt desc", Rating.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    public void deleteByBranch(Branch branch) {
        session.createMutationQuery("delete from Rating r where r.branch = :branch")
                .setParameter("branch", branch)
                .executeUpdate();
    }
}
