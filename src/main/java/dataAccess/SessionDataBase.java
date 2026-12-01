package dataAccess;

import entity.User;

public interface SessionDataBase {
  String saveSession(User user);
}
