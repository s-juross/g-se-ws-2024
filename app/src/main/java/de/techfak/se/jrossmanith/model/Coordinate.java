package de.techfak.se.jrossmanith.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * class Coordinate
 */
public class Coordinate {
    private BigDecimal lon;
    private BigDecimal lat;

    /**
     * Constructor
     * @param lat lat
     * @param lon lon
     */
    public Coordinate(BigDecimal lat, BigDecimal lon) {
        this.lat = lat;
        this.lon = lon;
    }

    /**
     * override equals
     * @param o object
     * @return boolean
     */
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

