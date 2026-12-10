package com.niranjankagri.javaversions.java08;

import java.util.Objects;

/** A customer. The city is optional: not every customer gave an address. */
public final class Customer {

    private final String id;
    private final String name;
    private final String city; // may be null

    public Customer(String id, String name, String city) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.city = city;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** The city may be missing; return Optional instead of null so callers cannot forget the check. */
    public java.util.Optional<String> getCity() {
        return java.util.Optional.ofNullable(city);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Customer && id.equals(((Customer) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Customer[" + id + ", " + name + "]";
    }
}
