public final class Owner {
    private String mspId;
    private String name;

    public Owner() {
    }

    public Owner(final String mspId, final String name) {
        this.mspId = mspId;
        this.name = name;
    }

    public String getMspId() {
        return mspId;
    }

    public void setMspId(final String mspId) {
        this.mspId = mspId;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }
}
