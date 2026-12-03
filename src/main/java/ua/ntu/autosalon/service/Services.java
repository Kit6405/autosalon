package ua.ntu.autosalon.service;

import ua.ntu.autosalon.dao.jdbc.*;
import ua.ntu.autosalon.util.PasswordHasher;
import ua.ntu.autosalon.util.Tx;

import javax.sql.DataSource;
import java.time.Clock;
import java.time.ZoneId;

/** Composition root: builds DAOs and services once and keeps them for the servlets. */
public class Services {
    public static final String ATTR = "services";

    private final AuthService auth;
    private final UserService users;
    private final DictionaryService dictionaries;
    private final CarService cars;
    private final RequestService requests;
    private final DealService deals;
    private final ReportService reports;

    public Services(DataSource ds) {
        Clock clock = Clock.system(ZoneId.of("Europe/Kiev"));
        Tx tx = new Tx(ds);
        PasswordHasher hasher = new PasswordHasher();

        UserDaoJdbc userDao = new UserDaoJdbc(ds);
        BrandDaoJdbc brandDao = new BrandDaoJdbc(ds);
        ModelDaoJdbc modelDao = new ModelDaoJdbc(ds);
        TrimDaoJdbc trimDao = new TrimDaoJdbc(ds);
        CarDaoJdbc carDao = new CarDaoJdbc(ds);
        RequestDaoJdbc requestDao = new RequestDaoJdbc(ds);
        DealDaoJdbc dealDao = new DealDaoJdbc(ds);

        this.auth = new AuthService(userDao, hasher);
        this.users = new UserService(userDao, hasher);
        this.dictionaries = new DictionaryService(brandDao, modelDao, trimDao);
        this.cars = new CarService(carDao, trimDao, clock);
        this.requests = new RequestService(requestDao, carDao, tx, clock);
        this.deals = new DealService(dealDao, requestDao, carDao, tx, clock);
        this.reports = new ReportService(dealDao);
    }

    public AuthService auth() { return auth; }
    public UserService users() { return users; }
    public DictionaryService dictionaries() { return dictionaries; }
    public CarService cars() { return cars; }
    public RequestService requests() { return requests; }
    public DealService deals() { return deals; }
    public ReportService reports() { return reports; }
}
