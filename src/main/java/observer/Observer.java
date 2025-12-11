package observer;

import model.User;


public interface Observer {
   
    void notify(User user, String message);
}