package enums;

public enum EducationLevel {
	SECONDARY(1.0),
	COLLEGE(1.2),
	BACHELORS(1.5),
	MASTERS(1.8),
	PHD(2.0);

	private double koeficijent;

	EducationLevel(double koeficijent) {
		this.koeficijent = koeficijent;
	}

	public double getKoeficijent() {
		return koeficijent;
	}
}
