/*
 * SPDX-License-Identifier: Apache-2.0
 */

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import org.hyperledger.fabric.client.Contract;
import org.hyperledger.fabric.client.Gateway;
import org.hyperledger.fabric.client.identity.Identities;
import org.hyperledger.fabric.client.identity.Signers;
import org.hyperledger.fabric.client.identity.X509Identity;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;

import io.grpc.ChannelCredentials;
import io.grpc.Grpc;
import io.grpc.ManagedChannel;
import io.grpc.TlsChannelCredentials;

public final class App {
    private static final Path DEFAULT_TEST_NETWORK = Paths.get("..", "fabric-samples", "test-network");
    private static final Path PATH_TO_TEST_NETWORK = Paths.get(
            System.getenv().getOrDefault("PATH_TO_TEST_NETWORK", DEFAULT_TEST_NETWORK.toString()));
    private static final String CHANNEL_NAME = System.getenv().getOrDefault("CHANNEL_NAME", "mychannel");
    private static final String CHAINCODE_NAME = System.getenv().getOrDefault("CHAINCODE_NAME", "basil");

    private final Gson gson = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private final Scanner scanner = new Scanner(System.in);

    private OrgConfig currentOrg = OrgConfig.org1();
    private ManagedChannel channel;
    private Gateway gateway;
    private Contract contract;

    public static void main(final String[] args) throws Exception {
        new App().run();
    }

