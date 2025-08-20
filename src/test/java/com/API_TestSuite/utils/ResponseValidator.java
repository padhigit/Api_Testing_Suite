package com.API_TestSuite.utils;

import java.util.List;
import java.util.Map;

import io.restassured.response.Response;

public class ResponseValidator {
	public static boolean validateResponse(Response response, String rootPath, String fieldPath, Object expectedValue, String matchType) {
		try {
			Object node;

			if (rootPath == null || rootPath.trim().isEmpty()) {
				node = response.getBody().as(Map.class);
			} else {
				node = response.jsonPath().get(rootPath);
			}


			if (node == null) {
				System.out.println("Value of Response body is null.");
				return false;
			}    
			else if (node instanceof List) {
				System.out.println("Node is a List");
				List<Map<String, Object>> items = response.jsonPath().getList(rootPath);
				for (Map<String, Object> item : items) {
					Object actualValue = extractNestedValue(item, fieldPath);

					if (actualValue != null && matches(actualValue, expectedValue, matchType)) {
						return true;
					}
				}

			} else if (node instanceof Map) {
				System.out.println("Node is a Map");
				@SuppressWarnings("unchecked")
				Map<String, Object> item = (Map<String, Object>) node;
				Object actualValue = extractNestedValue(item, fieldPath);
				if (actualValue != null && matches(actualValue, expectedValue, matchType)) {
					return true;
				}
			} else if (node instanceof String || node instanceof Number || node instanceof Boolean) {
				System.out.println("Node is a primitive value: " + node);
				// If the node is a single primitive value (and rootPath points directly to it)
				// Ignore fieldPath since node *is* the value
				return matches(node, expectedValue, matchType);
			}
			else {
				System.out.println("Unexpected type: " + node.getClass().getName());
			}


		} catch (Exception e) {
			System.out.println("Validation error: " + e.getMessage());
			return false;
		}
		return false;
	}

	// Extracts nested values using dot notation (e.g., address.city)
	private static Object extractNestedValue(Map<String, Object> map, String fieldPath) {
		String[] keys = fieldPath.split("\\.");
		Object current = map;

		for (String key : keys) {
			if (!(current instanceof Map)) return null;
			current = ((Map<?, ?>) current).get(key);
		}

		return current;
	}

	// Supports match types: equals, contains, greaterThan, lessThan, etc.
	private static boolean matches(Object actual, Object expected, String matchType) {
		if (actual == null || expected == null) return false;

		switch (matchType.toLowerCase()) {
		case "equals":
			return actual.toString().equals(expected.toString());

		case "contains":
			return actual.toString().contains(expected.toString());

		case "greaterthan":
			try {
				return Double.parseDouble(actual.toString()) > Double.parseDouble(expected.toString());
			} catch (NumberFormatException e) {
				return false;
			}

		case "lessthan":
			try {
				return Double.parseDouble(actual.toString()) < Double.parseDouble(expected.toString());
			} catch (NumberFormatException e) {
				return false;
			}

		case "notequals":
			return !actual.toString().equals(expected.toString());

		default:
			System.out.println("Unsupported match type: " + matchType);
			return false;
		}
	}


}
