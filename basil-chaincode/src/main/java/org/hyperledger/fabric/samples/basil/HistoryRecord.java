/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hyperledger.fabric.samples.basil;

import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import com.owlike.genson.annotation.JsonProperty;

@DataType()
public final class HistoryRecord {
    @Property()
    @JsonProperty("txId")
    private String txId;

    @Property()
    @JsonProperty("timestamp")
    private long timestamp;

    @Property()
    @JsonProperty("deleted")
    private boolean deleted;

    @Property()
    @JsonProperty("basil")
    private Basil basil;

    public HistoryRecord() {
    }

    public HistoryRecord(@JsonProperty("txId") final String txId,
                         @JsonProperty("timestamp") final long timestamp,
                         @JsonProperty("deleted") final boolean deleted,
                         @JsonProperty("basil") final Basil basil) {
        this.txId = txId;
        this.timestamp = timestamp;
        this.deleted = deleted;
        this.basil = basil;
    }

    public String getTxId() {
        return txId;
    }

    public void setTxId(final String txId) {
        this.txId = txId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(final boolean deleted) {
        this.deleted = deleted;
    }

    public Basil getBasil() {
        return basil;
    }

    public void setBasil(final Basil basil) {
        this.basil = basil;
    }
}