    private void run() throws Exception {
        connect(currentOrg);
        try {
            while (true) {
                printMenu();
                String choice = read("Choose: ");

                try {
                    if ("0".equals(choice)) {
                        return;
                    }
                    handle(choice);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } finally {
            close();
            scanner.close();
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Basil Tracking App ===");
        System.out.println("Current organization: " + currentOrg.mspId + " (" + currentOrg.name + ")");
        System.out.println("1. Switch organization");
        System.out.println("2. Create tracking");
        System.out.println("3. Update tracking");
        System.out.println("4. Transfer tracking");
        System.out.println("5. Delete tracking");
        System.out.println("6. Get actual tracking");
        System.out.println("7. Get history");
        System.out.println("8. Get all tracking");
        System.out.println("9. Who am I");
        System.out.println("0. Exit");
    }

    private void handle(final String choice) throws Exception {
        switch (choice) {
            case "1":
                switchOrganization();
                break;
            case "2":
                createTracking();
                break;
            case "3":
                updateTracking();
                break;
            case "4":
                transferTracking();
                break;
            case "5":
                deleteTracking();
                break;
            case "6":
                evaluate("GetActualTracking", readQr());
                break;
            case "7":
                evaluate("GetHistory", readQr());
                break;
            case "8":
                evaluate("GetAllTracking");
                break;
            case "9":
                evaluate("WhoAmI");
                break;
            default:
                System.out.println("Unknown choice");
        }
    }

    private void switchOrganization() throws Exception {
        System.out.println("1. Org1MSP - Pittaluga & fratelli");
        System.out.println("2. Org2MSP - Supermarket");
        String choice = read("Choose organization: ");

        if ("1".equals(choice)) {
            currentOrg = OrgConfig.org1();
        } else if ("2".equals(choice)) {
            currentOrg = OrgConfig.org2();
        } else {
            System.out.println("Unknown organization");
            return;
        }

        connect(currentOrg);
        System.out.println("Connected as " + currentOrg.mspId);
    }

    private void createTracking() throws Exception {
        String qr = readQr();
        String extraInfo = read("Initial basil status: ");
        submit("CreateTracking", qr, extraInfo);
    }

    private void updateTracking() throws Exception {
        String qr = readQr();
        String status = read("New basil status: ");
        String gps = read("GPS position: ");
        submit("UpdateTracking", qr, status, gps);
    }

    private void transferTracking() throws Exception {
        String qr = readQr();
        System.out.println("1. Org1MSP");
        System.out.println("2. Org2MSP");
        String choice = read("New owner: ");
        String newOwner = "2".equals(choice) ? "Org2MSP" : "Org1MSP";
        submit("TransferTracking", qr, newOwner);
    }

    private void deleteTracking() throws Exception {
        submit("DeleteTracking", readQr());
    }

    private void submit(final String name, final String... args) throws Exception {
        byte[] result = contract.submitTransaction(name, args);
        printResult(result);
    }

    private void evaluate(final String name, final String... args) throws Exception {
        byte[] result = contract.evaluateTransaction(name, args);
        printResult(result);
    }

    private void printResult(final byte[] result) {
        String text = new String(result, StandardCharsets.UTF_8);
        try {
            System.out.println(prettyJson(text));
        } catch (Exception e) {
            System.out.println(text);
        }
    }

    private String prettyJson(final String json) {
        return gson.toJson(JsonParser.parseString(json));
    }

    private String readQr() {
        return read("QR: ");
    }

    private String read(final String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private void connect(final OrgConfig org) throws Exception {
        close();

        ChannelCredentials credentials = TlsChannelCredentials.newBuilder()
                .trustManager(PATH_TO_TEST_NETWORK.resolve(org.tlsCertPath).toFile())
                .build();

        channel = Grpc.newChannelBuilder(org.peerEndpoint, credentials)
                .overrideAuthority(org.overrideAuth)
                .build();

        gateway = Gateway.newInstance()
                .identity(new X509Identity(org.mspId,
                        Identities.readX509Certificate(
                                Files.newBufferedReader(PATH_TO_TEST_NETWORK.resolve(org.certPath)))))
                .signer(Signers.newPrivateKeySigner(
                        Identities.readPrivateKey(
                                Files.newBufferedReader(Files.list(PATH_TO_TEST_NETWORK.resolve(org.keyDirPath))
                                        .findFirst().orElseThrow()))))
                .connection(channel)
                .evaluateOptions(options -> options.withDeadlineAfter(5, TimeUnit.SECONDS))
                .endorseOptions(options -> options.withDeadlineAfter(15, TimeUnit.SECONDS))
                .submitOptions(options -> options.withDeadlineAfter(5, TimeUnit.SECONDS))
                .commitStatusOptions(options -> options.withDeadlineAfter(1, TimeUnit.MINUTES))
                .connect();

        contract = gateway.getNetwork(CHANNEL_NAME).getContract(CHAINCODE_NAME);
    }

    private void close() throws InterruptedException {
        if (gateway != null) {
            gateway.close();
            gateway = null;
        }
        if (channel != null) {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
            channel = null;
        }
    }

    private static final class OrgConfig {
        private final String name;
        private final String mspId;
        private final String peerEndpoint;
        private final String overrideAuth;
        private final Path tlsCertPath;
        private final Path certPath;
        private final Path keyDirPath;

        private OrgConfig(final String name, final String mspId, final String peerEndpoint,
                          final String overrideAuth, final String orgDomain, final String user) {
            this.name = name;
            this.mspId = mspId;
            this.peerEndpoint = peerEndpoint;
            this.overrideAuth = overrideAuth;
            this.tlsCertPath = Paths.get("organizations", "peerOrganizations", orgDomain,
                    "peers", overrideAuth, "tls", "ca.crt");
            this.certPath = Paths.get("organizations", "peerOrganizations", orgDomain,
                    "users", user, "msp", "signcerts", "cert.pem");
            this.keyDirPath = Paths.get("organizations", "peerOrganizations", orgDomain,
                    "users", user, "msp", "keystore");
        }

        private static OrgConfig org1() {
            return new OrgConfig("Pittaluga & fratelli", "Org1MSP", "localhost:7051",
                    "peer0.org1.example.com", "org1.example.com", "User1@org1.example.com");
        }

        private static OrgConfig org2() {
            return new OrgConfig("Supermarket", "Org2MSP", "localhost:9051",
                    "peer0.org2.example.com", "org2.example.com", "User1@org2.example.com");
        }
    }
}
