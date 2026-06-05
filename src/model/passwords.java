package model;

/**
 * PasswordEntry - Represents a single saved credential record.
 *
 * SRP: This class is ONLY responsible for holding credential data
 *      and providing typed access to it via getters/setters.
 *      It has no knowledge of the database or the UI.
 */
public class passwords{

    private int    id;
    private int    userId;
    private String website;
    private String siteUsername;
    private String sitePassword;
    private String notes;

    /** Constructor for a NEW entry (DB will assign the id). */
    public passwords(int userId, String website, String siteUsername,
                         String sitePassword, String notes) {
        this.userId       = userId;
        this.website      = website;
        this.siteUsername = siteUsername;
        this.sitePassword = sitePassword;
        this.notes        = notes;
    }

    /** Constructor for an EXISTING entry retrieved from the database. */
    public passwords(int id, int userId, String website, String siteUsername,
                         String sitePassword, String notes) {
        this.id           = id;
        this.userId       = userId;
        this.website      = website;
        this.siteUsername = siteUsername;
        this.sitePassword = sitePassword;
        this.notes        = notes;
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------
    public int    getId()           { return id; }
    public int    getUserId()       { return userId; }
    public String getWebsite()      { return website; }
    public String getSiteUsername() { return siteUsername; }
    public String getSitePassword() { return sitePassword; }
    public String getNotes()        { return notes; }

    // ----------------------------------------------------------------
    // Setters
    // ----------------------------------------------------------------
    public void setId(int id)                       { this.id = id; }
    public void setUserId(int userId)               { this.userId = userId; }
    public void setWebsite(String website)          { this.website = website; }
    public void setSiteUsername(String siteUsername){ this.siteUsername = siteUsername; }
    public void setSitePassword(String sitePassword){ this.sitePassword = sitePassword; }
    public void setNotes(String notes)              { this.notes = notes; }
}
