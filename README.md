
# Basil Plant Tracking - Hyperledger Fabric

This project tracks basil plants in a Hyperledger Fabric permissioned network.

It has two small Java projects:

- `basil-chaincode`: smart contract deployed to Fabric.
- `basil-application`: console client that can switch between Org1 and Org2.

## Requirements

- Java 11. This project was rebuilt with:

```bash
sdk use java 11.0.31.fx-zulu
```

- Docker, because the Fabric peers, orderer, CAs, CouchDB, and chaincode runtime run as containers.
- Hyperledger Fabric samples and binaries.

## Model

The ledger stores one `Basil` object per QR code:

- `qr`: plant identifier.
- `extraInfo`: current plant status.
- `owner`: current owner MSP ID, for example `Org1MSP` or `Org2MSP`.
- `basil`: latest `BasilLeg`.

`BasilLeg` stores:

- `timestamp`: Fabric transaction timestamp in milliseconds.
- `gpsPosition`: GPS position for the latest update.

Owner-only operations compare the caller MSP ID with `Basil.owner`.

## Chaincode Operations

- `CreateTracking(qr, extraInfo)`
- `UpdateTracking(qr, newBasilStatus, gpsPosition)`
- `TransferTracking(qr, newOwner)`
- `DeleteTracking(qr)`
- `GetActualTracking(qr)`
- `GetHistory(qr)`
- `GetAllTracking()`
- `WhoAmI()`

## Start Fabric Test Network

The Fabric test network is not inside this project folder. Install it separately with the Fabric script if you do not already have it:

```bash
curl -sSLO https://raw.githubusercontent.com/hyperledger/fabric/main/scripts/install-fabric.sh
chmod +x install-fabric.sh
./install-fabric.sh docker samples binary
```

Java chaincode deployment also needs the Fabric Java builder image. The included
`install-fabric.sh` pulls it, but if deployment fails with
`No such image: hyperledger/fabric-javaenv:2.5`, pull it manually:

```bash
docker pull hyperledger/fabric-javaenv:2.5
```

This creates a `fabric-samples` folder. From `fabric-samples/test-network`:

```bash
./network.sh down
./network.sh up createChannel -ca
```

## Deploy Chaincode

Build the chaincode first:

```bash
cd basil-chaincode
./gradlew clean installDist
```

From `fabric-samples/test-network`:

```bash
./network.sh deployCC -ccn basil -ccp "../../basil-chaincode" -ccl java
```

For redeployments, increment the version:

```bash
./network.sh deployCC -ccn basil -ccp "/path/to/hyperledger-fabric-basil-tracking/basil-chaincode" -ccl java -ccv 2.0
```

## Run Application

From `basil-application`:

```bash
./gradlew run --console=plain
```

By default, the app expects this project layout:

```text
hyperledger-fabric-basil-tracking/
  basil-application/
  fabric-samples/test-network/
```

If your `fabric-samples/test-network` folder is somewhere else, pass it as an environment variable:

```bash
PATH_TO_TEST_NETWORK="/absolute/path/to/fabric-samples/test-network" ./gradlew run
```

## Demo Flow

1. Run `WhoAmI` as Org1.
2. Create `BASIL-001` as Org1.
3. Switch to Org2.
4. Read `BASIL-001`; this should work.
5. Try to update `BASIL-001` as Org2; this should fail.
6. Switch to Org1.
7. Update `BASIL-001`.
8. Transfer `BASIL-001` to `Org2MSP`.
9. Try to update as Org1; this should fail.
10. Switch to Org2.
11. Update `BASIL-001`.
12. Read history.
13. Delete as Org2.
14. Reading current state should fail, but history should still exist.
