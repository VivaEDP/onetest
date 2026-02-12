package hi.onetest;

public class Constants {
    private Constants() {
    }

    public enum DbType {
        H2, DB2,
    }

    public enum DbMetaType {
        TABLE, COLUMN, FOREIGN_KEY, PRIMARY_KEY
    }

    public enum MqQueueType {
        REQ, ACK
    }

    public enum MqQueuePriority {
        MEDIUM("M"), HIGH("H");

        private final String priority;

        MqQueuePriority(String priority) {
            this.priority = priority;
        }

        @Override
        public String toString() {
            return priority;
        }
    }
}
