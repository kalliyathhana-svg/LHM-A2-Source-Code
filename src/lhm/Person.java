package lhm;

/** Abstraction: what patients and practitioners have in common. It is never created on its own. */
public abstract class Person {
    private final int personId;
    private final String name;
    private final String email;
    private final String phone;

    protected Person(int personId, String name, String email, String phone) {
        OclRules.invPerson(name, email); // INV1
        this.personId = personId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getPersonId() {
        return personId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getContactDetails() {
        return email + " / " + phone;
    }
}