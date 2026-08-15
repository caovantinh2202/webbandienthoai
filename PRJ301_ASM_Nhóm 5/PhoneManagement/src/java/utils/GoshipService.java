package utils;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONArray;
import org.json.JSONObject;

public class GoshipService {

    private static final BigDecimal DEFAULT_FEE = new BigDecimal("30000");

    public boolean isConfigured() {
        return IntegrationConfig.has("goship.baseUrl") && IntegrationConfig.has("goship.accessToken");
    }

    public BigDecimal defaultFee() {
        return DEFAULT_FEE;
    }

    public GoshipRate quote(String provinceName, String districtName, String wardName, String addressLine,
            BigDecimal codAmount) {
        return quote(provinceName, districtName, wardName, addressLine, codAmount, codAmount);
    }

    public GoshipRate quote(String provinceName, String districtName, String wardName, String addressLine,
            BigDecimal codAmount, BigDecimal declaredAmount) {
        return quoteOptions(provinceName, districtName, wardName, addressLine, codAmount, declaredAmount).get(0);
    }

    public List<GoshipRate> quoteOptions(String provinceName, String districtName, String wardName, String addressLine,
            BigDecimal codAmount, BigDecimal declaredAmount) {
        return quoteOptionsByCodes("", "", "", provinceName, districtName, wardName, addressLine, codAmount, declaredAmount);
    }

