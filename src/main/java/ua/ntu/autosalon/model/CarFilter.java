package ua.ntu.autosalon.model;

import ua.ntu.autosalon.util.Params;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

/** Search / filter / sort / paging parameters of the car catalog. */
public class CarFilter {
    public static final int DEFAULT_PAGE_SIZE = 9;
    public static final List<String> SORTS =
            List.of("newest", "price_asc", "price_desc", "year_desc", "year_asc");

    private String q;
    private Long brandId;
    private BigDecimal priceFrom;
    private BigDecimal priceTo;
    private Integer yearFrom;
    private Integer yearTo;
    private FuelType fuelType;
    private Transmission transmission;
    private BodyType bodyType;
    /** null = any status; the public catalog restricts this to AVAILABLE. */
    private CarStatus status;
    private String sort = "newest";
    private int page = 1;
    private int pageSize = DEFAULT_PAGE_SIZE;

    /**
     * Lenient parser: values that cannot be parsed are ignored, never rejected, so a hand-edited URL
     * cannot break the page. {@code param} is typically {@code request::getParameter}.
     */
    public static CarFilter parse(Function<String, String> param) {
        CarFilter f = new CarFilter();
        f.q = Params.blankToNull(param.apply("q"));
        if (f.q != null && f.q.length() > 100) {
            f.q = f.q.substring(0, 100);
        }
        f.brandId = Params.parseLong(param.apply("brandId"));
        f.priceFrom = Params.parseDecimal(param.apply("priceFrom"));
        f.priceTo = Params.parseDecimal(param.apply("priceTo"));
        f.yearFrom = Params.parseInt(param.apply("yearFrom"));
        f.yearTo = Params.parseInt(param.apply("yearTo"));
        f.fuelType = Params.parseEnum(FuelType.class, param.apply("fuelType"));
        f.transmission = Params.parseEnum(Transmission.class, param.apply("transmission"));
        f.bodyType = Params.parseEnum(BodyType.class, param.apply("bodyType"));
        f.status = Params.parseEnum(CarStatus.class, param.apply("status"));
        String s = param.apply("sort");
        f.sort = s != null && SORTS.contains(s) ? s : "newest";
        Integer p = Params.parseInt(param.apply("page"));
        f.page = p == null || p < 1 ? 1 : p;
        return f;
    }

    public int getOffset() { return (page - 1) * pageSize; }

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public Long getBrandId() { return brandId; }
    public void setBrandId(Long brandId) { this.brandId = brandId; }
    public BigDecimal getPriceFrom() { return priceFrom; }
    public void setPriceFrom(BigDecimal priceFrom) { this.priceFrom = priceFrom; }
    public BigDecimal getPriceTo() { return priceTo; }
    public void setPriceTo(BigDecimal priceTo) { this.priceTo = priceTo; }
    public Integer getYearFrom() { return yearFrom; }
    public void setYearFrom(Integer yearFrom) { this.yearFrom = yearFrom; }
    public Integer getYearTo() { return yearTo; }
    public void setYearTo(Integer yearTo) { this.yearTo = yearTo; }
    public FuelType getFuelType() { return fuelType; }
    public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }
    public Transmission getTransmission() { return transmission; }
    public void setTransmission(Transmission transmission) { this.transmission = transmission; }
    public BodyType getBodyType() { return bodyType; }
    public void setBodyType(BodyType bodyType) { this.bodyType = bodyType; }
    public CarStatus getStatus() { return status; }
    public void setStatus(CarStatus status) { this.status = status; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
}
