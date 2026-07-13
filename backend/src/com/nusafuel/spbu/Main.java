package com.nusafuel.spbu;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Main {
        private static final Path FRONTEND = Path.of("frontend").toAbsolutePath().normalize();
    private static final Path DATA_FILE = Path.of("backend", "data", "transactions.csv");
    private static final List<Fuel> FUELS = new ArrayList<>();
    private static final List<Pump> PUMPS = new ArrayList<>();
    private static final List<Transaction> TRANSACTIONS = new ArrayList<>();
    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        seedData();
        loadTransactions();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.createContext("/api/fuels", Main::handleFuels);
        server.createContext("/api/pumps", Main::handlePumps);
        server.createContext("/api/transactions", Main::handleTransactions);
        server.createContext("/api/dashboard", Main::handleDashboard);
        server.createContext("/", Main::serveStatic);
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(1)));
        System.out.println("====================================================");
        System.out.println(" NusaFuel SPBU Management System");
        System.out.println(" Server aktif: http://localhost:" + port);
        System.out.println(" Akun demo: admin/admin123 | operator/operator123");
        System.out.println(" Developed for Edy Gunawan - 2026");
        System.out.println("====================================================");
    }

    private static void seedData() {
        FUELS.add(new Fuel("F90", "Bensin RON 90", "REG-90", 10000, 18500, 24000));
        FUELS.add(new Fuel("F92", "Bensin RON 92", "PLUS-92", 12900, 14200, 20000));
        FUELS.add(new Fuel("F95", "Bensin RON 95", "MAX-95", 14500, 8500, 16000));
        FUELS.add(new Fuel("DB35", "Diesel B35", "DSL-B35", 6800, 16300, 22000));
        FUELS.add(new Fuel("DXP", "Dex Premium", "DEX-PRO", 15400, 7200, 14000));

        PUMPS.add(new Pump("P01", "Dispenser 01", "ACTIVE", List.of("Bensin RON 90", "Bensin RON 92")));
        PUMPS.add(new Pump("P02", "Dispenser 02", "ACTIVE", List.of("Bensin RON 90", "Diesel B35")));
        PUMPS.add(new Pump("P03", "Dispenser 03", "MAINTENANCE", List.of("Bensin RON 95", "Dex Premium")));
        PUMPS.add(new Pump("P04", "Dispenser 04", "ACTIVE", List.of("Bensin RON 92", "Bensin RON 95")));
    }

    private static void handleFuels(HttpExchange exchange) throws IOException {
        cors(exchange);
        try {
            String path = exchange.getRequestURI().getPath();
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                send(exchange, 204, "", "application/json");
            } else if ("GET".equals(exchange.getRequestMethod()) && "/api/fuels".equals(path)) {
                sendJson(exchange, 200, FUELS.stream().map(Fuel::toJson).collect(Collectors.joining(",", "[", "]")));
            } else if ("POST".equals(exchange.getRequestMethod()) && "/api/fuels/stock".equals(path)) {
                String body = readBody(exchange);
                String fuelId = jsonString(body, "fuelId", "");
                double stock = jsonDouble(body, "stock", -1);
                Fuel fuel = findFuel(fuelId);
                fuel.setStock(stock);
                sendJson(exchange, 200, fuel.toJson());
            } else {
                sendJson(exchange, 404, message("Endpoint tidak ditemukan."));
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, message(e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 500, message("Kesalahan server."));
        }
    }

    private static void handlePumps(HttpExchange exchange) throws IOException {
        cors(exchange);
        try {
            String path = exchange.getRequestURI().getPath();
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                send(exchange, 204, "", "application/json");
            } else if ("GET".equals(exchange.getRequestMethod()) && "/api/pumps".equals(path)) {
                sendJson(exchange, 200, PUMPS.stream().map(Pump::toJson).collect(Collectors.joining(",", "[", "]")));
            } else if ("POST".equals(exchange.getRequestMethod()) && "/api/pumps/status".equals(path)) {
                String body = readBody(exchange);
                String pumpId = jsonString(body, "pumpId", "");
                String status = jsonString(body, "status", "");
                Pump pump = findPump(pumpId);
                pump.setStatus(status);
                sendJson(exchange, 200, pump.toJson());
            } else {
                sendJson(exchange, 404, message("Endpoint tidak ditemukan."));
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, message(e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 500, message("Kesalahan server."));
        }
    }

    private static void handleTransactions(HttpExchange exchange) throws IOException {
        cors(exchange);
        try {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                send(exchange, 204, "", "application/json");
                return;
            }
            if ("GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 200, TRANSACTIONS.stream().map(Transaction::toJson).collect(Collectors.joining(",", "[", "]")));
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, message("Metode HTTP tidak didukung."));
                return;
            }

            String body = readBody(exchange);
            String fuelId = jsonString(body, "fuelId", "");
            String pumpId = jsonString(body, "pumpId", "");
            String payment = jsonString(body, "paymentMethod", "");
            String operator = jsonString(body, "operator", "operator");
            String vehicle = jsonString(body, "vehicleNumber", "");
            double liters = jsonDouble(body, "liters", 0);

            Fuel fuel = findFuel(fuelId);
            Pump pump = findPump(pumpId);
            if (!"ACTIVE".equals(pump.status)) throw new IllegalArgumentException("Dispenser tidak aktif.");
            if (liters <= 0) throw new IllegalArgumentException("Volume harus lebih dari 0.");
            if (payment.isBlank()) throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");

            fuel.reduceStock(liters);
            String id = "TRX-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + String.format("%03d", SEQUENCE.getAndIncrement());
            Transaction transaction = new Transaction(id, Instant.now().toString(), operator, fuel.id, fuel.name, pump.id, liters, fuel.price, liters * fuel.price, payment, vehicle);
            TRANSACTIONS.add(0, transaction);
            appendTransaction(transaction);
            sendJson(exchange, 201, transaction.toJson());
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, message(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(exchange, 500, message("Transaksi gagal disimpan."));
        }
    }

    private static void handleDashboard(HttpExchange exchange) throws IOException {
        cors(exchange);
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendJson(exchange, 405, message("Metode HTTP tidak didukung."));
            return;
        }
        String today = LocalDate.now().toString();
        double revenue = TRANSACTIONS.stream().filter(t -> t.timestamp.startsWith(today)).mapToDouble(t -> t.total).sum();
        double liters = TRANSACTIONS.stream().filter(t -> t.timestamp.startsWith(today)).mapToDouble(t -> t.liters).sum();
        long count = TRANSACTIONS.stream().filter(t -> t.timestamp.startsWith(today)).count();
        double stock = FUELS.stream().mapToDouble(f -> f.stock).sum();
        long active = PUMPS.stream().filter(p -> "ACTIVE".equals(p.status)).count();
        String json = "{\"todayRevenue\":" + revenue + ",\"todayLiters\":" + liters + ",\"todayTransactions\":" + count + ",\"totalStock\":" + stock + ",\"activePumps\":" + active + "}";
        sendJson(exchange, 200, json);
    }

    private static void serveStatic(HttpExchange exchange) throws IOException {
        String requestPath = exchange.getRequestURI().getPath();
        if ("/".equals(requestPath)) requestPath = "/index.html";
        Path file = FRONTEND.resolve(requestPath.substring(1)).normalize();
        if (!file.startsWith(FRONTEND) || !Files.exists(file) || Files.isDirectory(file)) {
            send(exchange, 404, "File tidak ditemukan.", "text/plain; charset=UTF-8");
            return;
        }
        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType(file));
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static void loadTransactions() {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            if (!Files.exists(DATA_FILE)) {
                Files.writeString(DATA_FILE, "id,timestamp,operator,fuelId,fuelName,pumpId,liters,price,total,paymentMethod,vehicleNumber\n", StandardCharsets.UTF_8);
                return;
            }
            List<String> lines = Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) continue;
                List<String> c = parseCsv(lines.get(i));
                if (c.size() < 11) continue;
                TRANSACTIONS.add(new Transaction(c.get(0), c.get(1), c.get(2), c.get(3), c.get(4), c.get(5), Double.parseDouble(c.get(6)), Double.parseDouble(c.get(7)), Double.parseDouble(c.get(8)), c.get(9), c.get(10)));
            }
            SEQUENCE.set(Math.max(1, TRANSACTIONS.size() + 1));
        } catch (Exception e) {
            System.err.println("Gagal membaca CSV: " + e.getMessage());
        }
    }

    private static void appendTransaction(Transaction t) throws IOException {
        Files.createDirectories(DATA_FILE.getParent());
        String row = String.join(",", csv(t.id), csv(t.timestamp), csv(t.operator), csv(t.fuelId), csv(t.fuelName), csv(t.pumpId), csv(String.valueOf(t.liters)), csv(String.valueOf(t.price)), csv(String.valueOf(t.total)), csv(t.paymentMethod), csv(t.vehicleNumber)) + System.lineSeparator();
        Files.writeString(DATA_FILE, row, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static Fuel findFuel(String id) {
        return FUELS.stream().filter(f -> f.id.equals(id)).findFirst().orElseThrow(() -> new IllegalArgumentException("Produk BBM tidak ditemukan."));
    }

    private static Pump findPump(String id) {
        return PUMPS.stream().filter(p -> p.id.equals(id)).findFirst().orElseThrow(() -> new IllegalArgumentException("Dispenser tidak ditemukan."));
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static String jsonString(String json, String key, String fallback) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"])*)\\\"").matcher(json);
        return matcher.find() ? matcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : fallback;
    }

    private static double jsonDouble(String json, String key, double fallback) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(json);
        try { return matcher.find() ? Double.parseDouble(matcher.group(1)) : fallback; }
        catch (NumberFormatException e) { return fallback; }
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String message(String text) { return "{\"message\":\"" + escape(text) + "\"}"; }
    private static String csv(String value) { return "\"" + (value == null ? "" : value.replace("\"", "\"\"")) + "\""; }

    private static List<String> parseCsv(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) { result.add(value.toString()); value.setLength(0); }
            else value.append(c);
        }
        result.add(value.toString());
        return result;
    }

    private static void cors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException { send(exchange, status, json, "application/json; charset=UTF-8"); }

    private static void send(HttpExchange exchange, int status, String content, String type) throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
        if (status != 204) exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String contentType(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=UTF-8";
        if (name.endsWith(".css")) return "text/css; charset=UTF-8";
        if (name.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }

    private static class Fuel {
        private final String id, name, code;
        private final double price, capacity;
        private double stock;
        Fuel(String id, String name, String code, double price, double stock, double capacity) { this.id = id; this.name = name; this.code = code; this.price = price; this.stock = stock; this.capacity = capacity; }
        synchronized void setStock(double stock) { if (stock < 0 || stock > capacity) throw new IllegalArgumentException("Stok harus antara 0 dan kapasitas tangki."); this.stock = stock; }
        synchronized void reduceStock(double liters) { if (liters > stock) throw new IllegalArgumentException("Stok BBM tidak mencukupi."); stock -= liters; }
        String toJson() { return "{\"id\":\"" + escape(id) + "\",\"name\":\"" + escape(name) + "\",\"code\":\"" + escape(code) + "\",\"price\":" + price + ",\"stock\":" + stock + ",\"capacity\":" + capacity + "}"; }
    }

    private static class Pump {
        private final String id, name;
        private String status;
        private final List<String> nozzles;
        Pump(String id, String name, String status, List<String> nozzles) { this.id = id; this.name = name; this.status = status; this.nozzles = List.copyOf(nozzles); }
        synchronized void setStatus(String status) { if (!Arrays.asList("ACTIVE", "MAINTENANCE", "OFFLINE").contains(status)) throw new IllegalArgumentException("Status dispenser tidak valid."); this.status = status; }
        String toJson() { String nozzleJson = nozzles.stream().map(n -> "\"" + escape(n) + "\"").collect(Collectors.joining(",", "[", "]")); return "{\"id\":\"" + escape(id) + "\",\"name\":\"" + escape(name) + "\",\"status\":\"" + escape(status) + "\",\"nozzles\":" + nozzleJson + "}"; }
    }

    private static class Transaction {
        private final String id, timestamp, operator, fuelId, fuelName, pumpId, paymentMethod, vehicleNumber;
        private final double liters, price, total;
        Transaction(String id, String timestamp, String operator, String fuelId, String fuelName, String pumpId, double liters, double price, double total, String paymentMethod, String vehicleNumber) { this.id = id; this.timestamp = timestamp; this.operator = operator; this.fuelId = fuelId; this.fuelName = fuelName; this.pumpId = pumpId; this.liters = liters; this.price = price; this.total = total; this.paymentMethod = paymentMethod; this.vehicleNumber = vehicleNumber == null ? "" : vehicleNumber; }
        String toJson() { return "{\"id\":\"" + escape(id) + "\",\"timestamp\":\"" + escape(timestamp) + "\",\"operator\":\"" + escape(operator) + "\",\"fuelId\":\"" + escape(fuelId) + "\",\"fuelName\":\"" + escape(fuelName) + "\",\"pumpId\":\"" + escape(pumpId) + "\",\"liters\":" + liters + ",\"price\":" + price + ",\"total\":" + total + ",\"paymentMethod\":\"" + escape(paymentMethod) + "\",\"vehicleNumber\":\"" + escape(vehicleNumber) + "\"}"; }
    }
}
