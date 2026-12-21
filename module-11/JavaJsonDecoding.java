// Luis Leonardo Cortez Velez
// CSD420 - Advanced Java Programming
// Module 11.2 - Programming Assignment
// December 20, 2026
//
// Description: JSON decoding using JSON.simple 1.1.1.
//
// Source: GeeksforGeeks (2025b).
// https://www.geeksforgeeks.org/java/working-with-json-data-in-java/

import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class JavaJsonDecoding {
    public static void main(String[] args) {
        String jsonString ="{\"Full Name\":\"Ritu Sharma\",\"Tuition Fees\":65400.0,\"Roll No.\":1704310046}";

        Object obj = JSONValue.parse(jsonString);
        JSONObject jsonObject = (JSONObject) obj;
        String name = (String) jsonObject.get("Full Name");
        double fees = (Double) jsonObject.get("Tuition Fees");
        long rollNo = (Long) jsonObject.get("Roll No.");

        System.out.println(name + " " + fees + " " + rollNo);
    }
}