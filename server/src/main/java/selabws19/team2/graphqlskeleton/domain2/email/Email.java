package selabws19.team2.graphqlskeleton.domain2.email;

public class Email {
    private String addressTo;
    private String subject;
    private String content;

    public Email() { }

    public Email(String mailTo, String subject, String content) {
        this.addressTo = mailTo;
        this.subject = subject;
        this.content = content;
    }

    public String getAddressTo() {
        return addressTo;
    }

    public void setAddressTo(String addressTo) {
        this.addressTo = addressTo;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
