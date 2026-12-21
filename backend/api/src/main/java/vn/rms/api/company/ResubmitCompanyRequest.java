package vn.rms.api.company;

import com.fasterxml.jackson.annotation.JsonSetter;

public class ResubmitCompanyRequest {
    private String name;
    private String address;
    private String website;
    private String description;
    private Integer version;
    private boolean nameSpecified;
    private boolean addressSpecified;
    private boolean websiteSpecified;
    private boolean descriptionSpecified;

    public String getName() { return name; }
    @JsonSetter("name") public void setName(String name) { this.nameSpecified = true; this.name = name; }
    public String getAddress() { return address; }
    @JsonSetter("address") public void setAddress(String address) { this.addressSpecified = true; this.address = address; }
    public String getWebsite() { return website; }
    @JsonSetter("website") public void setWebsite(String website) { this.websiteSpecified = true; this.website = website; }
    public String getDescription() { return description; }
    @JsonSetter("description") public void setDescription(String description) { this.descriptionSpecified = true; this.description = description; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public boolean isNameSpecified() { return nameSpecified; }
    public boolean isAddressSpecified() { return addressSpecified; }
    public boolean isWebsiteSpecified() { return websiteSpecified; }
    public boolean isDescriptionSpecified() { return descriptionSpecified; }
}
