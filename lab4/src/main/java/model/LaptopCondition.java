package model;

public enum LaptopCondition {
    WORKING {
        @Override
        public String toString() {
            return "Sprawny";
        }
    },
    DAMAGED {
        @Override
        public String toString() {
            return "Uszkodzony";
        }
    },
    IN_REPAIR {
        @Override
        public String toString() {
            return "W naprawie";
        }
    },
    IN_TESTING {
        @Override
        public String toString() {
            return "W trakcie testów";
        }
    },
    RESERVED {
        @Override
        public String toString() {
            return "Zarezerwowany";
        }
    };

    public static LaptopCondition parse(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim();
        for (LaptopCondition c : values()) {
            if (c.name().equalsIgnoreCase(t) || c.toString().equalsIgnoreCase(t)) {
                return c;
            }
        }
        return null;
    }
}