    public List<GoshipRate> quoteOptionsByCodes(String cityID, String districtID, String wardID, String provinceName,
            String districtName, String wardName, String addressLine, BigDecimal codAmount, BigDecimal declaredAmount) {
        if (!isConfigured()) {
            return fallbackRates();
        }
        try {
            String toCityID = usableLocationCode(cityID) ? cityID.trim() : findCityID(provinceName);
            String toDistrictID = usableLocationCode(districtID) ? districtID.trim() : findDistrictID(toCityID, districtName);
            String toWardID = usableLocationCode(wardID) ? wardID.trim() : findWardID(toDistrictID, wardName);

            JSONObject payload = new JSONObject();
            JSONObject shipment = new JSONObject();
            shipment.put("address_from", address(IntegrationConfig.get("goship.pickupCityId"),
                    IntegrationConfig.get("goship.pickupDistrictId"), IntegrationConfig.get("goship.pickupWardId"),
                    IntegrationConfig.get("goship.pickupAddress")));
            shipment.put("address_to", address(toCityID, toDistrictID, toWardID, addressLine));
            shipment.put("parcel", parcel(codAmount, declaredAmount));
            payload.put("shipment", shipment);

            JSONObject response = post("/rates", payload);
            JSONArray data = response.optJSONArray("data");
            if (data == null || data.length() == 0) {
                return fallbackRates();
            }
            List<GoshipRate> rates = new ArrayList<>();
            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.getJSONObject(i);
                rates.add(GoshipRate.fromJson(item));
            }
            rates.sort(Comparator.comparing(GoshipRate::getTotalFee));
            return rates;
        } catch (RuntimeException | IOException ex) {
            return fallbackRates();
        }
    }

    public GoshipRate findSelectedRateByCodes(String cityID, String districtID, String wardID, String provinceName,
            String districtName, String wardName, String addressLine, BigDecimal codAmount, BigDecimal declaredAmount,
            String selectedRateID) {
        List<GoshipRate> rates = quoteOptionsByCodes(cityID, districtID, wardID, provinceName, districtName, wardName,
                addressLine, codAmount, declaredAmount);
        if (selectedRateID != null && !selectedRateID.trim().isEmpty()) {
            for (GoshipRate rate : rates) {
                if (selectedRateID.trim().equals(rate.getRateID())) {
                    return rate;
                }
            }
        }
        return rates.get(0);
    }

    public GoshipRate findSelectedRate(String provinceName, String districtName, String wardName, String addressLine,
            BigDecimal codAmount, BigDecimal declaredAmount, String selectedRateID) {
        return findSelectedRateByCodes("", "", "", provinceName, districtName, wardName, addressLine,
                codAmount, declaredAmount, selectedRateID);
    }

    public JSONArray cities() {
        return locationData("/cities", fallbackCities());
    }

    public JSONArray districts(String cityID) {
        String safeCityID = cityID == null ? "" : cityID.trim();
        if (safeCityID.startsWith("fallback_")) {
            return fallbackDistricts(safeCityID);
        }
        return locationData("/cities/" + safeCityID + "/districts", fallbackDistricts(safeCityID));
    }

    public JSONArray wards(String districtID) {
        String safeDistrictID = districtID == null ? "" : districtID.trim();
        if (safeDistrictID.startsWith("fallback_")) {
            return fallbackWards(safeDistrictID);
        }
        return locationData("/districts/" + safeDistrictID + "/wards", fallbackWards(safeDistrictID));
    }

    public ShipmentResult createShipment(ShipmentDraft draft) {
        if (!isConfigured()) {
            return ShipmentResult.failed("Goship chua duoc cau hinh.");
        }
        try {
            String toCityID = findCityID(draft.provinceName);
            String toDistrictID = findDistrictID(toCityID, draft.districtName);
            String toWardID = findWardID(toDistrictID, draft.wardName);
            GoshipRate rate = quote(draft.provinceName, draft.districtName, draft.wardName, draft.addressLine,
                    draft.codAmount);

            JSONObject payload = new JSONObject();
            JSONObject shipment = new JSONObject();
            shipment.put("rate", rate.getRateID());
            shipment.put("payer", 1);
            shipment.put("is_recall", 0);
            shipment.put("order_id", draft.orderCode);
            shipment.put("metadata", new JSONObject().put("orderID", draft.orderID).put("orderCode", draft.orderCode));
            shipment.put("address_from", addressWithContact(IntegrationConfig.get("goship.pickupCityId"),
                    IntegrationConfig.get("goship.pickupDistrictId"), IntegrationConfig.get("goship.pickupWardId"),
                    IntegrationConfig.get("goship.pickupAddress"),
                    IntegrationConfig.get("goship.shopName"), IntegrationConfig.get("goship.shopPhone")));
            shipment.put("address_to", addressWithContact(toCityID, toDistrictID, toWardID, draft.addressLine,
                    draft.receiverName, draft.receiverPhone));
            shipment.put("parcel", parcel(draft.codAmount, draft.orderAmount));
            payload.put("shipment", shipment);

            JSONObject response = post("/shipments", payload);
            JSONObject data = response.optJSONObject("data");
            if (data == null) {
                return ShipmentResult.failed(response.toString());
            }
            return ShipmentResult.fromJson(data, response.toString());
        } catch (RuntimeException | IOException ex) {
            return ShipmentResult.failed(ex.getMessage());
        }
    }

    public boolean verifyWebhook(HttpServletRequest request, String rawBody) {
        String signature = request.getHeader("x-goship-hmac-sha256");
        if (signature == null || signature.trim().isEmpty() || !IntegrationConfig.has("goship.clientSecret")) {
            return false;
        }
        String secret = IntegrationConfig.get("goship.clientSecret");
        String hex = hmacSha256(secret, rawBody, false);
        String base64 = hmacSha256(secret, rawBody, true);
        return constantTimeEquals(signature.trim(), hex) || constantTimeEquals(signature.trim(), base64);
    }

    private JSONObject address(String cityID, String districtID, String wardID, String street) {
        JSONObject address = new JSONObject();
        address.put("city", cityID);
        address.put("district", districtID);
        if (wardID != null && !wardID.isEmpty()) {
            address.put("ward", wardID);
        }
        address.put("street", street == null || street.trim().isEmpty() ? "Aura Mobile" : street.trim());
        return address;
    }

    private JSONObject addressWithContact(String cityID, String districtID, String wardID, String street,
            String name, String phone) {
        JSONObject address = address(cityID, districtID, wardID, street);
        address.put("name", name == null || name.trim().isEmpty() ? "Aura Mobile" : name.trim());
        address.put("phone", phone == null || phone.trim().isEmpty() ? "0900000000" : phone.trim());
        return address;
    }

    private JSONObject parcel(BigDecimal codAmount, BigDecimal declaredAmount) {
        int weight = parseInt(IntegrationConfig.get("goship.defaultWeight"), 500);
        BigDecimal cod = codAmount == null ? BigDecimal.ZERO : codAmount;
        BigDecimal amount = declaredAmount == null || declaredAmount.compareTo(BigDecimal.ZERO) <= 0 ? cod : declaredAmount;
        return new JSONObject()
                .put("cod", cod.setScale(0, RoundingMode.HALF_UP).intValue())
                .put("amount", amount.setScale(0, RoundingMode.HALF_UP).intValue())
                .put("weight", weight)
                .put("width", 10)
                .put("height", 10)
                .put("length", 10);
    }

    private String findCityID(String provinceName) throws IOException {
        JSONArray cities = get("/cities").getJSONArray("data");
        return findLocationID(cities, provinceName, "Khong tim thay tinh/thanh tren Goship.");
    }

    private String findDistrictID(String cityID, String districtName) throws IOException {
        JSONArray districts = get("/cities/" + cityID + "/districts").getJSONArray("data");
        return findLocationID(districts, districtName, "Khong tim thay quan/huyen tren Goship.");
    }

    private String findWardID(String districtID, String wardName) throws IOException {
        JSONArray wards = get("/districts/" + districtID + "/wards").getJSONArray("data");
        return findLocationID(wards, wardName, "Khong tim thay phuong/xa tren Goship.");
    }

    private String findLocationID(JSONArray data, String name, String message) {
        String normalizedNeedle = normalizeLocation(name);
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.getJSONObject(i);
            String normalizedName = normalizeLocation(item.optString("name"));
            if (normalizedName.contains(normalizedNeedle) || normalizedNeedle.contains(normalizedName)) {
                return String.valueOf(item.get("id"));
            }
        }
        if (data.length() > 0) {
            return String.valueOf(data.getJSONObject(0).get("id"));
        }
        throw new IllegalArgumentException(message);
    }

    private String normalizeLocation(String value) {
        String normalized = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replace("tp.", "")
                .replace("thanh pho", "")
                .replace("quan", "")
                .replace("huyen", "")
                .replace("thi xa", "")
                .replace("phuong", "")
                .replace("xa", "")
                .replaceAll("[^a-z0-9]", "");
        return normalized.trim();
    }

    private boolean usableLocationCode(String value) {
        String safe = value == null ? "" : value.trim();
        return !safe.isEmpty() && !safe.startsWith("fallback_");
    }

    private JSONObject get(String path) throws IOException {
        HttpURLConnection connection = open(path, "GET");
        return readJson(connection);
    }

    private JSONObject post(String path, JSONObject payload) throws IOException {
        HttpURLConnection connection = open(path, "POST");
        connection.setDoOutput(true);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(payload.toString().getBytes(StandardCharsets.UTF_8));
        }
        return readJson(connection);
    }

    private HttpURLConnection open(String path, String method) throws IOException {
        String baseUrl = IntegrationConfig.get("goship.baseUrl");
        HttpURLConnection connection = (HttpURLConnection) new URL(baseUrl + path).openConnection();
        connection.setRequestMethod(method);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + IntegrationConfig.get("goship.accessToken"));
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(15000);
        return connection;
    }

    private JSONObject readJson(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        InputStream inputStream = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }
        if (status < 200 || status >= 300) {
            throw new IOException("Goship API error: " + response);
        }
        return new JSONObject(response.toString());
    }

    private String hmacSha256(String secret, String data, boolean base64) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            if (base64) {
                return java.util.Base64.getEncoder().encodeToString(bytes);
            }
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte value : bytes) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot create Goship signature", ex);
        }
    }

    private boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null || left.length() != right.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < left.length(); i++) {
            result |= left.charAt(i) ^ right.charAt(i);
        }
        return result == 0;
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private JSONArray locationData(String path, JSONArray fallback) {
        if (!isConfigured()) {
            return fallback;
        }
        try {
            JSONArray data = get(path).optJSONArray("data");
            return data == null || data.length() == 0 ? fallback : data;
        } catch (RuntimeException | IOException ex) {
            return fallback;
        }
    }

    private JSONArray fallbackCities() {
        return new JSONArray()
                .put(location("100000", "Hà Nội"))
                .put(location("700000", "Hồ Chí Minh"))
                .put(location("500000", "Đà Nẵng"))
                .put(location("790000", "Bà Rịa - Vũng Tàu"));
    }

    private JSONArray fallbackDistricts(String cityID) {
        if ("700000".equals(cityID) || "fallback_hcm".equals(cityID)) {
            return new JSONArray()
                    .put(location("701000", "Quận 1"))
                    .put(location("703000", "Quận 3"))
                    .put(location("721000", "Quận Tân Bình"));
        }
        if ("500000".equals(cityID) || "fallback_danang".equals(cityID)) {
            return new JSONArray()
                    .put(location("501000", "Quận Hải Châu"))
                    .put(location("502000", "Quận Sơn Trà"));
        }
        if ("790000".equals(cityID)) {
            return new JSONArray()
                    .put(location("790700", "Huyện Châu Đức"))
                    .put(location("790800", "Huyện Đất Đỏ"))
                    .put(location("790400", "Huyện Long Điền"));
        }
        return new JSONArray()
                .put(location("103000", "Nam Từ Liêm"))
                .put(location("105000", "Cầu Giấy"))
                .put(location("101000", "Ba Đình"));
    }

    private JSONArray fallbackWards(String districtID) {
        if ("105000".equals(districtID) || "fallback_hanoi_caugiay".equals(districtID)) {
            return new JSONArray()
                    .put(location("12528", "Dịch Vọng"))
                    .put(location("12532", "Mai Dịch"));
        }
        if ("701000".equals(districtID) || "fallback_hcm_q1".equals(districtID)) {
            return new JSONArray()
                    .put(location("26734", "Bến Nghé"))
                    .put(location("26740", "Bến Thành"));
        }
        if ("501000".equals(districtID) || "fallback_danang_haichau".equals(districtID)) {
            return new JSONArray()
                    .put(location("20194", "Thạch Thang"))
                    .put(location("20195", "Hải Châu I"));
        }
        if ("790700".equals(districtID)) {
            return new JSONArray()
                    .put(location("26548", "Xã Bàu Chinh"))
                    .put(location("26542", "Xã Bình Ba"))
                    .put(location("26545", "Xã Bình Giã"));
        }
        return new JSONArray()
                .put(location("12508", "Mỹ Đình 1"))
                .put(location("12509", "Phú Đô"))
                .put(location("12510", "Mễ Trì"));
    }

    private JSONObject location(String id, String name) {
        return new JSONObject().put("id", id).put("name", name);
    }

    private List<GoshipRate> fallbackRates() {
        List<GoshipRate> rates = new ArrayList<>();
        rates.add(GoshipRate.option("internal_economy", "Aura Mobile Delivery", "internal",
                "Tiết kiệm", "Dự kiến 3-5 ngày", new BigDecimal("22000"), true));
        rates.add(GoshipRate.option("internal_standard", "Aura Mobile Delivery", "internal",
                "Tiêu chuẩn", "Dự kiến 2-4 ngày", DEFAULT_FEE, true));
        rates.add(GoshipRate.option("internal_fast", "Aura Mobile Delivery", "internal",
                "Giao nhanh", "Dự kiến 1-2 ngày", new BigDecimal("45000"), true));
        rates.sort(Comparator.comparing(GoshipRate::getTotalFee));
        return rates;
    }

    public static class GoshipRate {
        private String rateID;
        private String carrierName;
        private String carrierShortName;
        private String serviceName;
        private String expected;
        private BigDecimal totalFee;
        private boolean fallback;

        static GoshipRate fromJson(JSONObject item) {
            GoshipRate rate = new GoshipRate();
            rate.rateID = item.optString("id");
            rate.carrierName = item.optString("carrier_name", "Goship");
            rate.carrierShortName = item.optString("carrier_short_name", "goship");
            rate.serviceName = item.optString("service", "Tieu chuan");
            rate.expected = item.optString("expected", "");
            rate.totalFee = new BigDecimal(item.optInt("total_fee", DEFAULT_FEE.intValue()));
            if (rate.rateID == null || rate.rateID.trim().isEmpty()) {
                rate.rateID = (rate.carrierShortName + "_" + rate.serviceName + "_" + rate.totalFee)
                        .toLowerCase()
                        .replaceAll("[^a-z0-9]+", "_");
            }
            return rate;
        }

        static GoshipRate fallback(BigDecimal fee) {
            return option("internal_standard", "Internal Delivery", "internal", "Standard Delivery", "", fee, true);
        }

        static GoshipRate option(String rateID, String carrierName, String carrierShortName, String serviceName,
                String expected, BigDecimal totalFee, boolean fallback) {
            GoshipRate rate = new GoshipRate();
            rate.rateID = rateID == null ? "" : rateID;
            rate.carrierName = carrierName == null ? "Internal Delivery" : carrierName;
            rate.carrierShortName = carrierShortName == null ? "internal" : carrierShortName;
            rate.serviceName = serviceName == null ? "Standard Delivery" : serviceName;
            rate.expected = expected == null ? "" : expected;
            rate.totalFee = totalFee == null ? DEFAULT_FEE : totalFee;
            rate.fallback = fallback;
            return rate;
        }

        public String getRateID() {
            return rateID;
        }

        public String getCarrierName() {
            return carrierName;
        }

        public String getCarrierShortName() {
            return carrierShortName;
        }

        public String getServiceName() {
            return serviceName;
        }

        public String getExpected() {
            return expected;
        }

        public BigDecimal getTotalFee() {
            return totalFee;
        }

        public boolean isFallback() {
            return fallback;
        }
    }

    public static class ShipmentDraft {
        public int orderID;
        public String orderCode;
        public String receiverName;
        public String receiverPhone;
        public String provinceName;
        public String districtName;
        public String wardName;
        public String addressLine;
        public BigDecimal codAmount;
        public BigDecimal orderAmount;
    }

    public static class ShipmentResult {
        public boolean success;
        public String shipmentID;
        public String orderCode;
        public String trackingNumber;
        public String carrierName;
        public String carrierShortName;
        public String statusCode;
        public String statusText;
        public BigDecimal fee;
        public String rawResponse;
        public String errorMessage;

        static ShipmentResult fromJson(JSONObject data, String rawResponse) {
            ShipmentResult result = new ShipmentResult();
            result.success = true;
            result.shipmentID = data.optString("id", data.optString("shipment_id"));
            result.orderCode = data.optString("order_code", data.optString("code"));
            result.trackingNumber = data.optString("tracking_number");
            result.carrierName = data.optString("carrier");
            result.carrierShortName = data.optString("carrier_short_name");
            result.statusCode = data.optString("shipment_status");
            result.statusText = translateShipmentStatus(data.optString("shipment_status_txt", "Created"));
            result.fee = new BigDecimal(data.optInt("fee", 0));
            result.rawResponse = rawResponse;
            return result;
        }

        static ShipmentResult failed(String message) {
            ShipmentResult result = new ShipmentResult();
            result.success = false;
            result.statusText = "Không tạo được vận đơn Goship";
            result.errorMessage = message;
            result.rawResponse = message;
            return result;
        }

        private static String translateShipmentStatus(String statusText) {
            if (statusText == null || statusText.isBlank()) {
                return "Đã tạo vận đơn";
            }
            switch (statusText.trim().toLowerCase()) {
                case "created":
                    return "Đã tạo vận đơn";
                case "picking":
                case "picking up":
                case "picking_up":
                    return "Đang lấy hàng";
                case "delivering":
                case "shipping":
                    return "Đang giao hàng";
                case "delivered":
                    return "Đã giao hàng";
                case "cancelled":
                case "canceled":
                    return "Đã hủy";
                case "failed":
                    return "Giao hàng thất bại";
                case "returned":
                case "returning":
                    return "Đang hoàn hàng";
                default:
                    return statusText;
            }
        }
    }
}
