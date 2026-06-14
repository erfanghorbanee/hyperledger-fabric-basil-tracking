/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hyperledger.fabric.samples.basil;

import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import com.owlike.genson.annotation.JsonProperty;

@DataType()
public final class Basil {
    @Property()
    @JsonProperty("qr")
    private String qr;

    @Property()
    @JsonProperty("extraInfo")
    private String extraInfo;

    @Property()
    @JsonProperty("owner")
    private String owner;

    @Property()
    @JsonProperty("basil")
    private BasilLeg basil;

    public Basil() {
    }

    public Basil(@JsonProperty("qr") final String qr,
                 @JsonProperty("extraInfo") final String extraInfo,
                 @JsonProperty("owner") final String owner,
                 @JsonProperty("basil") final BasilLeg basil) {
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
