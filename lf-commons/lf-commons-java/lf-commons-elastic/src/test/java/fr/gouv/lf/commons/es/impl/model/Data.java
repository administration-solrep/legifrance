package fr.gouv.lf.commons.es.impl.model;

public final class Data {
	public Data() {
		// Default constructor
	}

	public Data(String message) {
		this.message = message;
	}

	private String message;

	public String getMessage() {
		return message;
	}
}