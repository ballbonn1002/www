package com.cubesofttech.model;

public class Testimonial {

	private String name;
	private String position;
	private String quote;
	private String avatarSrc;
	private String university;

	public Testimonial(String name, String position, String quote, String avatarSrc, String university) {
		this.name = name;
		this.position = position;
		this.quote = quote;
		this.avatarSrc = avatarSrc;
		this.university = university;
	}

	public String getName() {
		return name;
	}

	public String getPosition() {
		return position;
	}

	public String getQuote() {
		return quote;
	}

	public String getAvatarSrc() {
		return avatarSrc;
	}

	public String getUniversity() {
		return university;
	}
}
