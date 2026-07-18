package models;

import enums.VehicleStatus;

public class Vehicle {
	protected int id;
	protected int modelId;
	protected String registarskaOznaka;
	protected VehicleStatus status;
	protected double kilometraza;

	public Vehicle() {
	}

	public Vehicle(int id, int modelId, String registarskaOznaka, VehicleStatus status, double kilometraza) {
		this.id = id;
		this.modelId = modelId;
		this.registarskaOznaka = registarskaOznaka;
		this.status = status;
		this.kilometraza = kilometraza;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getModelId() {
		return modelId;
	}

	public void setModelId(int modelId) {
		this.modelId = modelId;
	}

	public String getRegistarskaOznaka() {
		return registarskaOznaka;
	}

	public void setRegistarskaOznaka(String registarskaOznaka) {
		this.registarskaOznaka = registarskaOznaka;
	}

	public VehicleStatus getStatus() {
		return status;
	}

	public void setStatus(VehicleStatus status) {
		this.status = status;
	}

	public double getKilometraza() {
		return kilometraza;
	}

	public void setKilometraza(double kilometraza) {
		this.kilometraza = kilometraza;
	}

	@Override
	public String toString() {
		return id + ";" + modelId + ";" + registarskaOznaka + ";" + status + ";" + kilometraza;
	}
}
