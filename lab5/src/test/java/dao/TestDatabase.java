package dao;

import exceptions.StoreException;

public final class TestDatabase {
    private static Database db;

    private TestDatabase() {
    }

    public static synchronized Database clean() throws StoreException {
        if (db == null) {
            db = Database.inMemory("lab5-tests");
        }
        db.inTransaction(s -> {
            new BranchDao(s).deleteAll();
            return null;
        });
        return db;
    }
}
