package dataAccess;

import entity.User;

public interface SessionDataBase {
  String createSession(String username);
  boolean validateSession(String SessionToken);
  void deleteSession(User user);
}
