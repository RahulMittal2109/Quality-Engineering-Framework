package com.framework.tests.support;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ApiTestCaseWorkbookGenerator {
    private static final String API_BASE = "https://api.eventhub.rahulshettyacademy.com/api";
    private static final String JSON_HEADERS = "Content-Type: application/json\nAccept: application/json";
    private static final String[] COLUMNS = {
            "Test Case ID", "Test Priority", "Module / Feature", "Description", "Pre-conditions",
            "HTTP Method", "API Endpoint (URL)", "Headers", "Request Payload", "Test Steps",
            "Expected Status Code", "Expected Response", "Actual Status Code", "Actual Response",
            "Status (Pass/Fail/Skip/Not Executed)"
    };

    private ApiTestCaseWorkbookGenerator() {
    }

    public static void main(String[] args) throws IOException {
        Path output = args.length == 0 ? Path.of("docs", "API_Test_Cases.xlsx") : Path.of(args[0]);
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            createReadMeSheet(workbook);
            createTestCasesSheet(workbook);
            try (OutputStream stream = Files.newOutputStream(output)) {
                workbook.write(stream);
            }
        }
    }

    private static void createTestCasesSheet(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("API Test Cases");
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setWrapText(true);
        var headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);

        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setVerticalAlignment(VerticalAlignment.TOP);
        dataStyle.setWrapText(true);

        Row header = sheet.createRow(0);
        for (int column = 0; column < COLUMNS.length; column++) {
            Cell cell = header.createCell(column);
            cell.setCellValue(COLUMNS[column]);
            cell.setCellStyle(headerStyle);
        }
        header.setHeightInPoints(34);

        List<String[]> testCases = testCases();
        for (int rowIndex = 0; rowIndex < testCases.size(); rowIndex++) {
            Row row = sheet.createRow(rowIndex + 1);
            String[] values = testCases.get(rowIndex);
            for (int column = 0; column < COLUMNS.length; column++) {
                Cell cell = row.createCell(column);
                cell.setCellValue(values[column]);
                cell.setCellStyle(dataStyle);
            }
            row.setHeightInPoints(92);
        }

        int[] widths = {16, 12, 19, 44, 46, 13, 60, 38, 48, 62, 22, 56, 18, 56, 34};
        for (int column = 0; column < widths.length; column++) {
            sheet.setColumnWidth(column, widths[column] * 256);
        }
        sheet.createFreezePane(0, 1);
        sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(
                0, testCases.size(), 0, COLUMNS.length - 1));
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setFitWidth((short) 1);
        sheet.setFitToPage(true);

        DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        DataValidationConstraint statusConstraint = validationHelper.createExplicitListConstraint(
                new String[]{"Pass", "Fail", "Skip", "Not Executed"});
        CellRangeAddressList statusCells = new CellRangeAddressList(1, testCases.size(), 14, 14);
        DataValidation statusValidation = validationHelper.createValidation(statusConstraint, statusCells);
        statusValidation.setShowErrorBox(true);
        sheet.addValidationData(statusValidation);
    }

    private static void createReadMeSheet(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("Read Me");
        String[][] notes = {
                {"EventHub API Test Cases", "Generated from the EventHub OpenAPI 3.0 specification."},
                {"API documentation", "https://api.eventhub.rahulshettyacademy.com/api/docs/"},
                {"Production API base", API_BASE},
                {"Development API base", "http://localhost:3001/api"},
                {"Execution status", "Cases are marked Not Executed; no API requests were sent while generating this workbook."},
                {"Credentials", "Use ${VALID_USER_EMAIL}/${VALID_USER_PASSWORD} and ${INVALID_USER_EMAIL}/${INVALID_USER_PASSWORD} placeholders. Never store real credentials in this workbook."},
                {"Mutating tests", "Register/create/update/delete positive cases must run against a local test API. The framework requires API_ALLOW_MUTATIONS=true and a localhost api.url."},
                {"Negative health/config routes", "OpenAPI documents only the successful GET routes. Unknown-route 404 cases are conventional routing checks, not explicit OpenAPI response contracts."},
                {"Status values", "Pass, Fail, Skip, or Not Executed. Actual Status Code and Actual Response remain blank until a test execution is recorded."},
                {"Postman", "Not required: the framework already uses Rest Assured clients and TestNG suites. Do not share account credentials with the framework."}
        };
        CellStyle labelStyle = workbook.createCellStyle();
        labelStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        labelStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        labelStyle.setVerticalAlignment(VerticalAlignment.TOP);
        labelStyle.setWrapText(true);
        var boldFont = workbook.createFont();
        boldFont.setBold(true);
        labelStyle.setFont(boldFont);

        CellStyle valueStyle = workbook.createCellStyle();
        valueStyle.setVerticalAlignment(VerticalAlignment.TOP);
        valueStyle.setWrapText(true);

        for (int rowIndex = 0; rowIndex < notes.length; rowIndex++) {
            Row row = sheet.createRow(rowIndex);
            Cell label = row.createCell(0);
            label.setCellValue(notes[rowIndex][0]);
            label.setCellStyle(labelStyle);
            Cell value = row.createCell(1);
            value.setCellValue(notes[rowIndex][1]);
            value.setCellStyle(valueStyle);
            row.setHeightInPoints(38);
        }
        sheet.setColumnWidth(0, 28 * 256);
        sheet.setColumnWidth(1, 120 * 256);
        sheet.createFreezePane(0, 1);
    }

    private static List<String[]> testCases() {
        List<String[]> rows = new ArrayList<>();

        add(rows, "AUTH-001", "P1", "Auth - Register", "Register a new user with valid email and password.",
                "Local API only; API_ALLOW_MUTATIONS=true; use a unique synthetic email.",
                "POST", API_BASE + "/auth/register", JSON_HEADERS,
                "{\"email\":\"api-test-${UUID}@example.test\",\"password\":\"StrongTest@123\"}",
                "1. Send the valid registration payload.\n2. Verify HTTP 201 and success=true.\n3. Verify token and user details are returned.",
                "201", "{\"success\":true,\"token\":\"<non-empty JWT>\",\"user\":{\"id\":\"<number>\",\"email\":\"<submitted email>\"}}");
        add(rows, "AUTH-002", "P1", "Auth - Register", "Reject malformed email and password shorter than the documented minimum.",
                "No account should be created; use synthetic invalid data.",
                "POST", API_BASE + "/auth/register", JSON_HEADERS,
                "{\"email\":\"not-an-email\",\"password\":\"123\"}",
                "1. Submit invalid registration data.\n2. Verify HTTP 400.\n3. Verify success=false and validation details identify invalid input.",
                "400", "{\"success\":false,\"error\":\"Validation failed\",\"details\":[{\"field\":\"email|password\",\"message\":\"<validation message>\"}]}");
        add(rows, "AUTH-003", "P1", "Auth - Login", "Log in using a valid account and return a bearer token.",
                "ValidUser worksheet contains a valid test account; keep workbook values out of reports.",
                "POST", API_BASE + "/auth/login", JSON_HEADERS,
                "{\"email\":\"${VALID_USER_EMAIL}\",\"password\":\"${VALID_USER_PASSWORD}\"}",
                "1. Read credentials from the ValidUser worksheet.\n2. Send the login request.\n3. Verify HTTP 200, success=true, token, and user object.",
                "200", "{\"success\":true,\"token\":\"<non-empty JWT>\",\"user\":{\"id\":\"<number>\",\"email\":\"<account email>\"}}");
        add(rows, "AUTH-004", "P1", "Auth - Login", "Reject invalid credentials.",
                "InvalidUser worksheet contains negative test credentials.",
                "POST", API_BASE + "/auth/login", JSON_HEADERS,
                "{\"email\":\"${INVALID_USER_EMAIL}\",\"password\":\"${INVALID_USER_PASSWORD}\"}",
                "1. Read credentials from the InvalidUser worksheet.\n2. Send the login request.\n3. Verify a documented client error and success=false.",
                "400 or 404", "{\"success\":false,\"error\":\"Invalid credentials or user not found\"}");
        add(rows, "AUTH-005", "P1", "Auth - Token validation", "Return the current user for a valid bearer token.",
                "Obtain token from a successful login in AUTH-003; do not log the token.",
                "GET", API_BASE + "/auth/me", "Accept: application/json\nAuthorization: Bearer ${VALID_LOGIN_TOKEN}",
                "No request body.",
                "1. Log in with a valid test account.\n2. Set Authorization: Bearer <token>.\n3. Call the current-user endpoint and verify the identity.",
                "200", "{\"success\":true,\"user\":{\"userId\":\"<number>\",\"email\":\"<account email>\"}}");
        add(rows, "AUTH-006", "P1", "Auth - Token validation", "Reject a request when the bearer token is missing.",
                "No Authorization header is sent.",
                "GET", API_BASE + "/auth/me", "Accept: application/json",
                "No request body.",
                "1. Call the current-user endpoint without Authorization.\n2. Verify HTTP 401 and success=false.",
                "401", "{\"success\":false,\"error\":\"Unauthorized\"}");
        add(rows, "AUTH-007", "P1", "Auth - Token validation", "Reject a malformed or expired bearer token.",
                "Use a fabricated token; no real token is required.",
                "GET", API_BASE + "/auth/me", "Accept: application/json\nAuthorization: Bearer invalid-token",
                "No request body.",
                "1. Send a fabricated bearer token.\n2. Verify HTTP 401 and success=false.",
                "401", "{\"success\":false,\"error\":\"Unauthorized\"}");

        add(rows, "EVT-001", "P1", "Events - List", "List events and validate pagination metadata.",
                "API is available; read-only request.",
                "GET", API_BASE + "/events?page=1&limit=5", "Accept: application/json",
                "No request body.",
                "1. Request page 1 with limit 5.\n2. Verify success=true, data is an array, and pagination reports page 1.",
                "200", "{\"success\":true,\"data\":[{\"id\":\"<number>\",\"title\":\"<string>\"}],\"pagination\":{\"total\":\"<number>\",\"page\":1,\"limit\":5,\"totalPages\":\"<number>\"}}");
        add(rows, "EVT-002", "P2", "Events - List", "Filter events by documented category.",
                "Category value must be one of Conference, Concert, Sports, Workshop, Festival.",
                "GET", API_BASE + "/events?category=Conference&limit=5", "Accept: application/json",
                "No request body.",
                "1. Send category=Conference.\n2. Verify HTTP 200.\n3. Verify each returned event has category Conference.",
                "200", "{\"success\":true,\"data\":[{\"category\":\"Conference\"}],\"pagination\":\"<pagination metadata>\"}");
        add(rows, "EVT-003", "P1", "Events - Get by ID", "Retrieve an event that exists in the list response.",
                "Use an event ID returned by GET /events.",
                "GET", API_BASE + "/events/${EVENT_ID}", "Accept: application/json",
                "No request body.",
                "1. Obtain an existing event ID from the list endpoint.\n2. Request the event by ID.\n3. Verify returned ID matches.",
                "200", "{\"success\":true,\"data\":{\"id\":\"<requested ID>\",\"title\":\"<string>\",\"category\":\"<string>\"}}");
        add(rows, "EVT-004", "P1", "Events - Get by ID", "Return not found for an event ID that does not exist.",
                "Use a reserved high numeric ID such as 2147483647.",
                "GET", API_BASE + "/events/2147483647", "Accept: application/json",
                "No request body.",
                "1. Request an unknown event ID.\n2. Verify HTTP 404 and success=false.",
                "404", "{\"success\":false,\"error\":\"Event not found\"}");
        add(rows, "EVT-005", "P1", "Events - Create", "Create a valid event with the required fields.",
                "Local API only; API_ALLOW_MUTATIONS=true; event data is unique and must be cleaned up.",
                "POST", API_BASE + "/events", JSON_HEADERS,
                "{\"title\":\"API test ${UUID}\",\"description\":\"Temporary test event\",\"category\":\"Workshop\",\"venue\":\"Test Venue\",\"city\":\"Test City\",\"eventDate\":\"<future ISO-8601 timestamp>\",\"price\":1,\"totalSeats\":5}",
                "1. Create a unique future-dated event.\n2. Verify HTTP 201 and success=true.\n3. Save data.id for update, retrieval, and cleanup.",
                "201", "{\"success\":true,\"data\":{\"id\":\"<number>\",\"title\":\"<submitted title>\",\"availableSeats\":5},\"message\":\"Event created successfully\"}");
        add(rows, "EVT-006", "P1", "Events - Create", "Reject an event payload missing required fields.",
                "Validation request must not create data.",
                "POST", API_BASE + "/events", JSON_HEADERS, "{}",
                "1. Submit an empty JSON object.\n2. Verify HTTP 400, success=false, and validation details.",
                "400", "{\"success\":false,\"error\":\"Validation failed\",\"details\":[\"<field validation errors>\"]}");
        add(rows, "EVT-007", "P1", "Events - Update", "Update an existing test event.",
                "Local API only; use an event created by EVT-005; API_ALLOW_MUTATIONS=true.",
                "PUT", API_BASE + "/events/${EVENT_ID}", JSON_HEADERS,
                "{\"title\":\"Updated API test event\",\"description\":\"Updated test description\",\"category\":\"Workshop\",\"venue\":\"Test Venue\",\"city\":\"Test City\",\"eventDate\":\"<future ISO-8601 timestamp>\",\"price\":1,\"totalSeats\":5}",
                "1. Send a valid replacement payload for the test event.\n2. Verify HTTP 200 and success=true.\n3. Verify returned title is updated.",
                "200", "{\"success\":true,\"data\":{\"id\":\"<event ID>\",\"title\":\"Updated API test event\"},\"message\":\"Event updated successfully\"}");
        add(rows, "EVT-008", "P1", "Events - Update", "Return not found when updating an unknown event.",
                "Use a reserved high numeric ID and valid request body.",
                "PUT", API_BASE + "/events/2147483647", JSON_HEADERS,
                "{\"title\":\"Updated event\",\"category\":\"Workshop\",\"venue\":\"Test Venue\",\"city\":\"Test City\",\"eventDate\":\"<future ISO-8601 timestamp>\",\"price\":1,\"totalSeats\":5}",
                "1. Submit a valid event payload for an unknown ID.\n2. Verify HTTP 404 and success=false.",
                "404", "{\"success\":false,\"error\":\"Event not found\"}");
        add(rows, "EVT-009", "P1", "Events - Delete", "Delete a test event created by this run.",
                "Local API only; delete only the event created by EVT-005; API_ALLOW_MUTATIONS=true.",
                "DELETE", API_BASE + "/events/${EVENT_ID}", "Accept: application/json",
                "No request body.",
                "1. Delete the temporary event.\n2. Verify HTTP 200 and the success message.\n3. Confirm cleanup is completed.",
                "200", "{\"success\":true,\"message\":\"Event deleted successfully\"}");
        add(rows, "EVT-010", "P1", "Events - Delete", "Return not found when deleting an unknown event.",
                "Use a reserved high numeric ID; no data is modified.",
                "DELETE", API_BASE + "/events/2147483647", "Accept: application/json",
                "No request body.",
                "1. Delete an unknown event ID.\n2. Verify HTTP 404 and success=false.",
                "404", "{\"success\":false,\"error\":\"Event not found\"}");

        add(rows, "BKG-001", "P1", "Bookings - List", "List bookings and validate pagination metadata.",
                "API is available; read-only request.",
                "GET", API_BASE + "/bookings?page=1&limit=5", "Accept: application/json",
                "No request body.",
                "1. Request page 1 with limit 5.\n2. Verify HTTP 200, success=true, data array, and pagination.",
                "200", "{\"success\":true,\"data\":[{\"id\":\"<number>\",\"bookingRef\":\"EVT-<code>\"}],\"pagination\":{\"page\":1,\"limit\":5}}");
        add(rows, "BKG-002", "P1", "Bookings - Create", "Create a booking against a temporary event with available seats.",
                "Local API only; create a temporary event first; API_ALLOW_MUTATIONS=true; cancel booking and delete event after test.",
                "POST", API_BASE + "/bookings", JSON_HEADERS,
                "{\"eventId\":\"${LOCAL_EVENT_ID}\",\"customerName\":\"API Automation\",\"customerEmail\":\"api-test-${UUID}@example.test\",\"customerPhone\":\"0000000000\",\"quantity\":1}",
                "1. Create a temporary event with available seats.\n2. Submit the booking payload.\n3. Verify HTTP 201, booking ID/reference, confirmed status, and calculated totalPrice.",
                "201", "{\"success\":true,\"data\":{\"id\":\"<number>\",\"eventId\":\"<event ID>\",\"quantity\":1,\"status\":\"confirmed\",\"bookingRef\":\"EVT-<code>\",\"totalPrice\":\"<calculated price>\"},\"message\":\"Booking confirmed!\"}");
        add(rows, "BKG-003", "P1", "Bookings - Create", "Reject an invalid booking payload.",
                "Validation request must not create a booking or change seat counts.",
                "POST", API_BASE + "/bookings", JSON_HEADERS, "{}",
                "1. Submit an empty JSON object.\n2. Verify HTTP 400, success=false, and validation details.",
                "400", "{\"success\":false,\"error\":\"Validation failed\",\"details\":[\"<field validation errors>\"]}");
        add(rows, "BKG-004", "P1", "Bookings - Get by ID", "Retrieve the booking created by this test.",
                "Use booking ID returned by BKG-002; local API test data.",
                "GET", API_BASE + "/bookings/${BOOKING_ID}", "Accept: application/json",
                "No request body.",
                "1. Request the created booking by numeric ID.\n2. Verify HTTP 200 and matching booking/event IDs.",
                "200", "{\"success\":true,\"data\":{\"id\":\"<booking ID>\",\"eventId\":\"<event ID>\",\"status\":\"confirmed\"}}");
        add(rows, "BKG-005", "P1", "Bookings - Get by ID", "Return not found for an unknown booking ID.",
                "Use a reserved high numeric ID.",
                "GET", API_BASE + "/bookings/2147483647", "Accept: application/json",
                "No request body.",
                "1. Request an unknown booking ID.\n2. Verify HTTP 404 and success=false.",
                "404", "{\"success\":false,\"error\":\"Booking not found\"}");
        add(rows, "BKG-006", "P1", "Bookings - Get by reference", "Retrieve the booking by the reference returned at creation.",
                "Use bookingRef returned by BKG-002.",
                "GET", API_BASE + "/bookings/ref/${BOOKING_REFERENCE}", "Accept: application/json",
                "No request body.",
                "1. Request the created booking by its reference.\n2. Verify HTTP 200 and the expected booking ID.",
                "200", "{\"success\":true,\"data\":{\"id\":\"<booking ID>\",\"bookingRef\":\"<requested reference>\"}}");
        add(rows, "BKG-007", "P1", "Bookings - Get by reference", "Return not found for an unknown booking reference.",
                "Use a unique fabricated reference which was not created by this run.",
                "GET", API_BASE + "/bookings/ref/EVT-NOTFOUND-${UUID}", "Accept: application/json",
                "No request body.",
                "1. Request a fabricated booking reference.\n2. Verify HTTP 404 and success=false.",
                "404", "{\"success\":false,\"error\":\"Booking with reference not found\"}");
        add(rows, "BKG-008", "P1", "Bookings - Cancel", "Cancel the test booking and restore its reserved seats.",
                "Local API only; cancel only the booking created by BKG-002; API_ALLOW_MUTATIONS=true.",
                "DELETE", API_BASE + "/bookings/${BOOKING_ID}", "Accept: application/json",
                "No request body.",
                "1. Delete/cancel the temporary booking.\n2. Verify HTTP 200 and cancellation message.\n3. Verify event cleanup follows.",
                "200", "{\"success\":true,\"message\":\"Booking cancelled\"}");
        add(rows, "BKG-009", "P1", "Bookings - Cancel", "Return not found when cancelling an unknown booking.",
                "Use a reserved high numeric ID; no data is modified.",
                "DELETE", API_BASE + "/bookings/2147483647", "Accept: application/json",
                "No request body.",
                "1. Cancel an unknown booking ID.\n2. Verify HTTP 404 and success=false.",
                "404", "{\"success\":false,\"error\":\"Booking not found\"}");

        add(rows, "HLT-001", "P1", "Health", "Check API availability, database connectivity, and timestamp.",
                "API and database are expected to be operational.",
                "GET", API_BASE + "/health", "Accept: application/json",
                "No request body.",
                "1. Call the health endpoint.\n2. Verify HTTP 200, status=ok, dbStatus=connected, and ISO date-time timestamp.",
                "200", "{\"status\":\"ok\",\"timestamp\":\"<ISO-8601 date-time>\",\"dbStatus\":\"connected\"}");
        add(rows, "HLT-002", "P2", "Health", "Verify an unmapped health path is rejected by API routing.",
                "Negative routing check; this path is not a documented OpenAPI operation.",
                "GET", API_BASE + "/health/not-a-route", "Accept: application/json",
                "No request body.",
                "1. Request an unknown path below /health.\n2. Verify the router returns HTTP 404 rather than a health success payload.",
                "404 (routing expectation)", "{\"success\":false,\"error\":\"Not found\"}");

        add(rows, "CFG-001", "P1", "Config", "Read public feature flags and verify boolean type.",
                "API is available; no authentication is required by the OpenAPI contract.",
                "GET", API_BASE + "/config", "Accept: application/json",
                "No request body.",
                "1. Call the public config endpoint.\n2. Verify HTTP 200.\n3. Verify showExploreLinks is a boolean (true or false).",
                "200", "{\"showExploreLinks\":false}");
        add(rows, "CFG-002", "P2", "Config", "Verify an unmapped config path is rejected by API routing.",
                "Negative routing check; this path is not a documented OpenAPI operation.",
                "GET", API_BASE + "/config/not-a-route", "Accept: application/json",
                "No request body.",
                "1. Request an unknown path below /config.\n2. Verify the router returns HTTP 404 rather than config data.",
                "404 (routing expectation)", "{\"success\":false,\"error\":\"Not found\"}");

        return rows;
    }

    private static void add(List<String[]> rows, String id, String priority, String module, String description,
                            String preconditions, String method, String endpoint, String headers, String payload,
                            String steps, String expectedStatus, String expectedResponse) {
        rows.add(new String[]{
                id, priority, module, description, preconditions, method, endpoint, headers, payload, steps,
                expectedStatus, expectedResponse, "", "", "Not Executed"
        });
    }
}
