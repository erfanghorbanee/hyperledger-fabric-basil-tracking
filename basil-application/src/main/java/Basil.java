public final class Basil {
    private String qr;
    private String extraInfo;
    private String owner;
    private BasilLeg basil;

    public Basil() {
    }

    public Basil(final String qr, final String extraInfo, final String owner, final BasilLeg basil) {
        this.qr = qr;
        this.extraInfo = extraInfo;
        this.owner = owner;
        this.basil = basil;
    }

    public String getQr() {
        return qr;
    }

    public void setQr(final String qr) {
        this.qr = qr;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(final String extraInfo) {
        this.extraInfo = extraInfo;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(final String owner) {
        this.owner = owner;
    }

    public BasilLeg getBasil() {
        return basil;
    }

    public void setBasil(final BasilLeg basil) {
        this.basil = basil;
    }
}
