public class Member {
    private final String memberId;
    private String name;
    private String email;
    private String memberType; // "STUDENT", "FACULTY", "GUEST"

    public Member(String memberId, String name, String email, String memberType) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.memberType = memberType;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMemberType() { return memberType; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setMemberType(String memberType) { this.memberType = memberType; }

    @Override
    public String toString() {
        return "[" + memberId + "] " + name + " (" + memberType + " - " + email + ")";
    }
}