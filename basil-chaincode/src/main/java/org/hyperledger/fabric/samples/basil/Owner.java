/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hyperledger.fabric.samples.basil;

import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import com.owlike.genson.annotation.JsonProperty;

@DataType()
public final class Owner {
    @Property()
    @JsonProperty("mspId")
    private String mspId;

    @Property()
    @JsonProperty("name")
    private String name;

    public Owner() {
    }

    public Owner(@JsonProperty("mspId") final String mspId, @JsonProperty("name") final String name) {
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
