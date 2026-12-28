package dao;

import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import model.ConditionStat;
import model.Laptop;
import model.LaptopCondition;
import org.hibernate.Session;

import java.util.ArrayList;
import java.util.List;

public class LaptopDao {
    private final Session session;

    public LaptopDao(Session session) {
        this.session = session;
    }

    public Laptop findById(Long id) {
        return id == null ? null : session.find(Laptop.class, id);
    }

    public List<Laptop> filter(Long branchId, String text, LaptopCondition condition, boolean sortByPrice) {
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Laptop> cq = cb.createQuery(Laptop.class);
        Root<Laptop> laptop = cq.from(Laptop.class);

        List<Predicate> where = new ArrayList<>();
        where.add(cb.equal(laptop.get("branch").get("id"), branchId));
        if (text != null && !text.isBlank()) {
            String pattern = "%" + text.trim().toLowerCase() + "%";
            where.add(cb.or(
                    cb.like(cb.lower(laptop.get("model")), pattern),
                    cb.like(cb.lower(laptop.get("brand")), pattern)));
        }
        if (condition != null) {
            where.add(cb.equal(laptop.get("condition"), condition));
        }
        cq.select(laptop).where(where.toArray(new Predicate[0]));
        cq.orderBy(sortByPrice ? cb.asc(laptop.get("price")) : cb.asc(laptop.get("id")));
        return session.createQuery(cq).getResultList();
    }

    public List<Laptop> findByBranch(Long branchId) {
        return session.createSelectionQuery(
                        "from Laptop l where l.branch.id = :branchId order by l.brand, l.model", Laptop.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    public Laptop mostExpensive(Long branchId) {
        return session.createSelectionQuery(
                        "from Laptop l where l.branch.id = :branchId order by l.price desc, l.id", Laptop.class)
                .setParameter("branchId", branchId)
                .setMaxResults(1)
                .uniqueResult();
    }

    public List<ConditionStat> countByCondition(Long branchId) {
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();
        Root<Laptop> laptop = cq.from(Laptop.class);

        cq.multiselect(
                        laptop.get("condition").alias("condition"),
                        cb.count(laptop).alias("count"),
                        cb.avg(laptop.get("price")).alias("avg"))
                .where(cb.equal(laptop.get("branch").get("id"), branchId))
                .groupBy(laptop.get("condition"))
                .orderBy(cb.desc(cb.count(laptop)));

        List<ConditionStat> result = new ArrayList<>();
        for (Tuple t : session.createQuery(cq).getResultList()) {
            result.add(new ConditionStat(
                    t.get("condition", LaptopCondition.class),
                    t.get("count", Long.class),
                    t.get("avg", Double.class)));
        }
        return result;
    }
}
