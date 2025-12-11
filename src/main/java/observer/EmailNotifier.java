package observer;

import model.User;
import java.util.ArrayList;
import java.util.List;

public class EmailNotifier implements Observer {
    private final List<String> sentMessages = new ArrayList<>();

    @Override
    public void notify(User user, String message) {
        String fullMessage = "To: " + user.getEmail() + " | " + message;
        sentMessages.add(fullMessage);
    }

  
    public List<String> getSentMessages() {
        return new ArrayList<>(sentMessages);
    }
}