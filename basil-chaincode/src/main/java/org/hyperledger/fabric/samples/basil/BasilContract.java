/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hyperledger.fabric.samples.basil;

import java.util.ArrayList;
import java.util.List;

import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.contract.ContractInterface;
import org.hyperledger.fabric.contract.annotation.Contact;
import org.hyperledger.fabric.contract.annotation.Contract;
import org.hyperledger.fabric.contract.annotation.Default;
import org.hyperledger.fabric.contract.annotation.Info;
import org.hyperledger.fabric.contract.annotation.License;
import org.hyperledger.fabric.contract.annotation.Transaction;
import org.hyperledger.fabric.shim.ChaincodeException;
import org.hyperledger.fabric.shim.ChaincodeStub;
import org.hyperledger.fabric.shim.ledger.KeyModification;
import org.hyperledger.fabric.shim.ledger.KeyValue;
import org.hyperledger.fabric.shim.ledger.QueryResultsIterator;

import com.owlike.genson.Genson;

@Contract(
        name = "basil",
        info = @Info(
                title = "Basil Tracking",
                description = "Tracking basil plants from producer to supermarket",
                version = "1.0",
                license = @License(
                        name = "Apache 2.0 License",
                        url = "http://www.apache.org/licenses/LICENSE-2.0.html"),
                contact = @Contact(
                        email = "basil@example.com",
                        name = "Basil Tracking",
                        url = "https://hyperledger.example.com")))
@Default
public final class BasilContract implements ContractInterface {
    private final Genson genson = new Genson();

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public boolean BasilExists(final Context ctx, final String qr) {
        validateQr(qr);
        return !ctx.getStub().getStringState(qr).isEmpty();
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String CreateTracking(final Context ctx, final String qr, final String extraInfo) {
        validateQr(qr);

        ChaincodeStub stub = ctx.getStub();
        if (!stub.getStringState(qr).isEmpty()) {
            throw new ChaincodeException("Basil already exists: " + qr);
        }

        String owner = getCallerMsp(ctx);
        BasilLeg firstLeg = new BasilLeg(getTimestamp(ctx), null);
        Basil basil = new Basil(qr, defaultText(extraInfo, "created"), owner, firstLeg);

        String basilJson = genson.serialize(basil);
        stub.putStringState(qr, basilJson);
        return basilJson;
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String DeleteTracking(final Context ctx, final String qr) {
        Basil basil = readBasil(ctx, qr);
        requireOwner(ctx, basil);

        ctx.getStub().delState(qr);
        return "Deleted basil tracking: " + qr;
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String UpdateTracking(final Context ctx, final String qr, final String newBasilStatus,
                                 final String gpsPosition) {
        Basil oldBasil = readBasil(ctx, qr);
        requireOwner(ctx, oldBasil);
        validateText(newBasilStatus, "New basil status must not be empty");

        BasilLeg newLeg = new BasilLeg(getTimestamp(ctx), defaultText(gpsPosition, ""));
        Basil updatedBasil = new Basil(qr, newBasilStatus, oldBasil.getOwner(), newLeg);

        String basilJson = genson.serialize(updatedBasil);
        ctx.getStub().putStringState(qr, basilJson);
        return basilJson;
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetActualTracking(final Context ctx, final String qr) {
        return genson.serialize(readBasil(ctx, qr));
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetHistory(final Context ctx, final String qr) {
        validateQr(qr);

        List<HistoryRecord> history = new ArrayList<>();
        QueryResultsIterator<KeyModification> results = ctx.getStub().getHistoryForKey(qr);

        for (KeyModification result : results) {
            Basil basil = null;
            if (!result.isDeleted()) {
                basil = genson.deserialize(result.getStringValue(), Basil.class);
            }
            history.add(new HistoryRecord(result.getTxId(), result.getTimestamp().toEpochMilli(),
                    result.isDeleted(), basil));
        }

        return genson.serialize(history);
    }

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String TransferTracking(final Context ctx, final String qr, final String newOwner) {
        Basil oldBasil = readBasil(ctx, qr);
        requireOwner(ctx, oldBasil);
        validateOwner(newOwner);

        Basil updatedBasil = new Basil(qr, oldBasil.getExtraInfo(), newOwner, oldBasil.getBasil());
        String basilJson = genson.serialize(updatedBasil);
        ctx.getStub().putStringState(qr, basilJson);
        return basilJson;
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetAllTracking(final Context ctx) {
        List<Basil> all = new ArrayList<>();
        QueryResultsIterator<KeyValue> results = ctx.getStub().getStateByRange("", "");

        for (KeyValue result : results) {
            all.add(genson.deserialize(result.getStringValue(), Basil.class));
        }

        return genson.serialize(all);
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String WhoAmI(final Context ctx) {
        Owner owner = ownerFromMsp(getCallerMsp(ctx));
        return genson.serialize(owner);
    }

    private Basil readBasil(final Context ctx, final String qr) {
        validateQr(qr);
        String basilJson = ctx.getStub().getStringState(qr);
        if (basilJson.isEmpty()) {
            throw new ChaincodeException("Basil does not exist: " + qr);
        }
        return genson.deserialize(basilJson, Basil.class);
    }

    private void requireOwner(final Context ctx, final Basil basil) {
        String caller = getCallerMsp(ctx);
        if (!caller.equals(basil.getOwner())) {
            throw new ChaincodeException("Caller " + caller + " is not the owner of " + basil.getQr());
        }
    }

    private String getCallerMsp(final Context ctx) {
        return ctx.getClientIdentity().getMSPID();
    }

    private long getTimestamp(final Context ctx) {
        return ctx.getStub().getTxTimestamp().toEpochMilli();
    }

    private Owner ownerFromMsp(final String mspId) {
        if ("Org1MSP".equals(mspId)) {
            return new Owner("Org1MSP", "Pittaluga & fratelli");
        }
        if ("Org2MSP".equals(mspId)) {
            return new Owner("Org2MSP", "Supermarket");
        }
        return new Owner(mspId, mspId);
    }

    private void validateOwner(final String owner) {
        if (!"Org1MSP".equals(owner) && !"Org2MSP".equals(owner)) {
            throw new ChaincodeException("Unknown owner MSP: " + owner);
        }
    }

    private void validateQr(final String qr) {
        validateText(qr, "QR must not be empty");
    }

    private void validateText(final String value, final String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new ChaincodeException(message);
        }
    }

    private String defaultText(final String value, final String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
