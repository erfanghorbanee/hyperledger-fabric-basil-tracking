public final class BasilLeg {
    private long timestamp;
    private String gpsPosition;

    public BasilLeg() {
    }

    public BasilLeg(final long timestamp, final String gpsPosition) {
        this.timestamp = timestamp;
        this.gpsPosition = gpsPosition;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final long timestamp) {
        this.timestamp = timestamp;
    }

    public String getGpsPosition() {
        return gpsPosition;
    }

    public void setGpsPosition(final String gpsPosition) {
        this.gpsPosition = gpsPosition;
    }
}
