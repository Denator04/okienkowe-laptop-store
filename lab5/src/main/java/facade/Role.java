package facade;

public enum Role {
    ADMIN {
        @Override
        public String toString() {
            return "Administrator";
        }
    },
    CLIENT {
        @Override
        public String toString() {
            return "Klient";
        }
    }
}
