package de.techfak.se.jrossmanith;

import java.math.BigDecimal;
import java.util.Objects;

public class Coordinate {
    private BigDecimal lon;
    private BigDecimal lat;

    public Coordinate(BigDecimal lat, BigDecimal lon) {
        this.lat = lat;
        this.lon = lon;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Coordinate that = (Coordinate) o;
        return lon.equals(that.lon) && lat.equals(that.lat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lat, lon);
    }
}

