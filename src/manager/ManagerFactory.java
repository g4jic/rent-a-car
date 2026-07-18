package manager;

public class ManagerFactory {

	private static ManagerFactory instance;
	
	private UserManager korisnikManager;
	private VehicleModelManager modelVozilaManager;
	private VehicleManager voziloManager;
	private ReservationManager rezervacijaManager;
	private RentalManager izdavanjeManager;
	private SubscriptionManager pretplataManager;
	private PricelistManager cenovnikManager;
	
	private ManagerFactory() {
		korisnikManager = new UserManager();
		modelVozilaManager = new VehicleModelManager();
		voziloManager = new VehicleManager();
		rezervacijaManager = new ReservationManager();
		izdavanjeManager = new RentalManager();
		pretplataManager = new SubscriptionManager();
		cenovnikManager = new PricelistManager();
	}
	
	public static ManagerFactory getInstance() {
		if (instance == null) {
			instance = new ManagerFactory();
		}
		return instance;
	}
	
	public void loadAll() {
		korisnikManager.load();
		modelVozilaManager.load();
		voziloManager.load();
		rezervacijaManager.load();
		izdavanjeManager.load();
		pretplataManager.load();
		cenovnikManager.load();
		
		rezervacijaManager.proveriIstekleRezervacije();
	}
	
	public void saveAll() {
		korisnikManager.save();
		modelVozilaManager.save();
		voziloManager.save();
		rezervacijaManager.save();
		izdavanjeManager.save();
		pretplataManager.save();
		cenovnikManager.save();
	}

	public UserManager getKorisnikManager() {
		return korisnikManager;
	}

	public VehicleModelManager getModelVozilaManager() {
		return modelVozilaManager;
	}

	public VehicleManager getVoziloManager() {
		return voziloManager;
	}

	public ReservationManager getRezervacijaManager() {
		return rezervacijaManager;
	}

	public RentalManager getIzdavanjeManager() {
		return izdavanjeManager;
	}

	public SubscriptionManager getPretplataManager() {
		return pretplataManager;
	}

	public PricelistManager getCenovnikManager() {
		return cenovnikManager;
	}
}
