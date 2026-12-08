package com.bigdatacloud.api;

/**
 * Arguments for {@link NetworkEngineeringApi#getBgpPrefixes(BgpPrefixesOptions)}. Unset values are
 * omitted from the query, and the server applies its own defaults.
 */
public final class BgpPrefixesOptions {
    private final String asn;
    private final Boolean isv4;
    private final Integer batchSize;
    private final Integer offset;
    private final String sort;
    private final String order;
    private final Boolean bogonsOnly;
    private final String localityLanguage;

    private BgpPrefixesOptions(
            String asn,
            Boolean isv4,
            Integer batchSize,
            Integer offset,
            String sort,
            String order,
            Boolean bogonsOnly,
            String localityLanguage) {
        this.asn = asn;
        this.isv4 = isv4;
        this.batchSize = batchSize;
        this.offset = offset;
        this.sort = sort;
        this.order = order;
        this.bogonsOnly = bogonsOnly;
        this.localityLanguage = localityLanguage;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String asn() {
        return asn;
    }

    public Boolean isv4() {
        return isv4;
    }

    public Integer batchSize() {
        return batchSize;
    }

    public Integer offset() {
        return offset;
    }

    public String sort() {
        return sort;
    }

    public String order() {
        return order;
    }

    public Boolean bogonsOnly() {
        return bogonsOnly;
    }

    public String localityLanguage() {
        return localityLanguage;
    }

    public static final class Builder {
        private String asn;
        private Boolean isv4;
        private Integer batchSize;
        private Integer offset;
        private String sort;
        private String order;
        private Boolean bogonsOnly;
        private String localityLanguage;

        public Builder asn(String asn) {
            this.asn = asn;
            return this;
        }

        public Builder isv4(Boolean isv4) {
            this.isv4 = isv4;
            return this;
        }

        public Builder batchSize(Integer batchSize) {
            this.batchSize = batchSize;
            return this;
        }

        public Builder offset(Integer offset) {
            this.offset = offset;
            return this;
        }

        public Builder sort(String sort) {
            this.sort = sort;
            return this;
        }

        public Builder order(String order) {
            this.order = order;
            return this;
        }

        public Builder bogonsOnly(Boolean bogonsOnly) {
            this.bogonsOnly = bogonsOnly;
            return this;
        }

        public Builder localityLanguage(String localityLanguage) {
            this.localityLanguage = localityLanguage;
            return this;
        }

        public BgpPrefixesOptions build() {
            return new BgpPrefixesOptions(
                    asn, isv4, batchSize, offset, sort, order, bogonsOnly, localityLanguage);
        }
    }
}
